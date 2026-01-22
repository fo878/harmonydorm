/**
 * 认证工具函数
 */

import { useUserStore } from '@/stores/user'

/**
 * 检查是否已登录
 */
export function isLoggedIn(): boolean {
  const userStore = useUserStore()
  return userStore.isLoggedIn
}

/**
 * 获取用户信息
 */
export function getUserInfo() {
  const userStore = useUserStore()
  return userStore.userInfo
}

/**
 * 退出登录
 */
export function logout() {
  const userStore = useUserStore()
  userStore.logout()
}
