<template>
  <div class="checkin-container">
    <el-page-header :content="pageTitle" />
    
    <!-- 打卡区域 -->
    <el-card class="checkin-card" shadow="never">
      <div class="checkin-content">
        <!-- 时间显示 -->
        <div class="time-display">
          <div class="current-time">{{ currentTime }}</div>
          <div class="current-date">{{ currentDate }}</div>
        </div>
        
        <!-- 打卡按钮 -->
        <div class="checkin-buttons">
          <div class="checkin-btn-wrapper">
            <el-button
              circle
              size="large"
              class="checkin-btn checkin"
              :class="{ checked: todayRecord?.checkinTime, disabled: !canCheckin }"
              :disabled="!canCheckin || !!todayRecord?.checkinTime"
              :loading="checkinLoading"
              @click="handleCheckin"
            >
              <el-icon v-if="!todayRecord?.checkinTime"><ArrowRightBold /></el-icon>
              <el-icon v-else><SuccessFilled /></el-icon>
            </el-button>
            <p class="btn-label">上班打卡</p>
            <p class="btn-time" v-if="todayRecord?.checkinTime">{{ todayRecord.checkinTime }}</p>
            <p class="btn-status" :class="getStatusClass(todayRecord?.checkinStatus)">
              {{ getStatusText(todayRecord?.checkinStatus) }}
            </p>
          </div>
          
          <div class="checkin-divider">
            <span>—</span>
          </div>
          
          <div class="checkin-btn-wrapper">
            <el-button
              circle
              size="large"
              class="checkin-btn checkout"
              :class="{ checked: todayRecord?.checkoutTime, disabled: !canCheckout }"
              :disabled="!canCheckout || !!todayRecord?.checkoutTime"
              :loading="checkoutLoading"
              @click="handleCheckout"
            >
              <el-icon v-if="!todayRecord?.checkoutTime"><ArrowLeftBold /></el-icon>
              <el-icon v-else><SuccessFilled /></el-icon>
            </el-button>
            <p class="btn-label">下班打卡</p>
            <p class="btn-time" v-if="todayRecord?.checkoutTime">{{ todayRecord.checkoutTime }}</p>
            <p class="btn-status" :class="getStatusClass(todayRecord?.checkoutStatus)">
              {{ getStatusText(todayRecord?.checkoutStatus) }}
            </p>
          </div>
        </div>
        
        <!-- 打卡方式选择 -->
        <div class="method-selector">
          <h4>选择打卡方式</h4>
          <el-radio-group v-model="selectedMethod" size="large">
            <el-radio-button value="face">
              <el-icon><User /></el-icon>
              <span>人脸识别</span>
            </el-radio-button>
            <el-radio-button value="fingerprint">
              <el-icon><Fingerprint /></el-icon>
              <span>指纹识别</span>
            </el-radio-button>
            <el-radio-button value="qrcode">
              <el-icon><QRCode /></el-icon>
              <span>二维码</span>
            </el-radio-button>
            <el-radio-button value="gps">
              <el-icon><Position /></el-icon>
              <span>GPS定位</span>
            </el-radio-button>
          </el-radio-group>
        </div>
        
        <!-- 位置信息 -->
        <div class="location-info" v-if="selectedMethod === 'gps'">
          <el-icon class="location-icon"><Location /></el-icon>
          <div class="location-content">
            <p class="location-text">当前位置：<span>{{ locationText }}</span></p>
            <p class="location-status" :class="locationValid ? 'valid' : 'invalid'">
              {{ locationValid ? '✓ 已在有效打卡范围内' : '✗ 不在有效打卡范围内' }}
            </p>
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- 今日工作时长 -->
    <el-card class="duration-card" shadow="never">
      <template #header>
        <span>今日工作时长统计</span>
      </template>
      <div class="duration-content">
        <div class="duration-item">
          <div class="duration-icon">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="duration-info">
            <p class="duration-label">工作时长</p>
            <p class="duration-value">{{ workDuration }}</p>
          </div>
        </div>
        <div class="duration-progress">
          <el-progress
            :percentage="durationPercentage"
            :color="progressColor"
            :stroke-width="12"
          />
          <p class="progress-tip">标准工作时长：8小时</p>
        </div>
      </div>
    </el-card>
    
    <!-- 打卡规则 -->
    <el-card class="rules-card" shadow="never">
      <template #header>
        <span>打卡规则说明</span>
      </template>
      <div class="rules-content">
        <ul class="rules-list">
          <li>
            <el-icon class="rule-icon valid"><SuccessFilled /></el-icon>
            <span>上班打卡时间：09:00 前，迟到将记录考勤异常</span>
          </li>
          <li>
            <el-icon class="rule-icon valid"><SuccessFilled /></el-icon>
            <span>下班打卡时间：18:00 后，早退将记录考勤异常</span>
          </li>
          <li>
            <el-icon class="rule-icon valid"><SuccessFilled /></el-icon>
            <span>GPS打卡需在公司500米范围内进行</span>
          </li>
          <li>
            <el-icon class="rule-icon valid"><SuccessFilled /></el-icon>
            <span>若忘记打卡，请于当日提交异常申诉</span>
          </li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '../stores/user'
