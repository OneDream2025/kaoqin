<template>
  <div class="leave-container">
    <el-page-header :content="pageTitle" />
    
    <!-- 假期余额 -->
    <el-card class="balance-card" shadow="never">
      <template #header>
        <span>我的假期余额</span>
      </template>
      <div class="balance-grid">
        <div class="balance-item" v-for="(balance, type) in leaveBalance" :key="type">
          <div class="balance-icon" :class="type">
            <el-icon><component :is="getBalanceIcon(type)" /></el-icon>
          </div>
          <div class="balance-info">
            <p class="balance-label">{{ getBalanceLabel(type) }}</p>
            <p class="balance-value">{{ balance }}<span class="balance-unit">天</span></p>
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- 请假申请表单 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="form-card" shadow="never">
          <template #header>
            <span>填写请假申请</span>
          </template>
          <el-form
            ref="leaveFormRef"
            :model="leaveForm"
            :rules="leaveRules"
            label-position="top"
            @submit.prevent="handleSubmit"
          >
            <el-form-item label="请假类型" prop="leaveType">
              <el-select v-model="leaveForm.leaveType" placeholder="请选择请假类型" clearable style="width: 100%">
                <el-option label="年假" value="annual" />
                <el-option label="病假" value="sick" />
                <el-option label="事假" value="personal" />
                <el-option label="婚假" value="marriage" />
                <el-option label="产假" value="maternity" />
                <el-option label="丧假" value="funeral" />
              </el-select>
            </el-form-item>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="开始日期" prop="startDate">
                  <el-date-picker
                    v-model="leaveForm.startDate"
                    type="date"
                    placeholder="选择开始日期"
                    style="width: 100%"
                    :disabled-date="disabledStartDate"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="结束日期" prop="endDate">
                  <el-date-picker
                    v-model="leaveForm.endDate"
                    type="date"
                    placeholder="选择结束日期"
                    style="width: 100%"
                    :disabled-date="disabledEndDate"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="请假天数">
              <el-input v-model="leaveDays" readonly style="width: 100%">
                <template #append>天</template>
              </el-input>
            </el-form-item>
            
            <el-form-item label="请假原因" prop="reason">
              <el-input
                v-model="leaveForm.reason"
                type="textarea"
                :rows="4"
                placeholder="请详细描述请假原因"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
            
            <el-form-item label="紧急联系人">
              <el-input v-model="leaveForm.emergencyContact" placeholder="请输入紧急联系人姓名及电话" maxlength="50" />
            </el-form-item>
            
            <el-form-item>
              <el-checkbox v-model="leaveForm.isEmergency">
                紧急请假（事后补交申请）
              </el-checkbox>
              <p class="checkbox-hint">勾选此项表示您因紧急情况已先行休假，现补交申请</p>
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
      
      <el-col :span="12">
        <el-card class="records-card" shadow="never">
          <template #header>
            <span>我的申请记录</span>
            <el-select v-model="statusFilter" size="small" style="width: 120px" @change="loadApplications">
              <el-option label="全部" value="" />
              <el-option label="审批中" value="PENDING" />
              <el-option label="已通过" value="APPROVED" />
              <el-option label="已拒绝" value="REJECTED" />
              <el-option label="已取消" value="CANCELLED" />
            </el-select>
          </template>
          <div class="records-list" v-loading="recordsLoading">
            <div class="record-item" v-for="record in leaveApplications" :key="record.id">
              <div class="record-header">
                <el-tag :type="getStatusTag(record.status)" size="small">
                  {{ getStatusText(record.status) }}
                </el-tag>
                <span class="record-type">{{ getLeaveTypeText(record.leaveType) }}</span>
              </div>
              <div class="record-content">
                <p class="record-date">
                  <el-icon class="record-icon"><DatePicker /></el-icon>
                  {{ record.startDate }} 至 {{ record.endDate }}（共{{ record.days }}天）
                </p>
                <p class="record-reason" :title="record.reason">
                  <el-icon class="record-icon"><Document /></el-icon>
                  {{ record.reason || '无' }}
                </p>
                <p class="record-time">
                  <el-icon class="record-icon"><Clock /></el-icon>
                  申请时间：{{ formatTime(record.createTime) }}
                </p>
              </div>
              <div class="record-actions" v-if="record.status === 'PENDING'">
                <el-button type="danger" size="small" link @click="handleCancel(record.id)">
                  取消申请
                </el-button>
              </div>
            </div>
            <div class="empty-state" v-if="leaveApplications.length === 0">
              <el-icon><Tickets /></el-icon>
              <p>暂无请假记录</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { leaveApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { LeaveApplication, LeaveBalance } from '../types'

const pageTitle = '请假申请'
const userStore = useUserStore()

const leaveFormRef = ref<FormInstance>()
const submitLoading = ref(false)
const recordsLoading = ref(false)
const statusFilter = ref('')

const leaveBalance = ref<LeaveBalance>({
  annual: 5,
  sick: 3,
  personal: 2,
  marriage: 10,
  maternity: 98,
  funeral: 3
})

const leaveApplications = ref<LeaveApplication[]>([])

const leaveForm = ref({
  leaveType: '',
  startDate: '',
  endDate: '',
  reason: '',
  emergencyContact: '',
  isEmergency: false
})

const leaveRules: FormRules = {
  leaveType: [
    { required: true, message: '请选择请假类型', trigger: 'change' }
  ],
  startDate: [
    { required: true, message: '请选择开始日期', trigger: 'change' }
  ],
  endDate: [
    { required: true, message: '请选择结束日期', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请填写请假原因', trigger: 'blur' },
    { min: 5, max: 500, message: '请假原因在 5 到 500 个字符之间', trigger: 'blur' }
  ]
}

const leaveDays = computed(() => {
  if (!leaveForm.value.startDate || !leaveForm.value.endDate) return '0'
  
  const start = new Date(leaveForm.value.startDate)
  const end = new Date(leaveForm.value.endDate)
  const diff = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24)) + 1
  return Math.max(0, diff).toString()
})

