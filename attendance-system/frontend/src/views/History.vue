<template>
  <div class="history-container">
    <el-page-header :content="pageTitle" />
    
    <!-- 筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <el-form :model="filterForm" inline>
        <el-form-item label="记录类型">
          <el-select v-model="filterForm.type" placeholder="全部类型" clearable style="width: 140px">
            <el-option label="打卡记录" value="checkin" />
            <el-option label="请假记录" value="leave" />
            <el-option label="异常记录" value="exception" />
          </el-select>
        </el-form-item>
        <el-form-item label="月份">
          <el-date-picker
            v-model="filterForm.month"
            type="month"
            placeholder="选择月份"
            style="width: 140px"
            value-format="YYYY-MM"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="正常" value="NORMAL" />
            <el-option label="迟到" value="LATE" />
            <el-option label="早退" value="EARLY" />
            <el-option label="缺勤" value="ABSENT" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 统计概览 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="4" v-for="(stat, index) in statsList" :key="index">
        <div class="stat-item" :style="{ background: stat.bgColor }">
          <div class="stat-icon" :style="{ color: stat.iconColor }">
            <el-icon><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-content">
            <p class="stat-value" :style="{ color: stat.textColor }">{{ stat.value }}</p>
            <p class="stat-label">{{ stat.label }}</p>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 记录列表 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <span>考勤记录列表</span>
        <el-button type="primary" size="small" style="float: right" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出报表
        </el-button>
      </template>
      
      <el-table
        :data="tableData"
        v-loading="tableLoading"
        style="width: 100%"
        stripe
        border
      >
        <el-table-column prop="date" label="日期" width="120" align="center" />
        <el-table-column prop="weekday" label="星期" width="80" align="center" />
        <el-table-column label="上班打卡" align="center">
          <template #default="scope">
            <div class="checkin-info">
              <span class="time">{{ scope.row.checkinTime || '--:--' }}</span>
              <el-tag :type="getStatusTag(scope.row.checkinStatus)" size="small">
                {{ getStatusText(scope.row.checkinStatus) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="下班打卡" align="center">
          <template #default="scope">
            <div class="checkin-info">
              <span class="time">{{ scope.row.checkoutTime || '--:--' }}</span>
              <el-tag :type="getStatusTag(scope.row.checkoutStatus)" size="small">
                {{ getStatusText(scope.row.checkoutStatus) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="workDuration" label="工作时长" width="120" align="center">
          <template #default="scope">
            <span v-if="scope.row.workDuration">
              {{ (scope.row.workDuration / 60).toFixed(1) }}小时
            </span>
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column prop="checkinMethod" label="打卡方式" width="100" align="center">
          <template #default="scope">
            <span>{{ getMethodText(scope.row.checkinMethod) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="打卡地点" show-overflow-tooltip />
        <el-table-column label="操作" width="120" align="center">
          <template #default="scope">
            <el-button type="primary" size="small" link @click="handleView(scope.row)">
              详情
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              link 
              @click="handleException()"
              v-if="scope.row.checkinStatus === 'LATE' || scope.row.checkinStatus === 'EARLY' || scope.row.checkinStatus === 'ABSENT'"
            >
              申诉
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="考勤详情" width="600px" destroy-on-close>
      <div class="detail-content" v-if="currentRecord">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="日期" :span="2">
            {{ currentRecord.date }} {{ currentRecord.weekday }}
          </el-descriptions-item>
          <el-descriptions-item label="上班打卡时间">
            <span class="detail-time">{{ currentRecord.checkinTime || '--:--' }}</span>
            <el-tag :type="getStatusTag(currentRecord.checkinStatus)" size="small" style="margin-left: 8px">
              {{ getStatusText(currentRecord.checkinStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="下班打卡时间">
            <span class="detail-time">{{ currentRecord.checkoutTime || '--:--' }}</span>
            <el-tag :type="getStatusTag(currentRecord.checkoutStatus)" size="small" style="margin-left: 8px">
              {{ getStatusText(currentRecord.checkoutStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="工作时长">
            {{ currentRecord.workDuration ? (currentRecord.workDuration / 60).toFixed(1) + '小时' : '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="打卡方式">
            {{ getMethodText(currentRecord.checkinMethod) }}
          </el-descriptions-item>
          <el-descriptions-item label="打卡地点" :span="2">
            {{ currentRecord.location || '未记录' }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ currentRecord.remark || '无' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { attendanceApi } from '../api'
import { ElMessage } from 'element-plus'
import type { AttendanceRecord, AttendanceStats } from '../types'

const pageTitle = '历史记录'
const router = useRouter()
const userStore = useUserStore()

const tableLoading = ref(false)
const detailDialogVisible = ref(false)
const currentRecord = ref<any | null>(null)

const filterForm = ref({
  type: '',
  month: '',
  status: ''
})

const pagination = ref({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

const stats = ref<AttendanceStats>({
  normalDays: 0,
  lateDays: 0,
  earlyDays: 0,
  leaveDays: 0,
  absentDays: 0,
  workHours: 0
})

const tableData = ref<any[]>([])

const statsList = computed(() => [
  { label: '正常出勤', value: `${stats.value.normalDays}天`, icon: 'SuccessFilled', bgColor: 'linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%)', iconColor: '#67c23a', textColor: '#67c23a' },
  { label: '迟到次数', value: `${stats.value.lateDays}次`, icon: 'WarningFilled', bgColor: 'linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%)', iconColor: '#e6a23c', textColor: '#e6a23c' },
  { label: '早退次数', value: `${stats.value.earlyDays}次`, icon: 'InfoFilled', bgColor: 'linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%)', iconColor: '#409eff', textColor: '#409eff' },
  { label: '请假天数', value: `${stats.value.leaveDays}天`, icon: 'Document', bgColor: 'linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%)', iconColor: '#f56c6c', textColor: '#f56c6c' },
  { label: '旷工天数', value: `${stats.value.absentDays}天`, icon: 'Close', bgColor: 'linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%)', iconColor: '#f56c6c', textColor: '#f56c6c' }
])

const getStatusTag = (status?: string) => {
  if (!status) return 'info'
  const map: Record<string, string> = {
    'NORMAL': 'success',
    'LATE': 'warning',
    'EARLY': 'warning',
    'ABSENT': 'danger'
  }
  return (map[status] as any) || 'info'
}

const getStatusText = (status?: string) => {
  if (!status) return '未打卡'
  const map: Record<string, string> = {
    'NORMAL': '正常',
    'LATE': '迟到',
    'EARLY': '早退',
    'ABSENT': '缺勤'
  }
  return map[status] || status
}

const getMethodText = (method?: string) => {
  if (!method) return '--'
  const map: Record<string, string> = {
    'face': '人脸识别',
    'fingerprint': '指纹识别',
    'qrcode': '二维码',
    'gps': 'GPS定位'
  }
  return map[method] || method
}

const handleSearch = () => {
  pagination.value.pageNum = 1
  loadData()
}

const handleReset = () => {
  filterForm.value = {
    type: '',
    month: '',
    status: ''
  }
  pagination.value.pageNum = 1
  loadData()
}

const handleSizeChange = (size: number) => {
  pagination.value.pageSize = size
  loadData()
}

const handleCurrentChange = (page: number) => {
  pagination.value.pageNum = page
  loadData()
}

const handleView = (row: AttendanceRecord) => {
  currentRecord.value = row
  detailDialogVisible.value = true
}

const handleException = () => {
  router.push('/exception')
}

const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

const loadData = async () => {
  if (!userStore.userInfo?.id) return
  tableLoading.value = true
  try {
    const res = await attendanceApi.getHistory(
      userStore.userInfo.id,
      filterForm.value.month,
      pagination.value.pageNum,
      pagination.value.pageSize
    )
    
    if (Array.isArray(res.data)) {
      tableData.value = res.data.map((item: any) => ({
        ...item,
        date: item.attendanceDate,
        weekday: getWeekday(item.attendanceDate)
      }))
      pagination.value.total = res.data.length
    } else {
      tableData.value = []
      pagination.value.total = 0
    }
  } catch (error) {
    console.error('加载历史记录失败:', error)
    tableData.value = generateMockData()
    pagination.value.total = tableData.value.length
  } finally {
    tableLoading.value = false
  }
}

const loadStats = async () => {
  if (!userStore.userInfo?.id) return
  try {
    const res = await attendanceApi.getStats(userStore.userInfo.id, filterForm.value.month)
    stats.value = res.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const getWeekday = (dateStr: string) => {
  if (!dateStr) return '--'
  const date = new Date(dateStr)
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekDays[date.getDay()]
}

const generateMockData = () => {
  const data = []
  const now = new Date()
  
  for (let i = 29; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    const dateStr = date.toISOString().split('T')[0]
    
    const isWeekend = date.getDay() === 0 || date.getDay() === 6
    const random = Math.random()
    
    if (isWeekend) continue
    
    data.push({
      id: i + 1,
      date: dateStr,
      weekday: getWeekday(dateStr),
      checkinTime: random > 0.1 ? `${Math.floor(8 + Math.random() * 1).toString().padStart(2, '0')}:${Math.floor(Math.random() * 60).toString().padStart(2, '0')}` : null,
      checkoutTime: random > 0.1 ? `${Math.floor(18 + Math.random() * 2).toString().padStart(2, '0')}:${Math.floor(Math.random() * 60).toString().padStart(2, '0')}` : null,
      checkinStatus: random > 0.9 ? 'LATE' : random > 0.05 ? 'NORMAL' : 'ABSENT',
      checkoutStatus: random > 0.9 ? 'EARLY' : random > 0.05 ? 'NORMAL' : 'ABSENT',
      workDuration: random > 0.1 ? Math.floor(480 + Math.random() * 120) : 0,
      checkinMethod: ['face', 'fingerprint', 'gps'][Math.floor(Math.random() * 3)],
      location: '北京市朝阳区科技园区A座',
      remark: ''
    })
  }
  
  return data
}

onMounted(() => {
  loadData()
  loadStats()
})
</script>

<style scoped>
.history-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-card :deep(.el-card__body) {
  padding-bottom: 0;
}

.stats-row {
  margin: 0;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-radius: 12px;
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-content .stat-value {
  margin: 0 0 4px 0;
  font-size: 28px;
  font-weight: 700;
}

.stat-content .stat-label {
  margin: 0;
  font-size: 14px;
  color: #606266;
}

.table-card :deep(.el-card__header) {
  overflow: hidden;
}

.checkin-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.checkin-info .time {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.detail-content {
  padding: 10px 0;
}

.detail-time {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>
