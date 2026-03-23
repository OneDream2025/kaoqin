import request from '@/utils/request'
import type { ExceptionRecord, ExceptionRequest } from '@/types'

export const exceptionApi = {
  create(data: ExceptionRequest) {
    return request<ExceptionRecord>({
      url: '/exception',
      method: 'POST',
      data
    })
  },

  getList(employeeId: number) {
    return request<ExceptionRecord[]>({
      url: `/exception/list?employeeId=${employeeId}`,
      method: 'GET'
    })
  },

  cancel(id: number) {
    return request<void>({
      url: `/exception/${id}`,
      method: 'DELETE'
    })
  }
}