const getBalanceIcon = (type: string) => {
  const icons: Record<string, string> = {
    annual: 'Sunny',
    sick: 'FirstAidKit',
    personal: 'User',
    marriage: 'Sold',
    maternity: 'Female',
    funeral: 'InfoFilled'
  }
  return icons[type] || 'Document'
}

const getBalanceLabel = (type: string) => {
  const labels: Record<string, string> = {
    annual: '年假',
    sick: '病假',
    personal: '事假',
    marriage: '婚假',
    maternity: '产假',
    funeral: '丧假'
  }
  return labels[type] || type
}

const getLeaveTypeText = (type: string) => {
  const labels: Record<string, string> = {
    annual: '年假',
    sick: '病假',
    personal: '事假',
    marriage: '婚假',
    maternity: '产假',
    funeral: '丧假'
  }
  return labels[type] || type
}

const getStatusTag = (status: string) => {
  const tags: Record<string, string> = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
  }
  return (tags[status] as any) || 'info'
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    'PENDING': '审批中',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return texts[status] || status
}

const formatTime = (time: string) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 16)
}

const disabledStartDate = (date: Date) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date < today
}

const disabledEndDate = (date: Date) => {
  if (!leaveForm.value.startDate) return false
  const start = new Date(leaveForm.value.startDate)
  start.setHours(0, 0, 0, 0)
  return date < start
}

const handleSubmit = async () => {
  if (!leaveFormRef.value) return
  
  try {
    await leaveFormRef.value.validate()
    
    if (!userStore.userInfo?.id) {
      ElMessage.error('请先登录')
      return
    }
    
    if (parseInt(leaveDays.value) <= 0) {
      ElMessage.error('结束日期必须大于或等于开始日期')
      return
    }
    
    submitLoading.value = true
    
    await leaveApi.submitApplication({
      employeeId: userStore.userInfo.id,
      leaveType: leaveForm.value.leaveType,
      startDate: leaveForm.value.startDate,
      endDate: leaveForm.value.endDate,
      days: parseInt(leaveDays.value),
      reason: leaveForm.value.reason,
      emergencyContact: leaveForm.value.emergencyContact,
      isEmergency: leaveForm.value.isEmergency
    })
    
    ElMessage.success('请假申请提交成功')
    handleReset()
    await loadApplications()
  } catch (error) {
    console.error('提交申请失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleReset = () => {
  leaveForm.value = {
    leaveType: '',
    startDate: '',
    endDate: '',
    reason: '',
    emergencyContact: '',
    isEmergency: false
  }
  leaveFormRef.value?.resetFields()
}

const handleCancel = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要取消该请假申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await leaveApi.cancelApplication(id)
    ElMessage.success('申请已取消')
    await loadApplications()
  } catch {
    // 用户取消
  }
}

const loadBalance = async () => {
  if (!userStore.userInfo?.id) return
  try {
    const res = await leaveApi.getBalance(userStore.userInfo.id)
    leaveBalance.value = res.data
  } catch (error) {
    console.error('加载假期余额失败:', error)
  }
}

const loadApplications = async () => {
  if (!userStore.userInfo?.id) return
  recordsLoading.value = true
  try {
    const res = await leaveApi.getApplications(userStore.userInfo.id, statusFilter.value)
    leaveApplications.value = res.data
  } catch (error) {
    console.error('加载申请记录失败:', error)
  } finally {
    recordsLoading.value = false
  }
}

onMounted(() => {
  loadBalance()
  loadApplications()
})
</script>

<style scoped>
.leave-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.balance-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.balance-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s;
}

.balance-item:hover {
  background: #ecf5ff;
  transform: translateY(-2px);
}

.balance-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.balance-icon.annual {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.balance-icon.sick {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
}

.balance-icon.personal {
  background: linear-gradient(135deg, #409eff 0%, #79bbff 100%);
}

.balance-icon.marriage {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
}

.balance-icon.maternity {
  background: linear-gradient(135deg, #d87fd8 0%, #e6a2e6 100%);
}

.balance-icon.funeral {
  background: linear-gradient(135deg, #909399 0%, #b1b3b8 100%);
}

.balance-info .balance-label {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #909399;
}

.balance-info .balance-value {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}

.balance-unit {
  font-size: 16px;
  color: #909399;
  margin-left: 4px;
}

.form-card,
.records-card {
  height: 100%;
}

.checkbox-hint {
  margin: 4px 0 0 0;
  font-size: 12px;
  color: #909399;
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
  align-items: center;
  gap: 8px;
}

.record-icon {
  font-size: 14px;
  color: #909399;
}

.record-reason {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 300px;
}

.record-time {
  color: #909399 !important;
  font-size: 12px !important;
}

.record-actions {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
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
