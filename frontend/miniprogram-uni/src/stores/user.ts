/**
 * 用户状态管理
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo } from '@/types'

export const useUserStore = defineStore('user', () => {
  // ========== 状态 ==========
  const token = ref<string>('')
  const userInfo = ref<UserInfo | null>(null)

  // ========== 计算属性 ==========
  const isLoggedIn = computed(() => !!token.value && !!userInfo.value)

  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

  const isTeacher = computed(() => userInfo.value?.role === 'TEACHER')

  const isStudent = computed(() => userInfo.value?.role === 'STUDENT')

  const canViewClassStats = computed(() => isAdmin.value || isTeacher.value)

  // ========== 方法 ==========
  /**
   * 设置 Token
   */
  function setToken(newToken: string) {
    token.value = newToken
    uni.setStorageSync('token', newToken)
  }

  /**
   * 设置用户信息
   */
  function setUserInfo(info: UserInfo) {
    userInfo.value = info
    uni.setStorageSync('userInfo', info)
  }

  /**
   * 退出登录
   */
  function logout() {
    token.value = ''
    userInfo.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
  }

  /**
   * 从本地存储加载
   */
  function loadFromStorage() {
    try {
      const savedToken = uni.getStorageSync('token')
      const savedUserInfo = uni.getStorageSync('userInfo')

      if (savedToken) {
        token.value = savedToken
      }

      if (savedUserInfo) {
        userInfo.value = savedUserInfo
      }
    } catch (error) {
      console.error('Failed to load from storage:', error)
    }
  }

  // ========== 返回 ==========
  return {
    // 状态
    token,
    userInfo,
    // 计算属性
    isLoggedIn,
    isAdmin,
    isTeacher,
    isStudent,
    canViewClassStats,
    // 方法
    setToken,
    setUserInfo,
    logout,
    loadFromStorage
  }
})
