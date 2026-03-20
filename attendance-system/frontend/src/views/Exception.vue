<template>
  <div class="exception-container">
    <el-page-header :content="pageTitle" />
    
    <!-- 异常说明 -->
    <el-alert
      title="考勤异常说明"
      description="如遇忘记打卡、设备故障、网络问题等情况导致考勤记录异常，请在此提交异常申请，管理员将在1-3个工作日内处理。"
      type="info"
      :closable="false"
      show-icon
      class="info-alert"
    />
    
    <el-row :gutter="20">
      <!-- 异常申请表单 -->
      <el-col :span="12">
        <el-card class="form-card" shadow="never">
          <template #header>
            <span>提交异常申请</span>
          </template>
          <el-form
            ref="exceptionFormRef"
            :model="exceptionForm"
            :rules="exceptionRules"
            label-position="top"
            @submit.prevent="handleSubmit"
          >
            <el-form-item label="异常类型" prop="exceptionType">
              <el-select v-model="exceptionForm.exceptionType" placeholder="请选择异常类型" clearable style="width: 100%">
                <el-option label="忘记打卡" value="FORGET" />
                <el-option label="设备故障" value="DEVICE" />
                <el-option label="网络问题" value="NETWORK" />
                <el-option label="外勤出差" value="BUSINESS" />
                <el-option label="其他原因" value="OTHER" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="异常日期" prop="exceptionDate">
              <el-date-picker
                v-model="exceptionForm.exceptionDate"
                type="date"
                placeholder="选择异常日期"
                style="width: 100%"
                :disabled-date="disabledDate"
              />
            </el-form-item>
            
            <el-form-item label="异常时段">
              <el-radio-group v-model="exceptionForm.timeSlot">
                <el-radio value="MORNING">上班时段</el-radio>
                <el-radio value="AFTERNOON">下班时段</el-radio>
                <el-radio value="ALL">全天</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item label="详细描述" prop="description">
              <el-input
                v-model="exceptionForm.description"
                type="textarea"
                :rows="5"
                placeholder="请详细描述异常情况，包括时间、地点、原因等信息"
                maxlength="1000"
                show-word-limit
              />
            </el-form-item>
            
            <el-form-item label="证明材料">
              <el-upload
                class="upload-demo"
                action="/api/upload"
                :on-preview="handlePreview"
                :on-remove="handleRemove"
                :before-remove="beforeRemove"
                multiple
                :limit="3"
                :on-exceed="handleExceed"
                :file-list="fileList"
                accept=".jpg,.jpeg,.png,.pdf"
              >
                <el-button type="primary" size="small">
                  <el-icon><Upload /></el-icon>
                  上传文件
                </el-button>
                <template #tip>
                  <div class="el-upload__tip">
                    支持 jpg/png/pdf 格式，最多上传3个文件，单个文件不超过10MB
                  </div>
                </template>
              </el-upload>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
                提交申请
              </el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <!-- 异常记录列表 -->
      <el-col :span="12">
        <el-card class="records-card" shadow="never">
          <template #header>
            <span>我的异常记录</span>
            <el-select v-model="statusFilter" size="small" style="width: 120px" @change="loadRecords">
              <el-option label="全部" value="" />
              <el-option label="待处理" value="PENDING" />
              <el-option label="已处理" value="PROCESSED" />
              <el-option label="已驳回" value="REJECTED" />
            </el-select>
          </template>
          <div class="records-list" v-loading="recordsLoading">
            <div class="record-item" v-for="record in exceptionRecords" :key="record.id">
              <div class="record-header">
                <el-tag :type="getStatusTag(record.status)" size="small">
                  {{ getStatusText(record.status) }}
                </el-tag>
                <span class="record-type">{{ getExceptionTypeText(record.exceptionType) }}</span>
              </div>
              <div class="record-content">
                <p class="record-date">
                  <el-icon class="record-icon"><DatePicker /></el-icon>
                  异常日期：{{ record.exceptionDate }}
                  <span class="time-slot">({{ getTimeSlotText() }})</span>
                </p>
                <p class="record-desc" :title="record.description">
                  <el-icon class="record-icon"><Document /></el-icon>
                  {{ record.description || '无描述' }}
                </p>
                <p class="record-time">
                  <el-icon class="record-icon"><Clock /></el-icon>
                  提交时间：{{ formatTime(record.createTime) }}
                </p>
                <p class="record-handle" v-if="record.status !== 'PENDING' && record.handleRemark">
                  <el-icon class="record-icon handle-icon"><ChatDotRound /></el-icon>
                  处理意见：{{ record.handleRemark }}
                </p>
              </div>
            </div>
            <div class="empty-state" v-if="exceptionRecords.length === 0">
              <el-icon><DocumentChecked /></el-icon>
              <p>暂无异常记录</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { exceptionApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadFile, UploadProps } from 'element-plus'
