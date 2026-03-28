import request from '@/utils/request'

export interface User {
  id?: number
  username: string
  password?: string
  name: string
  role: string
  phone?: string
  email?: string
  status?: string
}

export interface LoginData {
  username: string
  password: string
}

export interface ChangePasswordData {
  oldPassword: string
  newPassword: string
}

export const userApi = {
  login(data: LoginData) {
    return request<any>({
      url: '/user/login',
      method: 'post',
      data
    })
  },

  getUserList() {
    return request<User[]>({
      url: '/user/list',
      method: 'get'
    })
  },

  getUserById(id: number) {
    return request<User>({
      url: `/user/${id}`,
      method: 'get'
    })
  },

  getUserByUsername(username: string) {
    return request<User>({
      url: `/user/username/${username}`,
      method: 'get'
    })
  },

  createUser(data: User) {
    return request<User>({
      url: '/user',
      method: 'post',
      data
    })
  },

  updateUser(data: User) {
    return request<User>({
      url: '/user',
      method: 'put',
      data
    })
  },

  deleteUser(id: number) {
    return request<void>({
      url: `/user/${id}`,
      method: 'delete'
    })
  },

  changePassword(id: number, data: ChangePasswordData) {
    return request<User>({
      url: `/user/${id}/change-password`,
      method: 'post',
      data
    })
  }
}
