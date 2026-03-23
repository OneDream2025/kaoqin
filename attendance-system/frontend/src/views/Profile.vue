<template>
  <div class="profile-page">
    <div class="page-header">
      <h1 class="page-title">个人中心</h1>
      <p class="page-subtitle">查看和管理您的个人信息</p>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8">
        <div class="card profile-card">
          <div class="avatar-section">
            <el-avatar :size="80" class="avatar">
              {{ userStore.employeeName.charAt(0) }}
            </el-avatar>
            <h2 class="name">{{ userStore.employeeName }}</h2>
            <p class="department">{{ userStore.department }}</p>
          </div>
          <div class="info-list">
            <div class="info-item">
              <span class="label">工号</span>
              <span class="value">{{ employee?.employeeNo || '--' }}</span>
            </div>
            <div class="info-item">
              <span class="label">职位</span>
              <span class="value">{{ employee?.position || '--' }}</span>
            </div>
            <div class="info-item">
              <span class="label">电话</span>
              <span class="value">{{ employee?.phone || '--' }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱</span>
              <span class="value">{{ employee?.email || '--' }}</span>
            </div>
            <div class="info-item">
              <span class="label">状态</span>
              <el-tag :type="employee?.status === 'active' ? 'success' : 'info'" size="small">
                {{ employee?.status === 'active' ? '在职' : '离职' }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-col>
      
      <el-col :span="16">
        <div class="card">
          <div class="card-header">
            <span class="card-title">本月考勤概览</span>
          </div>
          <el-row :gutter="20">
            <el-col :span="6" v-for="stat in statsData" :key="stat.label">
              <div class="stat-box">
                <div class="stat-value" :class="stat.class">{{ stat.value }}</div>
                <div class="stat-label">{{ stat.label }}</div>
              </div>
            </el-col>
          </el-row>
        </div>
        
        <div class="card" style="margin-top: 20px;">
          <div class="card-header">
            <span class="card-title">假期余额</span>
          </div>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="leave-box">
                <div class="leave-title">年假</div>
                <div class="leave-value">
                  {{ leaveStore.balance?.annualRemaining || 0 }} / {{ leaveStore.balance?.annualLeave || 0 }}
                  <span class="leave-unit">天</span>
                </div>
                <el-progress
                  :percentage="annualPercentage"
                  :stroke-width="8"
                  :show-text="false"
                />
              </div>
            </el-col>
            <el-col :span="8">
              <div class="leave-box">
                <div class="leave-title">病假</div>
                <div class="leave-value">
                  {{ leaveStore.balance?.sickRemaining || 0 }} / {{ leaveStore.balance?.sickLeave || 0 }}
                  <span class="leave-unit">天</span>
                </div>
                <el-progress
                  :percentage="sickPercentage"
                  :stroke-width="8"
                  :show-text="false"
                  status="exception"
                />
              </div>
            </el-col>
            <el-col :span="8">
              <div class="leave-box">
                <div class="leave-title">事假已用</div>
                <div class="leave-value">
                  {{ leaveStore.balance?.personalUsed || 0 }}
                  <span class="leave-unit">天</span>
                </div>
                <el-progress
                  :percentage="Math.min((leaveStore.balance?.personalUsed || 0) * 10, 100)"
                  :stroke-width="8"
                  :show-text="false"
                  status="warning"
                />
              </div>
            </el-col>
          </el-row>
        </div>
        
        <div class="card" style="margin-top: 20px;">
          <div class="card-header">
            <span class="card-title">账户操作</span>
          </div>
          <div class="action-buttons">
            <el-button type="danger" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { useAttendanceStore } from '@/stores/attendance'
import { useLeaveStore } from '@/stores/leave'

const router = useRouter()
const userStore = useUserStore()
const attendanceStore = useAttendanceStore()
const leaveStore = useLeaveStore()

const employee = computed(() => userStore.employee)

const stats = computed(() => attendanceStore.stats)

const statsData = computed(() => [
  { label: '正常出勤', value: stats.value?.normalDays || 0, class: 'normal' },
  { label: '迟到', value: stats.value?.lateDays || 0, class: 'late' },
  { label: '早退', value: stats.value?.earlyDays || 0, class: 'early' },
  { label: '请假', value: stats.value?.leaveDays || 0, class: 'leave' }
])

const annualPercentage = computed(() => {
  const balance = leaveStore.balance
  if (!balance || !balance.annualLeave) return 0
  return Math.round((balance.annualRemaining / balance.annualLeave) * 100)
})

const sickPercentage = computed(() => {
  const balance = leaveStore.balance
  if (!balance || !balance.sickLeave) return 0
  return Math.round((balance.sickRemaining / balance.sickLeave) * 100)
})

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning'
    })
    userStore.logout()
    router.push('/login')
  } catch (error) {
    // 用户取消
  }
}

onMounted(async () => {
  await Promise.all([
    userStore.loadEmployee(),
    attendanceStore.loadStats(dayjs().format('YYYY-MM')),
    leaveStore.loadBalance()
  ])
})
</script>

<style scoped lang="scss">
.profile-page {
  .profile-card {
    .avatar-section {
      text-align: center;
      padding: 20px 0;
      border-bottom: 1px solid #eee;
      margin-bottom: 20px;
      
      .avatar {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        font-size: 32px;
        margin-bottom: 16px;
      }
      
      .name {
        font-size: 20px;
        color: #1a202c;
        margin-bottom: 4px;
      }
      
      .department {
        color: #718096;
        font-size: 14px;
      }
    }
    
    .info-list {
      .info-item {
        display: flex;
        justify-content: space-between;
        padding: 12px 0;
        border-bottom: 1px solid #f7fafc;
        
        &:last-child {
          border-bottom: none;
        }
        
        .label {
          color: #718096;
        }
        
        .value {
          color: #1a202c;
          font-weight: 500;
        }
      }
    }
  }
  
  .stat-box {
    background: #f7fafc;
    border-radius: 8px;
    padding: 16px;
    text-align: center;
    
    .stat-value {
      font-size: 24px;
      font-weight: 700;
      margin-bottom: 8px;
      
      &.normal { color: #38a169; }
      &.late { color: #ed8936; }
      &.early { color: #d69e2e; }
      &.leave { color: #667eea; }
    }
    
    .stat-label {
      color: #718096;
      font-size: 14px;
    }
  }
  
  .leave-box {
    background: #f7fafc;
    border-radius: 8px;
    padding: 16px;
    
    .leave-title {
      color: #718096;
      font-size: 14px;
      margin-bottom: 8px;
    }
    
    .leave-value {
      font-size: 24px;
      font-weight: 700;
      color: #1a202c;
      margin-bottom: 12px;
      
      .leave-unit {
        font-size: 14px;
        color: #718096;
        font-weight: normal;
      }
    }
  }
  
  .action-buttons {
    padding: 16px 0;
  }
}
</style>
