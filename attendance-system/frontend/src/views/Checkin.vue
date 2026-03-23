<template>
  <div class="checkin-page">
    <div class="page-header">
      <h1 class="page-title">打卡签到</h1>
      <p class="page-subtitle">今天是 {{ todayDate }}</p>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8">
        <div class="status-card">
          <div class="status-icon work">
            <el-icon :size="32"><CircleCheck /></el-icon>
          </div>
          <div class="status-content">
            <h3>上班打卡</h3>
            <p class="time-text">{{ todayRecord?.checkinTime || '--:--' }}</p>
            <el-tag :type="checkinStatusType" size="small">
              {{ checkinStatusText }}
            </el-tag>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="status-card">
          <div class="status-icon off">
            <el-icon :size="32"><Timer /></el-icon>
          </div>
          <div class="status-content">
            <h3>下班打卡</h3>
            <p class="time-text">{{ todayRecord?.checkoutTime || '--:--' }}</p>
            <el-tag :type="checkoutStatusType" size="small">
              {{ checkoutStatusText }}
            </el-tag>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="status-card">
          <div class="status-icon current">
            <el-icon :size="32"><Clock /></el-icon>
          </div>
          <div class="status-content">
            <h3>当前时间</h3>
            <p class="time-text">{{ currentTime }}</p>
            <el-tag type="info" size="small">实时</el-tag>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <div class="card" style="margin-top: 20px;">
      <div class="card-header">
        <span class="card-title">打卡操作</span>
      </div>
      <div class="checkin-actions">
        <el-button
          type="primary"
          size="large"
          :disabled="hasCheckedIn"
          :loading="loading"
          @click="handleCheckin"
        >
          <el-icon><CircleCheck /></el-icon>
          上班打卡
        </el-button>
        <el-button
          type="success"
          size="large"
          :disabled="!hasCheckedIn"
          :loading="loading"
          @click="handleCheckout"
        >
          <el-icon><Timer /></el-icon>
          下班打卡
        </el-button>
      </div>
    </div>
    
    <div class="card" style="margin-top: 20px;">
      <div class="card-header">
        <span class="card-title">打卡方式</span>
      </div>
      <el-radio-group v-model="checkinMethod" class="method-group">
        <el-radio-button value="face">
          <el-icon><User /></el-icon>
          人脸识别
        </el-radio-button>
        <el-radio-button value="fingerprint">
          <el-icon><Fingerprint /></el-icon>
          指纹识别
        </el-radio-button>
        <el-radio-button value="qrcode">
          <el-icon><Grid /></el-icon>
          二维码
        </el-radio-button>
        <el-radio-button value="gps">
          <el-icon><Location /></el-icon>
          GPS定位
        </el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="card" style="margin-top: 20px;">
      <div class="card-header">
        <span class="card-title">位置信息</span>
      </div>
      <div class="location-info">
        <el-icon :size="24" class="location-icon"><Location /></el-icon>
        <div class="location-content">
          <p class="location-text">当前位置：{{ location }}</p>
          <p class="location-status" :class="{ valid: inRange }">
            {{ inRange ? '✓ 已在有效打卡范围内' : '✗ 不在打卡范围内' }}
          </p>
        </div>
      </div>
    </div>
    
    <el-dialog
      v-model="showSuccessDialog"
      title="打卡成功"
      width="400px"
      center
    >
      <div class="success-content">
        <el-icon :size="64" class="success-icon"><CircleCheckFilled /></el-icon>
        <p class="success-message">{{ successMessage }}</p>
        <p class="success-time">{{ successTime }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { useAttendanceStore } from '@/stores/attendance'

const attendanceStore = useAttendanceStore()

const checkinMethod = ref('face')
const loading = ref(false)
const showSuccessDialog = ref(false)
const successMessage = ref('')
const successTime = ref('')
const currentTime = ref(dayjs().format('HH:mm:ss'))
const location = ref('北京市朝阳区科技园区A座')
const inRange = ref(true)

let timer: number | null = null

const todayDate = computed(() => {
  return dayjs().format('YYYY年MM月DD日 dddd')
})

const todayRecord = computed(() => attendanceStore.todayRecord)

const hasCheckedIn = computed(() => !!todayRecord.value?.checkinTime)
const hasCheckedOut = computed(() => !!todayRecord.value?.checkoutTime)

const checkinStatusType = computed(() => {
  if (!hasCheckedIn.value) return 'info'
  return todayRecord.value?.checkinStatus === 'late' ? 'danger' : 'success'
})

const checkinStatusText = computed(() => {
  if (!hasCheckedIn.value) return '未打卡'
  return todayRecord.value?.checkinStatus === 'late' ? '迟到' : '已打卡'
})

const checkoutStatusType = computed(() => {
  if (!hasCheckedOut.value) return 'info'
  return todayRecord.value?.checkoutStatus === 'early' ? 'warning' : 'success'
})

const checkoutStatusText = computed(() => {
  if (!hasCheckedOut.value) return '未打卡'
  return todayRecord.value?.checkoutStatus === 'early' ? '早退' : '已打卡'
})

async function handleCheckin() {
  loading.value = true
  try {
    const result = await attendanceStore.checkin(
      checkinMethod.value,
      39.9042,
      116.4074,
      location.value
    )
    successMessage.value = result.message
    successTime.value = result.checkinTime
    showSuccessDialog.value = true
  } catch (error) {
    ElMessage.error('打卡失败，请重试')
  } finally {
    loading.value = false
  }
}

async function handleCheckout() {
  loading.value = true
  try {
    const result = await attendanceStore.checkout(
      checkinMethod.value,
      39.9042,
      116.4074,
      location.value
    )
    successMessage.value = result.message
    successTime.value = result.checkoutTime
    showSuccessDialog.value = true
  } catch (error) {
    ElMessage.error('打卡失败，请重试')
  } finally {
    loading.value = false
  }
}

function updateTime() {
  currentTime.value = dayjs().format('HH:mm:ss')
}

onMounted(async () => {
  await attendanceStore.loadTodayRecord()
  timer = window.setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped lang="scss">
.checkin-page {
  .status-card {
    background: white;
    border-radius: 12px;
    padding: 24px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    
    .status-icon {
      width: 64px;
      height: 64px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      
      &.work {
        background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
      }
      
      &.off {
        background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
      }
      
      &.current {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
    }
    
    .status-content {
      h3 {
        font-size: 14px;
        color: #718096;
        margin-bottom: 8px;
      }
      
      .time-text {
        font-size: 28px;
        font-weight: 700;
        color: #1a202c;
        margin-bottom: 8px;
      }
    }
  }
  
  .checkin-actions {
    display: flex;
    justify-content: center;
    gap: 20px;
    padding: 20px 0;
    
    .el-button {
      padding: 16px 40px;
      font-size: 16px;
    }
  }
  
  .method-group {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
    
    .el-radio-button {
      :deep(.el-radio-button__inner) {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 12px 20px;
      }
    }
  }
  
  .location-info {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: #f7fafc;
    border-radius: 8px;
    
    .location-icon {
      color: #667eea;
    }
    
    .location-content {
      .location-text {
        color: #4a5568;
        margin-bottom: 4px;
      }
      
      .location-status {
        font-size: 14px;
        font-weight: 500;
        
        &.valid {
          color: #38a169;
        }
        
        &:not(.valid) {
          color: #e53e3e;
        }
      }
    }
  }
  
  .success-content {
    text-align: center;
    padding: 20px;
    
    .success-icon {
      color: #67c23a;
      margin-bottom: 16px;
    }
    
    .success-message {
      font-size: 16px;
      color: #4a5568;
      margin-bottom: 8px;
    }
    
    .success-time {
      font-size: 32px;
      font-weight: 700;
      color: #667eea;
    }
  }
}
</style>
