<template>
  <div class="history-page">
    <div class="page-header">
      <h1 class="page-title">历史记录</h1>
      <p class="page-subtitle">查看您的考勤和请假历史记录</p>
    </div>
    
    <div class="card filter-card">
      <el-form :inline="true">
        <el-form-item label="记录类型">
          <el-select v-model="filterType" style="width: 120px;">
            <el-option label="全部" value="all" />
            <el-option label="打卡记录" value="checkin" />
            <el-option label="请假记录" value="leave" />
          </el-select>
        </el-form-item>
        <el-form-item label="月份">
          <el-date-picker
            v-model="filterMonth"
            type="month"
            placeholder="选择月份"
            value-format="YYYY-MM"
            style="width: 150px;"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="4" v-for="stat in statsData" :key="stat.label">
        <div class="stat-item">
          <div class="stat-value" :class="stat.class">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </el-col>
    </el-row>
    
    <div class="card" style="margin-top: 20px;">
      <div class="card-header">
        <span class="card-title">{{ filterType === 'leave' ? '请假记录' : '打卡记录' }}</span>
      </div>
      <el-table :data="paginatedRecords" stripe v-loading="loading">
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'leave' ? 'primary' : 'success'" size="small">
              {{ row.type === 'leave' ? '请假' : '打卡' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="date" label="日期" width="150" />
        <el-table-column label="上班时间" width="120">
          <template #default="{ row }">
            {{ row.type === 'attendance' ? (row.checkinTime || '--:--') : '--:--' }}
          </template>
        </el-table-column>
        <el-table-column label="下班时间" width="120">
          <template #default="{ row }">
            {{ row.type === 'attendance' ? (row.checkoutTime || '--:--') : '--:--' }}
          </template>
        </el-table-column>
        <el-table-column label="详情">
          <template #default="{ row }">
            <span v-if="row.type === 'attendance'">
              {{ getMethodName(row.checkinMethod || '') }} - {{ row.checkinLocation || '--' }}
            </span>
            <span v-else>
              {{ getLeaveTypeName(row.leaveType || '') }} - {{ row.days }}天
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status || '')" size="small">
              {{ getStatusText(row.status || '') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时长" width="100">
          <template #default="{ row }">
            <span v-if="row.type === 'attendance'">
              {{ row.workDuration ? `${row.workDuration}小时` : '--' }}
            </span>
            <span v-else>
              {{ row.days ? `${row.days}天` : '--' }}
            </span>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import dayjs from 'dayjs'
import { useAttendanceStore } from '@/stores/attendance'
import { useLeaveStore } from '@/stores/leave'
import type { AttendanceRecord, LeaveApplication } from '@/types'

const attendanceStore = useAttendanceStore()
const leaveStore = useLeaveStore()

const filterType = ref('all')
const filterMonth = ref(dayjs().format('YYYY-MM'))
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)

const stats = computed(() => attendanceStore.stats)

const statsData = computed(() => [
  { label: '正常出勤', value: stats.value?.normalDays || 0, class: 'normal' },
  { label: '迟到', value: stats.value?.lateDays || 0, class: 'late' },
  { label: '早退', value: stats.value?.earlyDays || 0, class: 'early' },
  { label: '请假', value: stats.value?.leaveDays || 0, class: 'leave' },
  { label: '旷工', value: stats.value?.absentDays || 0, class: 'absent' },
  { label: '工作天数', value: stats.value?.totalDays || 0, class: 'total' }
])

interface UnifiedRecord {
  id: number
  type: 'attendance' | 'leave'
  date: string
  checkinTime?: string
  checkoutTime?: string
  checkinMethod?: string
  checkinLocation?: string
  checkinStatus?: string
  workDuration?: number
  leaveType?: string
  leaveTypeName?: string
  days?: number
  reason?: string
  status?: string
}

const allRecords = computed<UnifiedRecord[]>(() => {
  const attendanceRecords: UnifiedRecord[] = attendanceStore.historyRecords.map(r => ({
    id: r.id,
    type: 'attendance' as const,
    date: r.attendanceDate,
    checkinTime: r.checkinTime,
    checkoutTime: r.checkoutTime,
    checkinMethod: r.checkinMethod,
    checkinLocation: r.checkinLocation,
    checkinStatus: r.checkinStatus,
    workDuration: r.workDuration,
    status: r.checkinStatus
  }))
  
  const leaveRecords: UnifiedRecord[] = leaveStore.applications.map(r => ({
    id: r.id,
    type: 'leave' as const,
    date: r.startDate,
    leaveType: r.leaveType,
    leaveTypeName: r.leaveTypeName,
    days: r.days,
    reason: r.reason,
    status: r.status
  }))
  
  return [...attendanceRecords, ...leaveRecords].sort((a, b) => 
    dayjs(b.date).valueOf() - dayjs(a.date).valueOf()
  )
})

const filteredRecords = computed(() => {
  let records = allRecords.value
  if (filterType.value === 'checkin') {
    records = records.filter(r => r.type === 'attendance')
  } else if (filterType.value === 'leave') {
    records = records.filter(r => r.type === 'leave')
  }
  return records
})

const paginatedRecords = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredRecords.value.slice(start, end)
})

const total = computed(() => filteredRecords.value.length)

function getMethodName(method: string) {
  const map: Record<string, string> = {
    face: '人脸',
    fingerprint: '指纹',
    qrcode: '二维码',
    gps: 'GPS'
  }
  return map[method] || method || '--'
}

function getStatusType(status: string) {
  const map: Record<string, string> = {
    normal: 'success',
    late: 'danger',
    early: 'warning',
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    cancelled: 'info'
  }
  return map[status] || 'info'
}

function getStatusText(status: string) {
  const map: Record<string, string> = {
    normal: '正常',
    late: '迟到',
    early: '早退',
    pending: '待审批',
    approved: '已批准',
    rejected: '已拒绝',
    cancelled: '已取消'
  }
  return map[status] || '正常'
}

function getLeaveTypeName(type: string) {
  const map: Record<string, string> = {
    annual: '年假',
    sick: '病假',
    personal: '事假',
    marriage: '婚假',
    maternity: '产假',
    paternity: '陪产假'
  }
  return map[type] || type || '--'
}

async function handleSearch() {
  loading.value = true
  try {
    await Promise.all([
      attendanceStore.loadHistory(filterMonth.value),
      attendanceStore.loadStats(filterMonth.value),
      leaveStore.loadApplications()
    ])
  } finally {
    loading.value = false
  }
}

function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
}

function handlePageChange(val: number) {
  currentPage.value = val
}

onMounted(async () => {
  await handleSearch()
})
</script>

<style scoped lang="scss">
.history-page {
  .filter-card {
    padding: 16px 20px;
  }
  
  .stat-item {
    background: white;
    border-radius: 12px;
    padding: 20px;
    text-align: center;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    
    .stat-value {
      font-size: 28px;
      font-weight: 700;
      margin-bottom: 8px;
      
      &.normal { color: #38a169; }
      &.late { color: #ed8936; }
      &.early { color: #d69e2e; }
      &.leave { color: #667eea; }
      &.absent { color: #e53e3e; }
      &.total { color: #4a5568; }
    }
    
    .stat-label {
      font-size: 14px;
      color: #718096;
    }
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
