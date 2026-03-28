import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { AttendanceRecord, AttendanceStats, CheckinResponse } from '@/types'
import { attendanceApi } from '@/api/attendance'
import { useUserStore } from './user'

export const useAttendanceStore = defineStore('attendance', () => {
  const todayRecord = ref<AttendanceRecord | null>(null)
  const historyRecords = ref<AttendanceRecord[]>([])
  const stats = ref<AttendanceStats | null>(null)
  const loading = ref(false)

  async function loadTodayRecord() {
    const userStore = useUserStore()
    try {
      const res = await attendanceApi.getTodayRecord(userStore.employeeId)
      todayRecord.value = res.data
    } catch (error) {
      todayRecord.value = null
    }
  }

  async function checkin(method: string, latitude?: number, longitude?: number, location?: string) {
    const userStore = useUserStore()
    loading.value = true
    try {
      const res = await attendanceApi.checkin({
        employeeId: userStore.employeeId,
        method,
        latitude,
        longitude,
        location
      })
      await loadTodayRecord()
      return res.data
    } finally {
      loading.value = false
    }
  }

  async function checkout(method: string, latitude?: number, longitude?: number, location?: string) {
    const userStore = useUserStore()
    loading.value = true
    try {
      const res = await attendanceApi.checkout({
        employeeId: userStore.employeeId,
        method,
        latitude,
        longitude,
        location
      })
      await loadTodayRecord()
      return res.data
    } finally {
      loading.value = false
    }
  }

  async function loadHistory(month?: string) {
    const userStore = useUserStore()
    try {
      const res = await attendanceApi.getHistory(userStore.employeeId, month)
      historyRecords.value = res.data?.list || []
    } catch (error) {
      historyRecords.value = []
    }
  }

  async function loadStats(month?: string) {
    const userStore = useUserStore()
    try {
      const res = await attendanceApi.getStats(userStore.employeeId, month)
      stats.value = res.data
    } catch (error) {
      stats.value = null
    }
  }

  return {
    todayRecord,
    historyRecords,
    stats,
    loading,
    loadTodayRecord,
    checkin,
    checkout,
    loadHistory,
    loadStats
  }
})
