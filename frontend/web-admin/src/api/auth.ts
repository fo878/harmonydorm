import request from '@/utils/request'
import type { LoginRequest, LoginResponse } from '@/types'

export const authApi = {
  login(data: LoginRequest) {
    return request.post<LoginResponse>('/auth/login', data)
  },

  logout() {
    return request.post('/auth/logout')
  }
}
