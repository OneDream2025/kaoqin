import request from '@/utils/request'
import type { LeaveApplication, LeaveRequest, LeaveBalance } from '@/types'

export const leaveApi = {
  apply(data: LeaveRequest) {
    return request<LeaveApplication>({
      url: '/leave/apply',
      method: 'POST',
      data
    })
  },

  cancel(id: number, employeeId: number) {
    return request<void>({
      url: `/leave/cancel/${id}?employeeId=${employeeId}`,
      method: 'POST'
    })
  },

  getList(employeeId: number) {
    return request<LeaveApplication[]>({
      url: `/leave/list?employeeId=${employeeId}`,
      method: 'GET'
    })
  },

  getBalance(employeeId: number) {
    return request<LeaveBalance>({
      url: `/leave/balance?employeeId=${employeeId}`,
      method: 'GET'
    })
  }
}