import { attendanceApi } from '../api'
import { ElMessage } from 'element-plus'
import type { AttendanceRecord } from '../types'

const pageTitle = '打卡签到'
const userStore = useUserStore()

const currentTime = ref('00:00:00')
const currentDate = ref('')
const todayRecord = ref<AttendanceRecord | null>(null)
const selectedMethod = ref('face')
const locationText = ref('北京市朝阳区科技园区A座')
const locationValid = ref(true)
const checkinLoading = ref(false)
const checkoutLoading = ref(false)

let timer: ReturnType<typeof setInterval> | null = null

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour12: false })
  
  const weekDays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  currentDate.value = `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${weekDays[now.getDay()]}`
}

const canCheckin = computed(() => {
  const now = new Date()
  const hour = now.getHours()
  return hour >= 6 && hour < 12
})

const canCheckout = computed(() => {
  if (!todayRecord.value?.checkinTime) return false
  const now = new Date()
  const hour = now.getHours()
  return hour >= 12 && hour <= 24
})

const workDuration = computed(() => {
  if (!todayRecord.value?.checkinTime) return '--小时'
  
  if (todayRecord.value.workDuration) {
    const hours = (todayRecord.value.workDuration / 60).toFixed(1)
    return `${hours}小时`
  }
  
  if (!todayRecord.value.checkoutTime) return '工作中...'
  
  const checkin = todayRecord.value.checkinTime.split(':').map(Number)
  const checkout = todayRecord.value.checkoutTime.split(':').map(Number)
  const duration = (checkout[0] * 60 + checkout[1] - checkin[0] * 60 - checkin[1]) / 60
  return `${duration.toFixed(1)}小时`
})

const durationPercentage = computed(() => {
  if (!todayRecord.value?.checkinTime) return 0
  if (!todayRecord.value.workDuration) return 50
  
  const standardMinutes = 8 * 60
  const percentage = Math.min((todayRecord.value.workDuration / standardMinutes) * 100, 100)
  return Math.round(percentage)
})

const progressColor = computed(() => {
  if (durationPercentage.value >= 100) return '#67c23a'
  if (durationPercentage.value >= 80) return '#e6a23c'
  return '#f56c6c'
})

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

const getStatusText = (status?: string) => {
  if (!status) return '待打卡'
  const map: Record<string, string> = {
    'NORMAL': '正常',
    'LATE': '迟到',
    'EARLY': '早退',
    'ABSENT': '缺勤'
  }
  return map[status] || status
}

const handleCheckin = async () => {
  if (!userStore.userInfo?.id) {
    ElMessage.error('请先登录')
    return
  }
  
  checkinLoading.value = true
  try {
    const res = await attendanceApi.checkin({
      employeeId: userStore.userInfo.id,
      checkinMethod: selectedMethod.value,
      location: locationText.value
    })
    
    if (res.data.success) {
      ElMessage.success(`上班打卡成功！时间：${res.data.time}`)
      await loadTodayRecord()
    } else {
      ElMessage.error(res.data.message || '打卡失败')
    }
  } catch (error) {
    console.error('打卡失败:', error)
  } finally {
    checkinLoading.value = false
  }
}

