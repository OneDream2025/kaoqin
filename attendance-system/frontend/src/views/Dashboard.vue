<template>
  <div class="dashboard-container">
    <el-page-header :content="pageTitle" />
    
    <!-- 欢迎区域 -->
    <el-card class="welcome-card" shadow="never">
      <div class="welcome-content">
        <div>
          <h2>早上好，{{ userName }}！</h2>
          <p>今天是 {{ todayDate }}，祝您工作愉快！</p>
        </div>
        <div class="weather-info">
          <el-icon><Sunny /></el-icon>
          <span>多云 22°~30°</span>
        </div>
      </div>
    </el-card>

    <!-- 今日考勤状态 -->
    <el-card class="status-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>今日考勤状态</span>
          <el-button type="primary" size="small" @click="goToCheckin">
            <el-icon><Position /></el-icon>
            立即打卡
          </el-button>
        </div>
      </template>
      <div class="status-grid">
        <div class="status-item" :class="{ active: todayRecord?.checkinTime }">
          <div class="status-icon work">
            <el-icon><ArrowRightBold /></el-icon>
          </div>
          <div class="status-info">
            <h4>上班打卡</h4>
            <p class="time">{{ todayRecord?.checkinTime || '--:--' }}</p>
            <p class="status" :class="getStatusClass(todayRecord?.checkinStatus)">
              {{ getStatusText(todayRecord?.checkinStatus, '上班') }}
            </p>
          </div>
        </div>
        <div class="status-item" :class="{ active: todayRecord?.checkoutTime }">
          <div class="status-icon off">
            <el-icon><ArrowLeftBold /></el-icon>
          </div>
          <div class="status-info">
            <h4>下班打卡</h4>
            <p class="time">{{ todayRecord?.checkoutTime || '--:--' }}</p>
            <p class="status" :class="getStatusClass(todayRecord?.checkoutStatus)">
              {{ getStatusText(todayRecord?.checkoutStatus, '下班') }}
            </p>
          </div>
        </div>
        <div class="status-item">
          <div class="status-icon duration">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="status-info">
            <h4>工作时长</h4>
            <p class="time">{{ workDuration }}</p>
            <p class="status status-normal">今日有效工时</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 统计数据 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="(stat, index) in statsList" :key="index">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-label">{{ stat.label }}</p>
              <p class="stat-value" :style="{ color: stat.textColor }">{{ stat.value }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 月度趋势和请假记录 -->
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <span>本月考勤趋势</span>
          </template>
          <div class="chart-placeholder">
            <el-icon><DataLine /></el-icon>
            <p>考勤数据图表区域</p>
            <p class="chart-tip">可集成 ECharts 等图表库展示趋势数据</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="recent-card" shadow="never">
          <template #header>
            <span>近期请假记录</span>
            <el-button type="text" size="small" @click="goToLeave">查看全部</el-button>
          </template>
          <div class="recent-list" v-if="recentLeaves.length > 0">
            <div class="recent-item" v-for="leave in recentLeaves" :key="leave.id">
              <div class="recent-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="recent-info">
                <p class="recent-type">{{ getLeaveTypeText(leave.leaveType) }}</p>
                <p class="recent-date">{{ leave.startDate }} ~ {{ leave.endDate }}</p>
              </div>
              <el-tag :type="getLeaveStatusTag(leave.status)" size="small">
                {{ getLeaveStatusText(leave.status) }}
              </el-tag>
            </div>
          </div>
          <div class="empty-state" v-else>
            <el-icon><Tickets /></el-icon>
            <p>暂无请假记录</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { attendanceApi, leaveApi } from '../api'
import type { AttendanceRecord, AttendanceStats, LeaveApplication } from '../types'

const router = useRouter()
const userStore = useUserStore()

const pageTitle = '考勤概览'
const todayRecord = ref<AttendanceRecord | null>(null)
const stats = ref<AttendanceStats>({
  normalDays: 0,
  lateDays: 0,
  earlyDays: 0,
  leaveDays: 0,
  absentDays: 0,
  workHours: 0
})
const recentLeaves = ref<LeaveApplication[]>([])

const userName = computed(() => {
  return userStore.userInfo?.name || '员工'
})

const todayDate = computed(() => {
  const now = new Date()
  const weekDays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  return `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${weekDays[now.getDay()]}`
})

const workDuration = computed(() => {
  if (!todayRecord.value?.workDuration) return '--小时'
  const hours = (todayRecord.value.workDuration / 60).toFixed(1)
  return `${hours}小时`
})

const statsList = computed(() => [
  { label: '正常出勤', value: `${stats.value.normalDays}天`, icon: 'SuccessFilled', color: 'linear-gradient(135deg, #67c23a 0%, #85ce61 100%)', textColor: '#67c23a' },
  { label: '迟到次数', value: `${stats.value.lateDays}次`, icon: 'WarningFilled', color: 'linear-gradient(135deg, #e6a23c 0%, #ebb563 100%)', textColor: '#e6a23c' },
  { label: '早退次数', value: `${stats.value.earlyDays}次`, icon: 'InfoFilled', color: 'linear-gradient(135deg, #409eff 0%, #79bbff 100%)', textColor: '#409eff' },
  { label: '请假天数', value: `${stats.value.leaveDays}天`, icon: 'Document', color: 'linear-gradient(135deg, #f56c6c 0%, #f78989 100%)', textColor: '#f56c6c' }
])

const getStatusClass = (status?: string) => {
  if (!status) return 'status-waiting'
  const map: Record<string, string> = {
    'NORMAL': 'status-normal',
    'LATE': 'status-late',
    'EARLY': 'status-early',
    'ABSENT': 'status-absent'
  }
  return map[status] || 'status-waiting'
}

const getStatusText = (status?: string, type: string = '') => {
  if (!status) return `未${type}`
  const map: Record<string, string> = {
    'NORMAL': '正常',
    'LATE': '迟到',
    'EARLY': '早退',
    'ABSENT': '缺勤'
  }
  return map[status] || status
}

const getLeaveTypeText = (type: string) => {
  const map: Record<string, string> = {
    'annual': '年假',
    'sick': '病假',
    'personal': '事假',
    'marriage': '婚假',
    'maternity': '产假',
    'funeral': '丧假'
  }
  return map[type] || type
}

const getLeaveStatusTag = (status: string) => {
  const map: Record<string, string> = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
  }
  return (map[status] as any) || 'info'
}

