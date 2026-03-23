<template>
  <div class="leave-page">
    <div class="page-header">
      <h1 class="page-title">请假申请</h1>
      <p class="page-subtitle">申请休假，请提前填写申请表</p>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8">
        <div class="balance-card">
          <div class="balance-icon annual">
            <el-icon :size="24"><Calendar /></el-icon>
          </div>
          <div class="balance-content">
            <h4>年假余额</h4>
            <p class="balance-number">
              {{ leaveStore.balance?.annualRemaining || 0 }}
              <span class="balance-unit">天</span>
            </p>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="balance-card">
          <div class="balance-icon sick">
            <el-icon :size="24"><FirstAidKit /></el-icon>
          </div>
          <div class="balance-content">
            <h4>病假余额</h4>
            <p class="balance-number">
              {{ leaveStore.balance?.sickRemaining || 0 }}
              <span class="balance-unit">天</span>
            </p>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="balance-card">
          <div class="balance-icon personal">
            <el-icon :size="24"><User /></el-icon>
          </div>
          <div class="balance-content">
            <h4>事假已用</h4>
            <p class="balance-number">
              {{ leaveStore.balance?.personalUsed || 0 }}
              <span class="balance-unit">天</span>
            </p>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <div class="card">
          <div class="card-header">
            <span class="card-title">填写请假申请</span>
          </div>
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="100px"
          >
            <el-form-item label="请假类型" prop="leaveType">
              <el-select v-model="form.leaveType" placeholder="请选择请假类型" style="width: 100%;">
                <el-option label="年假" value="annual" />
                <el-option label="病假" value="sick" />
                <el-option label="事假" value="personal" />
                <el-option label="婚假" value="marriage" />
                <el-option label="产假" value="maternity" />
                <el-option label="丧假" value="funeral" />
              </el-select>
            </el-form-item>
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker
                v-model="form.startDate"
                type="date"
                placeholder="选择开始日期"
                style="width: 100%;"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker
                v-model="form.endDate"
                type="date"
                placeholder="选择结束日期"
                style="width: 100%;"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            <el-form-item label="请假天数">
              <el-input :model-value="leaveDays" readonly placeholder="自动计算" />
            </el-form-item>
            <el-form-item label="请假原因" prop="reason">
              <el-input
                v-model="form.reason"
                type="textarea"
                :rows="4"
                placeholder="请详细描述请假原因"
              />
            </el-form-item>
            <el-form-item label="紧急联系人">
              <el-input v-model="form.emergencyContact" placeholder="请输入紧急联系人姓名及电话" />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="form.isEmergency">
                紧急请假（事后补交申请）
              </el-checkbox>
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
            <span class="card-title">我的申请记录</span>
          </div>
          <div class="application-list">
            <div
              v-for="app in leaveStore.applications"
              :key="app.id"
              class="application-item"
            >
              <div class="application-info">
                <div class="application-header">
                  <span class="application-type">{{ getLeaveTypeName(app.leaveType) }}</span>
                  <el-tag v-if="app.isEmergency" type="danger" size="small">紧急</el-tag>
                </div>
                <div class="application-meta">
                  <span>{{ app.startDate }} 至 {{ app.endDate }}</span>
                  <span>{{ app.days }}天</span>
                </div>
                <div class="approval-steps">
                  <div
                    v-for="(step, index) in getApprovalSteps(app.status)"
                    :key="index"
                    :class="['step', step.status]"
                  >
                    <span class="step-number">{{ index + 1 }}</span>
                    <span class="step-text">{{ step.name }}</span>
                  </div>
                </div>
              </div>
              <div class="application-actions">
                <el-tag :type="getStatusType(app.status)">
                  {{ getStatusText(app.status) }}
                </el-tag>
                <el-button
                  v-if="app.status === 'pending'"
                  type="danger"
                  size="small"
                  link
                  @click="handleCancel(app.id)"
                >
                  撤销
                </el-button>
              </div>
            </div>
            <el-empty v-if="leaveStore.applications.length === 0" description="暂无申请记录" />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useLeaveStore } from '@/stores/leave'

const leaveStore = useLeaveStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  leaveType: '',
  startDate: dayjs().format('YYYY-MM-DD'),
  endDate: dayjs().add(1, 'day').format('YYYY-MM-DD'),
  reason: '',
  emergencyContact: '',
  isEmergency: false
})

const rules = {
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请填写请假原因', trigger: 'blur' }]
}

