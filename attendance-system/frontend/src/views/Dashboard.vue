<template>
  <div class="dashboard">
    <div class="page-header">
      <h1 class="page-title">欢迎回来，{{ userStore.employeeName }}</h1>
      <p class="page-subtitle">今天是 {{ todayDate }}</p>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon normal">
            <el-icon :size="24"><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats?.normalDays || 0 }}</div>
            <div class="stat-label">正常出勤</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon late">
            <el-icon :size="24"><Clock /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats?.lateDays || 0 }}</div>
            <div class="stat-label">迟到</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon early">
            <el-icon :size="24"><Timer /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats?.earlyDays || 0 }}</div>
            <div class="stat-label">早退</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon leave">
            <el-icon :size="24"><Calendar /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats?.leaveDays || 0 }}</div>
            <div class="stat-label">请假</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <div class="card">
          <div class="card-header">
            <span class="card-title">今日打卡状态</span>
          </div>
          <div class="checkin-status">
            <div class="status-item">
              <div class="status-label">上班打卡</div>
              <div class="status-time">
                {{ attendanceStore.todayRecord?.checkinTime || '--:--' }}
              </div>
              <el-tag
                :type="checkinStatusType"
                size="small"
              >
                {{ checkinStatusText }}
              </el-tag>
            </div>
            <div class="status-item">
              <div class="status-label">下班打卡</div>
              <div class="status-time">
                {{ attendanceStore.todayRecord?.checkoutTime || '--:--' }}
              </div>
              <el-tag
                :type="checkoutStatusType"
                size="small"
              >
                {{ checkoutStatusText }}
              </el-tag>
            </div>
          </div>
          <div class="checkin-action">
            <el-button
              type="primary"
              size="large"
              :disabled="hasCheckedIn && hasCheckedOut"
              @click="goToCheckin"
            >
              {{ hasCheckedIn && hasCheckedOut ? '今日已完成打卡' : '立即打卡' }}
            </el-button>
          </div>
        </div>
      </el-col>
      
      <el-col :span="12">
        <div class="card">
          <div class="card-header">
            <span class="card-title">假期余额</span>
          </div>
          <div class="leave-balance">
            <div class="balance-item">
              <div class="balance-label">年假</div>
              <el-progress
                :percentage="annualPercentage"
                :stroke-width="12"
                :format="annualFormat"
              />
            </div>
            <div class="balance-item">
              <div class="balance-label">病假</div>
              <el-progress
                :percentage="sickPercentage"
                :stroke-width="12"
                :format="sickFormat"
                status="exception"
              />
            </div>
            <div class="balance-item">
              <div class="balance-label">事假已用</div>
              <el-progress
                :percentage="personalPercentage"
                :stroke-width="12"
                :format="personalFormat"
                status="warning"
              />
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <div class="card">
          <div class="card-header">
            <span class="card-title">最近打卡记录</span>
            <el-button type="primary" link @click="goToHistory">
              查看更多
            </el-button>
          </div>
          <el-table :data="recentRecords" stripe>
            <el-table-column prop="attendanceDate" label="日期" width="150" />
            <el-table-column prop="checkinTime" label="上班时间" width="120">
              <template #default="{ row }">
                {{ row.checkinTime || '--:--' }}
              </template>
            </el-table-column>
            <el-table-column prop="checkoutTime" label="下班时间" width="120">
              <template #default="{ row }">
                {{ row.checkoutTime || '--:--' }}
              </template>
            </el-table-column>
            <el-table-column prop="checkinStatus" label="状态">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.checkinStatus)" size="small">
                  {{ getStatusText(row.checkinStatus) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { useAttendanceStore } from '@/stores/attendance'
import { useLeaveStore } from '@/stores/leave'

const router = useRouter()
const userStore = useUserStore()
const attendanceStore = useAttendanceStore()
const leaveStore = useLeaveStore()

const todayDate = computed(() => {
  return dayjs().format('YYYY年MM月DD日 dddd')
})

const stats = computed(() => attendanceStore.stats)

const hasCheckedIn = computed(() => !!attendanceStore.todayRecord?.checkinTime)
const hasCheckedOut = computed(() => !!attendanceStore.todayRecord?.checkoutTime)

const checkinStatusType = computed(() => {
  const status = attendanceStore.todayRecord?.checkinStatus
  return status === 'late' ? 'danger' : 'success'
})

const checkinStatusText = computed(() => {
  if (!hasCheckedIn.value) return '未打卡'
  return attendanceStore.todayRecord?.checkinStatus === 'late' ? '迟到' : '正常'
})

const checkoutStatusType = computed(() => {
  const status = attendanceStore.todayRecord?.checkoutStatus
  return status === 'early' ? 'warning' : 'success'
})

const checkoutStatusText = computed(() => {
  if (!hasCheckedOut.value) return '未打卡'
  return attendanceStore.todayRecord?.checkoutStatus === 'early' ? '早退' : '正常'
})

const recentRecords = computed(() => {
  return attendanceStore.historyRecords.slice(0, 5)
})

const annualPercentage = computed(() => {
  const balance = leaveStore.balance
  if (!balance) return 0
  const total = balance.annualLeave || 0
  const remaining = balance.annualRemaining || 0
  return total > 0 ? Math.round((remaining / total) * 100) : 0
})

const sickPercentage = computed(() => {
  const balance = leaveStore.balance
  if (!balance) return 0
  const total = balance.sickLeave || 0
  const remaining = balance.sickRemaining || 0
  return total > 0 ? Math.round((remaining / total) * 100) : 0
})

const personalPercentage = computed(() => {
  const balance = leaveStore.balance
  if (!balance) return 0
  return balance.personalUsed || 0
})

function annualFormat(percentage: number) {
  const balance = leaveStore.balance
  return `${balance?.annualRemaining || 0}/${balance?.annualLeave || 0}天`
}

function sickFormat(percentage: number) {
  const balance = leaveStore.balance
  return `${balance?.sickRemaining || 0}/${balance?.sickLeave || 0}天`
}

function personalFormat(percentage: number) {
  return `${leaveStore.balance?.personalUsed || 0}天`
}

function getStatusType(status: string) {
  switch (status) {
    case 'late': return 'danger'
    case 'early': return 'warning'
    default: return 'success'
  }
}

function getStatusText(status: string) {
  switch (status) {
    case 'late': return '迟到'
    case 'early': return '早退'
    default: return '正常'
  }
}

function goToCheckin() {
  router.push('/checkin')
}

function goToHistory() {
  router.push('/history')
}

onMounted(async () => {
  await Promise.all([
    attendanceStore.loadTodayRecord(),
    attendanceStore.loadStats(dayjs().format('YYYY-MM')),
    attendanceStore.loadHistory(dayjs().format('YYYY-MM')),
    leaveStore.loadBalance()
  ])
})
</script>

<style scoped lang="scss">
.dashboard {
  .stat-card {
    background: white;
    border-radius: 12px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    
    .stat-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      
      &.normal {
        background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
      }
      
      &.late {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.early {
        background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
      }
      
      &.leave {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
    }
    
    .stat-content {
      .stat-value {
        font-size: 28px;
        font-weight: 700;
        color: #1a202c;
      }
      
      .stat-label {
        font-size: 14px;
        color: #718096;
      }
    }
  }
  
  .checkin-status {
    display: flex;
    justify-content: space-around;
    padding: 20px 0;
    
    .status-item {
      text-align: center;
      
      .status-label {
        font-size: 14px;
        color: #718096;
        margin-bottom: 8px;
      }
      
      .status-time {
        font-size: 32px;
        font-weight: 700;
        color: #1a202c;
        margin-bottom: 8px;
      }
    }
  }
  
  .checkin-action {
    text-align: center;
    padding-top: 16px;
    border-top: 1px solid #eee;
  }
  
  .leave-balance {
    padding: 10px 0;
    
    .balance-item {
      margin-bottom: 20px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .balance-label {
        font-size: 14px;
        color: #4a5568;
        margin-bottom: 8px;
      }
    }
  }
}
</style>