const getLeaveStatusText = (status: string) => {
  const map: Record<string, string> = {
    'PENDING': '审批中',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const goToCheckin = () => {
  router.push('/checkin')
}

const goToLeave = () => {
  router.push('/leave')
}

const loadTodayRecord = async () => {
  if (!userStore.userInfo?.id) return
  try {
    const res = await attendanceApi.getTodayRecord(userStore.userInfo.id)
    todayRecord.value = res.data
  } catch (error) {
    console.error('加载今日考勤失败:', error)
  }
}

const loadStats = async () => {
  if (!userStore.userInfo?.id) return
  try {
    const res = await attendanceApi.getStats(userStore.userInfo.id)
    stats.value = res.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadRecentLeaves = async () => {
  if (!userStore.userInfo?.id) return
  try {
    const res = await leaveApi.getApplications(userStore.userInfo.id)
    recentLeaves.value = res.data.slice(0, 5)
  } catch (error) {
    console.error('加载请假记录失败:', error)
  }
}

onMounted(() => {
  loadTodayRecord()
  loadStats()
  loadRecentLeaves()
})
</script>

<style scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.welcome-card {
  background: linear-gradient(135deg, #409eff 0%, #36d399 100%);
  color: white;
  border: none;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-content h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.welcome-content p {
  margin: 0;
  opacity: 0.9;
}

.weather-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
}

.weather-info .el-icon {
  font-size: 32px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s;
}

.status-item:hover {
  background: #ecf5ff;
  transform: translateY(-2px);
}

.status-item.active {
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9eb 100%);
}

.status-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.status-icon.work {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: white;
}

.status-icon.off {
  background: linear-gradient(135deg, #409eff 0%, #79bbff 100%);
  color: white;
}

.status-icon.duration {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  color: white;
}

.status-info h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
  color: #303133;
}

.status-info .time {
  margin: 0 0 4px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.status-info .status {
  margin: 0;
  font-size: 12px;
}

.status-normal {
  color: #67c23a;
}

.status-late {
  color: #e6a23c;
}

.status-early {
  color: #409eff;
}

.status-absent {
  color: #f56c6c;
}

.status-waiting {
  color: #909399;
}

.stats-row {
  margin: 0;
}

.stat-card {
  border: none;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.stat-info .stat-label {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #909399;
}

.stat-info .stat-value {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
}

.chart-card,
.recent-card {
  height: 320px;
}

.chart-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 220px;
  color: #909399;
}

.chart-placeholder .el-icon {
  font-size: 64px;
  margin-bottom: 16px;
  color: #409eff;
}

.chart-placeholder p {
  margin: 4px 0;
}

.chart-tip {
  font-size: 12px;
  color: #c0c4cc;
}

.recent-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recent-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.recent-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: linear-gradient(135deg, #409eff 0%, #79bbff 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.recent-info {
  flex: 1;
  min-width: 0;
}

.recent-info .recent-type {
  margin: 0 0 2px 0;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.recent-info .recent-date {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 180px;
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
