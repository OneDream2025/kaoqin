import request from './request'
import type { ApiResponse, UserInfo, AttendanceRecord, AttendanceStats, LeaveApplication, LeaveBalance, ExceptionRecord, CheckinRequest, CheckinResponse } from '../types'

export const authApi = {
  login: (username: string, password: string): Promise<ApiResponse<{ token: string; user: UserInfo }>> => {
    return request.post('/auth/login', { username, password })
  },
  
  logout: (): Promise<ApiResponse<void>> => {
    return request.post('/auth/logout')
  },
  
  getUserInfo: (): Promise<ApiResponse<UserInfo>> => {
    return request.get('/auth/userinfo')
  }
}

export const attendanceApi = {
  checkin: (data: CheckinRequest): Promise<ApiResponse<CheckinResponse>> => {
    return request.post('/attendance/checkin', data)
  },
  
  checkout: (data: CheckinRequest): Promise<ApiResponse<CheckinResponse>> => {
    return request.post('/attendance/checkout', data)
  },
  
  getTodayRecord: (employeeId: number): Promise<ApiResponse<AttendanceRecord>> => {
    return request.get(`/attendance/today?employeeId=${employeeId}`)
  },
  
  getHistory: (employeeId: number, month?: string, pageNum?: number, pageSize?: number): Promise<ApiResponse<AttendanceRecord[]>> => {
    let url = `/attendance/history?employeeId=${employeeId}`
    if (month) url += `&month=${month}`
    if (pageNum) url += `&pageNum=${pageNum}`
    if (pageSize) url += `&pageSize=${pageSize}`
    return request.get(url)
  },
  
  getStats: (employeeId: number, month?: string): Promise<ApiResponse<AttendanceStats>> => {
    let url = `/attendance/stats?employeeId=${employeeId}`
    if (month) url += `&month=${month}`
    return request.get(url)
  },
  
  updateRecord: (id: number, data: Partial<AttendanceRecord>): Promise<ApiResponse<void>> => {
    return request.put(`/attendance/${id}`, data)
  },
  
  deleteRecord: (id: number): Promise<ApiResponse<void>> => {
    return request.delete(`/attendance/${id}`)
  }
}

export const leaveApi = {
  getBalance: (employeeId: number): Promise<ApiResponse<LeaveBalance>> => {
    return request.get(`/leave/balance?employeeId=${employeeId}`)
  },
  
  getApplications: (employeeId: number, status?: string): Promise<ApiResponse<LeaveApplication[]>> => {
    let url = `/leave/applications?employeeId=${employeeId}`
    if (status) url += `&status=${status}`
    return request.get(url)
  },
  
  submitApplication: (data: Omit<LeaveApplication, 'id' | 'status' | 'createTime'>): Promise<ApiResponse<void>> => {
    return request.post('/leave/apply', data)
  },
  
  cancelApplication: (id: number): Promise<ApiResponse<void>> => {
    return request.post(`/leave/cancel/${id}`)
  }
}

export const exceptionApi = {
  getRecords: (employeeId: number, status?: string): Promise<ApiResponse<ExceptionRecord[]>> => {
    let url = `/exception/records?employeeId=${employeeId}`
    if (status) url += `&status=${status}`
    return request.get(url)
  },
  
  submitException: (data: Omit<ExceptionRecord, 'id' | 'status' | 'createTime'>): Promise<ApiResponse<void>> => {
    return request.post('/exception/submit', data)
  }
}

export const employeeApi = {
  getList: (): Promise<ApiResponse<UserInfo[]>> => {
    return request.get('/employee/list')
  },
  
  updateProfile: (data: Partial<UserInfo>): Promise<ApiResponse<void>> => {
    return request.put('/employee/profile', data)
  },
  
  changePassword: (oldPassword: string, newPassword: string): Promise<ApiResponse<void>> => {
    return request.post('/employee/password', { oldPassword, newPassword })
  }
}