const leaveDays = computed(() => {
  if (!form.startDate || !form.endDate) return ''
  const start = dayjs(form.startDate)
  const end = dayjs(form.endDate)
  const days = end.diff(start, 'day') + 1
  return days > 0 ? `${days} 天` : ''
})

function getLeaveTypeName(type: string) {
  const map: Record<string, string> = {
    annual: '年假',
    sick: '病假',
    personal: '事假',
    marriage: '婚假',
    maternity: '产假',
    funeral: '丧假'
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
    pending: '待审批',
    approved: '已批准',
    rejected: '已拒绝',
    cancelled: '已撤销'
  }
  return map[status] || status
}

function getApprovalSteps(status: string) {
  const steps = [
    { name: '提交申请', status: 'done' },
    { name: '领导审批', status: 'pending' },
    { name: 'HR备案', status: 'pending' }
  ]
  
  if (status === 'pending') {
    steps[1].status = 'current'
  } else if (status === 'approved') {
    steps[1].status = 'done'
    steps[2].status = 'done'
  } else if (status === 'rejected') {
    steps[1].status = 'rejected'
  } else if (status === 'cancelled') {
    steps[1].status = 'cancelled'
    steps[2].status = 'cancelled'
  }
  
  return steps
}

async function handleSubmit() {
  const valid = await formRef.value?.validate()
  if (!valid) return
  
  loading.value = true
  try {
    await leaveStore.apply({
      leaveType: form.leaveType,
      startDate: form.startDate,
      endDate: form.endDate,
      reason: form.reason,
      emergencyContact: form.emergencyContact,
      isEmergency: form.isEmergency
    })
    ElMessage.success('请假申请已提交')
    resetForm()
  } catch (error) {
    ElMessage.error('提交失败，请重试')
  } finally {
    loading.value = false
  }
}

async function handleCancel(id: number) {
  try {
    await ElMessageBox.confirm('确定要撤销该请假申请吗？', '提示', {
      type: 'warning'
    })
    await leaveStore.cancel(id)
    ElMessage.success('申请已撤销')
  } catch (error) {
    // 用户取消
  }
}

function resetForm() {
  formRef.value?.resetFields()
  form.startDate = dayjs().format('YYYY-MM-DD')
  form.endDate = dayjs().add(1, 'day').format('YYYY-MM-DD')
  form.isEmergency = false
}

onMounted(async () => {
  await Promise.all([
    leaveStore.loadApplications(),
    leaveStore.loadBalance()
  ])
})
</script>

<style scoped lang="scss">
.leave-page {
  .balance-card {
    background: white;
    border-radius: 12px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    
    .balance-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      
      &.annual {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      
      &.sick {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.personal {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
    }
    
    .balance-content {
      h4 {
        font-size: 14px;
        color: #718096;
        margin-bottom: 4px;
      }
      
      .balance-number {
        font-size: 28px;
        font-weight: 700;
        color: #1a202c;
        
        .balance-unit {
          font-size: 14px;
          color: #718096;
        }
      }
    }
  }
  
  .application-list {
    max-height: 500px;
    overflow-y: auto;
  }
  
  .application-item {
    padding: 16px;
    border-bottom: 1px solid #eee;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    
    &:last-child {
      border-bottom: none;
    }
    
    .application-info {
      .application-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 8px;
        
        .application-type {
          font-weight: 600;
          color: #1a202c;
        }
      }
      
      .application-meta {
        display: flex;
        gap: 16px;
        color: #718096;
        font-size: 14px;
        margin-bottom: 12px;
      }
      
      .approval-steps {
        display: flex;
        gap: 8px;
        
        .step {
          display: flex;
          align-items: center;
          gap: 4px;
          padding: 4px 8px;
          background: #f7fafc;
          border-radius: 4px;
          font-size: 12px;
          
          .step-number {
            width: 18px;
            height: 18px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #cbd5e0;
            color: white;
            font-size: 10px;
          }
          
          &.done .step-number {
            background: #38a169;
          }
          
          &.current .step-number {
            background: #ed8936;
            animation: pulse 1.5s infinite;
          }
          
          &.rejected .step-number {
            background: #e53e3e;
          }
          
          &.cancelled .step-number {
            background: #a0aec0;
          }
        }
      }
    }
    
    .application-actions {
      display: flex;
      flex-direction: column;
      align-items: flex-end;
      gap: 8px;
    }
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}
</style>
