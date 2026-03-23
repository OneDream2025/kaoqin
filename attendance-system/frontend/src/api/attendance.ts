import request from '@/utils/request'
import type {
  AttendanceRecord,
  AttendanceStats,
  CheckinRequest,
  CheckinResponse,
  PageResult
} from '@/types'

export const attendanceApi = {
  getTodayRecord(employeeId: number) {
    return request<AttendanceRecord>({
      url: `/attendance/today?employeeId=${employeeId}`,
      method: 'GET'
    })
  },

  checkin(data: CheckinRequest) {
    return request<CheckinResponse>({
      url: '/attendance/checkin',
      method: 'POST',
      data
    })
  },

  checkout(data: CheckinRequest) {
    return request<CheckinResponse>({
      url: '/attendance/checkout',
      method: 'POST',
      data
    })
  },

  getHistory(employeeId: number, month?: string) {
    const url = month
      ? `/attendance/history?employeeId=${employeeId}&month=${month}`
      : `/attendance/history?employeeId=${employeeId}`
    return request<PageResult<AttendanceRecord>>({
      url,
      method: 'GET'
    })
  },

  getStats(employeeId: number, month?: string) {
    const url = month
      ? `/attendance/stats?employeeId=${employeeId}&month=${month}`
      : `/attendance/stats?employeeId=${employeeId}`
    return request<AttendanceStats>({
      url,
      method: 'GET'
    })
  }
}