const handleCheckout = async () => {
  if (!userStore.userInfo?.id) {
    ElMessage.error('请先登录')
    return
  }
  
  checkoutLoading.value = true
  try {
    const res = await attendanceApi.checkout({
      employeeId: userStore.userInfo.id,
      checkinMethod: selectedMethod.value,
      location: locationText.value
    })
    
    if (res.data.success) {
      ElMessage.success(`下班打卡成功！时间：${res.data.time}`)
      await loadTodayRecord()
    } else {
      ElMessage.error(res.data.message || '打卡失败')
    }
  } catch (error) {
    console.error('打卡失败:', error)
  } finally {
    checkoutLoading.value = false
  }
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

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  loadTodayRecord()
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.checkin-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.checkin-card {
  background: linear-gradient(135deg, #409eff 0%, #36d399 100%);
  color: white;
  border: none;
}

.checkin-content {
  text-align: center;
  padding: 20px 0;
}

.time-display {
  margin-bottom: 40px;
}

.current-time {
  font-size: 64px;
  font-weight: 700;
  font-family: 'Courier New', monospace;
  text-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.current-date {
  font-size: 18px;
  opacity: 0.9;
  margin-top: 8px;
}

.checkin-buttons {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 40px;
  margin-bottom: 40px;
}

.checkin-btn-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.checkin-btn {
  width: 120px;
  height: 120px;
  font-size: 48px;
  border: 4px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.checkin-btn.checkin {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.checkin-btn.checkout {
  background: linear-gradient(135deg, #409eff 0%, #79bbff 100%);
}

.checkin-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.2);
}

.checkin-btn.checked {
  background: rgba(255, 255, 255, 0.2);
  border-color: white;
}

.checkin-btn.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.checkin-btn :deep(.el-icon) {
  font-size: 48px;
}

.btn-label {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
}

.btn-time {
  font-size: 18px;
  font-weight: 700;
  margin: 0;
}

.btn-status {
  font-size: 12px;
  margin: 0;
  padding: 2px 8px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
}

.btn-status.status-normal {
  background: rgba(103, 194, 58, 0.3);
}

.btn-status.status-late {
  background: rgba(230, 162, 60, 0.3);
}

.btn-status.status-early {
  background: rgba(64, 158, 255, 0.3);
}

.checkin-divider {
  color: rgba(255, 255, 255, 0.5);
  font-size: 24px;
}

.method-selector {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.method-selector h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
}

.method-selector :deep(.el-radio-group) {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: center;
}

.method-selector :deep(.el-radio-button__inner) {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 12px 24px;
  border: none;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border-radius: 8px !important;
  transition: all 0.3s;
}

.method-selector :deep(.el-radio-button__inner:hover) {
  background: rgba(255, 255, 255, 0.3);
}

.method-selector :deep(.is-active .el-radio-button__inner) {
  background: white;
  color: #409eff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.method-selector :deep(.el-radio-button__inner .el-icon) {
  font-size: 24px;
}

.location-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
}

.location-icon {
  font-size: 32px;
}

.location-content {
  text-align: left;
}

.location-text {
  margin: 0 0 4px 0;
  font-size: 14px;
}

.location-status {
  margin: 0;
  font-size: 12px;
}

.location-status.valid {
  color: #c7e8c4;
}

.location-status.invalid {
  color: #fcd0d0;
}

.duration-content {
  display: flex;
  align-items: center;
  gap: 40px;
}

.duration-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.duration-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.duration-info .duration-label {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #909399;
}

.duration-info .duration-value {
  margin: 0;
  font-size: 32px;
  font-weight: 700;
  color: #303133;
}

.duration-progress {
  flex: 1;
}

.progress-tip {
  margin: 8px 0 0 0;
  font-size: 12px;
  color: #909399;
  text-align: center;
}

.rules-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.rules-list li {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.rule-icon {
  font-size: 18px;
  margin-top: 2px;
}

.rule-icon.valid {
  color: #67c23a;
}

.rule-icon.warning {
  color: #e6a23c;
}
</style>
