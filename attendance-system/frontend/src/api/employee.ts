import request from '@/utils/request'
import type { Employee } from '@/types'

export const employeeApi = {
  getById(id: number) {
    return request<Employee>({
      url: `/employee/${id}`,
      method: 'GET'
    })
  },

  getByEmployeeNo(employeeNo: string) {
    return request<Employee>({
      url: `/employee/no/${employeeNo}`,
      method: 'GET'
    })
  },

  getAll() {
    return request<Employee[]>({
      url: '/employee/list',
      method: 'GET'
    })
  }
}
