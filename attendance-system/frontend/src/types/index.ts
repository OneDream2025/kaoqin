export interface Result<T> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}

export interface Employee {
  id: number
  employeeNo: string
  name: string
  department: string
  position: string
  phone: string
  email: string
  status: string
  createTime: string
  updateTime: string
}

export interface AttendanceRecord {
  id: number
  employeeId: number
  attendanceDate: string
  checkinTime: string
  checkoutTime: string
  checkinMethod: string
  checkoutMethod: string
  checkinLocation: string
  checkoutLocation: string
  checkinStatus: string
  checkoutStatus: string
  workDuration: number
  remark: string
}

export interface CheckinRequest {
  employeeId: number
  method: string
  latitude?: number
  longitude?: number
  location?: string
  faceData?: string
  fingerprintData?: string
  qrcodeData?: string
}

export interface CheckinResponse {
  checkinTime: string
  checkoutTime: string
  isLate: boolean
  isEarly: boolean
  message: string
}

export interface AttendanceStats {
  normalDays: number
  lateDays: number
  earlyDays: number
  leaveDays: number
  absentDays: number
  totalDays: number
}

export interface LeaveApplication {
  id: number
  employeeId: number
  leaveType: string
  leaveTypeName: string
  startDate: string
  endDate: string
  days: number
  reason: string
  emergencyContact: string
  isEmergency: boolean
  status: string
  approverId: number
  approveTime: string
  approveRemark: string
  createTime: string
}

export interface LeaveRequest {
  employeeId: number
  leaveType: string
  startDate: string
  endDate: string
  reason: string
  emergencyContact?: string
  isEmergency?: boolean
}

export interface LeaveBalance {
  annualLeave: number
  annualUsed: number
  annualRemaining: number
  sickLeave: number
  sickUsed: number
  sickRemaining: number
  personalUsed: number
}

export interface ExceptionRecord {
  id: number
  employeeId: number
  attendanceId: number
  exceptionType: string
  exceptionDate: string
  reason: string
  status: string
  approverId: number
  approveTime: string
  approveRemark: string
  createTime: string
}

export interface ExceptionRequest {
  employeeId: number
  attendanceId?: number
  exceptionType: string
  exceptionDate: string
  reason?: string
}