import type { ExceptionRecord } from '../types'

const pageTitle = '异常处理'
const userStore = useUserStore()

const exceptionFormRef = ref<FormInstance>()
const submitLoading = ref(false)
const recordsLoading = ref(false)
const statusFilter = ref('')

const exceptionRecords = ref<ExceptionRecord[]>([])
const fileList = ref<UploadFile[]>([])

const exceptionForm = ref({
  exceptionType: '',
  exceptionDate: '',
  timeSlot: 'ALL',
  description: ''
})

const exceptionRules: FormRules = {
  exceptionType: [
    { required: true, message: '请选择异常类型', trigger: 'change' }
  ],
  exceptionDate: [
    { required: true, message: '请选择异常日期', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请填写详细描述', trigger: 'blur' },
    { min: 10, max: 1000, message: '描述内容在 10 到 1000 个字符之间', trigger: 'blur' }
  ]
}

const getExceptionTypeText = (type: string) => {
  const texts: Record<string, string> = {
    'FORGET': '忘记打卡',
    'DEVICE': '设备故障',
    'NETWORK': '网络问题',
    'BUSINESS': '外勤出差',
    'OTHER': '其他原因'
  }
  return texts[type] || type
}

const getTimeSlotText = () => {
  return '全天'
}

const getStatusTag = (status: string) => {
  const tags: Record<string, string> = {
    'PENDING': 'warning',
    'PROCESSED': 'success',
    'REJECTED': 'danger'
  }
  return (tags[status] as any) || 'info'
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    'PENDING': '待处理',
    'PROCESSED': '已处理',
    'REJECTED': '已驳回'
  }
  return texts[status] || status
}

const formatTime = (time: string) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 16)
}

const disabledDate = (date: Date) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const threeMonthsAgo = new Date()
  threeMonthsAgo.setMonth(threeMonthsAgo.getMonth() - 3)
  return date > today || date < threeMonthsAgo
}

const handlePreview: UploadProps['onPreview'] = (uploadFile) => {
  console.log('preview', uploadFile)
}

const handleRemove: UploadProps['onRemove'] = (uploadFile, uploadFiles) => {
  console.log('remove', uploadFile, uploadFiles)
}

const handleExceed: UploadProps['onExceed'] = () => {
  ElMessage.warning('最多只能上传3个文件')
}

const beforeRemove: UploadProps['beforeRemove'] = (uploadFile) => {
  return ElMessageBox.confirm(`确定要移除文件 ${uploadFile.name} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => true).catch(() => false)
}

const handleSubmit = async () => {
  if (!exceptionFormRef.value) return
  
  try {
    await exceptionFormRef.value.validate()
    
    if (!userStore.userInfo?.id) {
      ElMessage.error('请先登录')
      return
    }
    
    submitLoading.value = true
    
    await exceptionApi.submitException({
      employeeId: userStore.userInfo.id,
      exceptionType: exceptionForm.value.exceptionType,
      exceptionDate: exceptionForm.value.exceptionDate,
      description: exceptionForm.value.description
    })
    
    ElMessage.success('异常申请提交成功')
    handleReset()
    await loadRecords()
  } catch (error) {
    console.error('提交申请失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleReset = () => {
  exceptionForm.value = {
    exceptionType: '',
    exceptionDate: '',
    timeSlot: 'ALL',
    description: ''
  }
  fileList.value = []
  exceptionFormRef.value?.resetFields()
}

const loadRecords = async () => {
  if (!userStore.userInfo?.id) return
  recordsLoading.value = true
  try {
    const res = await exceptionApi.getRecords(userStore.userInfo.id, statusFilter.value)
    exceptionRecords.value = res.data
  } catch (error) {
    console.error('加载异常记录失败:', error)
  } finally {
    recordsLoading.value = false
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.exception-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-alert {
  margin-bottom: 4px;
}

.form-card,
.records-card {
  height: 100%;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 520px;
  overflow-y: auto;
  padding-right: 8px;
}

.record-item {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.record-item:hover {
  background: #ecf5ff;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.record-type {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.record-content p {
  margin: 6px 0;
  font-size: 14px;
  color: #606266;
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.record-icon {
  font-size: 14px;
  color: #909399;
  margin-top: 2px;
  flex-shrink: 0;
}

.handle-icon {
  color: #409eff !important;
}

.record-date .time-slot {
  color: #909399;
  margin-left: 8px;
}

.record-desc {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.record-time {
  color: #909399 !important;
  font-size: 12px !important;
}

.record-handle {
  color: #409eff !important;
  padding: 8px 12px;
  background: #ecf5ff;
  border-radius: 4px;
  margin-top: 8px !important;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: #909399;
}

.empty-state .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  color: #dcdfe6;
}

.empty-state p {
  margin: 0;
}
</style>
