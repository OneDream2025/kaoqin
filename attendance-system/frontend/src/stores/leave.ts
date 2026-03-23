import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { LeaveApplication, LeaveRequest, LeaveBalance } from '@/types'
import { leaveApi } from '@/api/leave'
import { useUserStore } from './user'

export const useLeaveStore = defineStore('leave', () => {
  const applications = ref<LeaveApplication[]>([])
  const balance = ref<LeaveBalance | null>(null)
  const loading = ref(false)

  async function loadApplications() {
    const userStore = useUserStore()
    try {
      const res = await leaveApi.getList(userStore.employeeId)
      applications.value = res.data
    } catch (error) {
      applications.value = []
    }
  }

  async function loadBalance() {
    const userStore = useUserStore()
    try {
      const res = await leaveApi.getBalance(userStore.employeeId)
      balance.value = res.data
    } catch (error) {
      balance.value = null
    }
  }

  async function apply(data: Omit<LeaveRequest, 'employeeId'>) {
    const userStore = useUserStore()
    loading.value = true
    try {
      const res = await leaveApi.apply({
        ...data,
        employeeId: userStore.employeeId
      })
      await loadApplications()
      await loadBalance()
      return res.data
    } finally {
      loading.value = false
    }
  }

  async function cancel(id: number) {
    const userStore = useUserStore()
    loading.value = true
    try {
      await leaveApi.cancel(id, userStore.employeeId)
      await loadApplications()
      await loadBalance()
    } finally {
      loading.value = false
    }
  }

  return {
    applications,
    balance,
    loading,
    loadApplications,
    loadBalance,
    apply,
    cancel
  }
})
