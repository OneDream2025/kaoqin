<template>
  <div class="exception-page">
    <div class="page-header">
      <h1 class="page-title">异常处理</h1>
      <p class="page-subtitle">提交考勤异常申请，如忘记打卡、设备故障等情况</p>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="card">
          <div class="card-header">
            <span class="card-title">提交异常申请</span>
          </div>
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="100px"
          >
            <el-form-item label="异常类型" prop="exceptionType">
              <el-select v-model="form.exceptionType" placeholder="请选择异常类型" style="width: 100%;">
                <el-option label="忘记打卡" value="forgot" />
                <el-option label="设备故障" value="device" />
                <el-option label="外出办公" value="outside" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
            <el-form-item label="异常日期" prop="exceptionDate">
              <el-date-picker
                v-model="form.exceptionDate"
                type="date"
                placeholder="选择异常日期"
                style="width: 100%;"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            <el-form-item label="关联打卡">
              <el-select v-model="form.attendanceId" placeholder="选择关联打卡记录（可选）" style="width: 100%;" clearable>
                <el-option
                  v-for="record in recentRecords"
                  :key="record.id"
                  :label="`${record.attendanceDate} ${record.checkinTime || '--:--'}`"
                  :value="record.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="说明" prop="reason">
              <el-input
                v-model="form.reason"
                type="textarea"
                :rows="4"
                placeholder="请详细描述异常情况"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleSubmit">
                提交申请
              </el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
      
      <el-col :span="12">
        <div class="card">
          <div class="card-header">
            <span class="card-title">我的异常申请</span>
          </div>
          <div class="exception-list">
            <div
              v-for="item in exceptionList"
              :key="item.id"
              class="exception-item"
            >
              <div class="exception-info">
                <div class="exception-header">
                  <span class="exception-type">{{ getExceptionTypeName(item.exceptionType) }}</span>
                  <el-tag :type="getStatusType(item.status)" size="small">
                    {{ getStatusText(item.status) }}
                  </el-tag>
                </div>
                <div class="exception-meta">
                  <span>{{ item.exceptionDate }}</span>
                </div>
                <div class="exception-reason">
                  {{ item.reason || '无说明' }}
                </div>
              </div>
              <div class="exception-actions">
                <el-button
                  v-if="item.status === 'pending'"
                  type="danger"
                  size="small"
                  link
                  @click="handleCancel(item.id)"
                >
                  撤销
                </el-button>
              </div>
            </div>
            <el-empty v-if="exceptionList.length === 0" description="暂无异常申请" />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { useAttendanceStore } from '@/stores/attendance'
import { exceptionApi } from '@/api/exception'
import type { ExceptionRecord } from '@/types'

const userStore = useUserStore()
const attendanceStore = useAttendanceStore()

const formRef = ref()
const loading = ref(false)
const exceptionList = ref<ExceptionRecord[]>([])

const form = reactive({
  exceptionType: '',
  exceptionDate: dayjs().format('YYYY-MM-DD'),
  attendanceId: undefined as number | undefined,
  reason: ''
})

const rules = {
  exceptionType: [{ required: true, message: '请选择异常类型', trigger: 'change' }],
  exceptionDate: [{ required: true, message: '请选择异常日期', trigger: 'change' }],
  reason: [{ required: true, message: '请填写异常说明', trigger: 'blur' }]
}

const recentRecords = computed(() => attendanceStore.historyRecords.slice(0, 10))

import { computed } from 'vue'

function getExceptionTypeName(type: string) {
  const map: Record<string, string> = {
    forgot: '忘记打卡',
    device: '设备故障',
    outside: '外出办公',
    other: '其他'
  }
  return map[type] || type
}

function getStatusType(status: string) {
  const map: Record<string, string> = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    cancelled: 'info'
  }
  return map[status] || 'info'
}

function getStatusText(status: string) {
  const map: Record<string, string> = {
    pending: '待处理',
    approved: '已批准',
    rejected: '已拒绝',
    cancelled: '已撤销'
  }
  return map[status] || status
}

async function loadExceptionList() {
  try {
    const res = await exceptionApi.getList(userStore.employeeId)
    exceptionList.value = res.data
  } catch (error) {
    exceptionList.value = []
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate()
  if (!valid) return
  
  loading.value = true
  try {
    await exceptionApi.create({
      employeeId: userStore.employeeId,
      exceptionType: form.exceptionType,
      exceptionDate: form.exceptionDate,
      attendanceId: form.attendanceId,
      reason: form.reason
    })
    ElMessage.success('异常申请已提交')
    resetForm()
    await loadExceptionList()
  } catch (error) {
    ElMessage.error('提交失败，请重试')
  } finally {
    loading.value = false
  }
}

async function handleCancel(id: number) {
  try {
    await ElMessageBox.confirm('确定要撤销该异常申请吗？', '提示', {
      type: 'warning'
    })
    await exceptionApi.cancel(id)
    ElMessage.success('申请已撤销')
    await loadExceptionList()
  } catch (error) {
    // 用户取消
  }
}

function resetForm() {
  formRef.value?.resetFields()
  form.exceptionDate = dayjs().format('YYYY-MM-DD')
  form.attendanceId = undefined
}

onMounted(async () => {
  await Promise.all([
    attendanceStore.loadHistory(dayjs().format('YYYY-MM')),
    loadExceptionList()
  ])
})
</script>

<style scoped lang="scss">
.exception-page {
  .exception-list {
    max-height: 500px;
    overflow-y: auto;
  }
  
  .exception-item {
    padding: 16px;
    border-bottom: 1px solid #eee;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    
    &:last-child {
      border-bottom: none;
    }
    
    .exception-info {
      flex: 1;
      
      .exception-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 8px;
        
        .exception-type {
          font-weight: 600;
          color: #1a202c;
        }
      }
      
      .exception-meta {
        color: #718096;
        font-size: 14px;
        margin-bottom: 8px;
      }
      
      .exception-reason {
        color: #4a5568;
        font-size: 14px;
        line-height: 1.5;
      }
    }
    
    .exception-actions {
      margin-left: 16px;
    }
  }
}
</style>
