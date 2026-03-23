import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Employee } from '@/types'
import { employeeApi } from '@/api/employee'
import { userApi } from '@/api/user'

export interface LoginUser {
  id: number
  username: string
  name: string
  role: string
  token: string
}

export const useUserStore = defineStore('user', () => {
  const user = ref<LoginUser | null>(null)
  const employee = ref<Employee | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))

  const isLoggedIn = computed(() => !!user.value)
  const userId = computed(() => user.value?.id || 0)
  const userName = computed(() => user.value?.name || '用户')
  const userRole = computed(() => user.value?.role || 'USER')
  const employeeId = computed(() => employee.value?.id || 1)
  const employeeName = computed(() => employee.value?.name || userName.value)
  const department = computed(() => employee.value?.department || '')

  async function login(username: string, password: string) {
    try {
      const res = await userApi.login({ username, password })
      if (res.code === 200) {
        user.value = {
          id: res.data.id || 0,
          username: res.data.username || username,
          name: res.data.realName || res.data.username || username,
          role: res.data.role || 'USER',
          token: res.data.token || ''
        }
        token.value = user.value.token
        localStorage.setItem('token', user.value.token)
        localStorage.setItem('userId', String(user.value.id))
        // 加载员工信息（默认加载ID为1的员工，实际系统中应该关联用户和员工）
        await loadEmployee()
        return true
      }
      return false
    } catch (error) {
      return false
    }
  }

  async function loadEmployee() {
    // 简化处理：加载默认员工，实际系统中用户应该关联员工
    const savedEmployeeId = localStorage.getItem('employeeId') || '1'
    try {
      const res = await employeeApi.getById(Number(savedEmployeeId))
      employee.value = res.data
    } catch (error) {
      console.error('加载员工信息失败')
    }
  }

  function logout() {
    user.value = null
    employee.value = null
    token.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('employeeId')
  }

  return {
    user,
    employee,
    token,
    isLoggedIn,
    userId,
    userName,
    userRole,
    employeeId,
    employeeName,
    department,
    login,
    loadEmployee,
    logout
  }
})
