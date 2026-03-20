export interface UserInfo {
  id: number
  username: string
  name: string
  department: string
  position: string
  avatar?: string
  email?: string
  phone?: string
}

export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export interface AttendanceRecord {
  id: number
  employeeId: number
  attendanceDate: string
  checkinTime?: string
  checkoutTime?: string
  checkinStatus: string
  checkoutStatus: string
  workDuration?: number
  checkinLocation?: string
  checkoutLocation?: string
  checkinMethod?: string
  checkoutMethod?: string
  remark?: string
}

export interface AttendanceStats {
  normalDays: number
  lateDays: number
  earlyDays: number
  leaveDays: number
  absentDays: number
  workHours: number
}

export interface LeaveApplication {
  id: number
  employeeId: number
  leaveType: string
  startDate: string
  endDate: string
  days: number
  reason: string
  status: string
  createTime: string
  emergencyContact?: string
  isEmergency: boolean
}

export interface LeaveBalance {
  annual: number
  sick: number
  personal: number
  marriage: number
  maternity: number
  funeral: number
}

export interface ExceptionRecord {
  id: number
  employeeId: number
  exceptionType: string
  exceptionDate: string
  description: string
  status: string
  createTime: string
  handleRemark?: string
  timeSlot?: string
}

export interface CheckinRequest {
  employeeId: number
  checkinMethod: string
  latitude?: number
  longitude?: number
  location?: string
}

export interface CheckinResponse {
  success: boolean
  message: string
  time: string
  status: string
}
