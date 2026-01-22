/**
 * 应用状态管理
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // ========== 状态 ==========
  const loading = ref(false)
  const baseUrl = ref('')

  // ========== 方法 ==========
  /**
   * 设置加载状态
   */
  function setLoading(value: boolean) {
    loading.value = value
  }

  /**
   * 设置 API 基础 URL
   */
  function setBaseUrl(url: string) {
    baseUrl.value = url
  }

  // ========== 返回 ==========
  return {
    // 状态
    loading,
    baseUrl,
    // 方法
    setLoading,
    setBaseUrl
  }
})
