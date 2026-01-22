/**
 * uni.request 网络请求封装
 */

import type { ApiResponse } from '@/types'

// 基础 URL 配置
const BASE_URL = (import.meta as any).env?.VITE_API_BASE_URL || 'https://api.harmonydorm.com/api/v1'

interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: Record<string, string>
  showLoading?: boolean
  loadingText?: string
}

class Request {
  /**
   * 通用请求方法
   */
  request<T = any>(options: RequestOptions): Promise<ApiResponse<T>> {
    const {
      url,
      method = 'GET',
      data,
      header = {},
      showLoading = false,
      loadingText = '加载中...'
    } = options

    return new Promise((resolve, reject) => {
      // 显示 loading
      if (showLoading) {
        uni.showLoading({
          title: loadingText,
          mask: true
        })
      }

      // 获取 token
      const token = uni.getStorageSync('token')

      // 发起请求
      uni.request({
        url: BASE_URL + url,
        method,
        data,
        header: {
          'Authorization': token ? `Bearer ${token}` : '',
          'Content-Type': 'application/json',
          ...header
        },
        success: (res: any) => {
          // 隐藏 loading
          if (showLoading) {
            uni.hideLoading()
          }

          if (res.statusCode === 200) {
            resolve(res.data as ApiResponse<T>)
          } else if (res.statusCode === 401) {
            // Token 过期处理
            this.handleUnauthorized()
            reject(res)
          } else {
            // 其他错误
            const message = res.data?.message || '请求失败'
            uni.showToast({
              title: message,
              icon: 'none',
              duration: 2000
            })
            reject(res)
          }
        },
        fail: (err) => {
          // 隐藏 loading
          if (showLoading) {
            uni.hideLoading()
          }

          // 网络错误
          uni.showToast({
            title: '网络错误，请检查网络连接',
            icon: 'none',
            duration: 2000
          })
          reject(err)
        }
      })
    })
  }

  /**
   * GET 请求
   */
  get<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<ApiResponse<T>> {
    return this.request<T>({
      url,
      method: 'GET',
      data,
      ...options
    })
  }

  /**
   * POST 请求
   */
  post<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<ApiResponse<T>> {
    return this.request<T>({
      url,
      method: 'POST',
      data,
      ...options
    })
  }

  /**
   * PUT 请求
   */
  put<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<ApiResponse<T>> {
    return this.request<T>({
      url,
      method: 'PUT',
      data,
      ...options
    })
  }

  /**
   * DELETE 请求
   */
  delete<T = any>(url: string, data?: any, options?: Partial<RequestOptions>): Promise<ApiResponse<T>> {
    return this.request<T>({
      url,
      method: 'DELETE',
      data,
      ...options
    })
  }

  /**
   * 处理未授权 (401)
   */
  private handleUnauthorized() {
    // 清除本地存储
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')

    // 显示提示
    uni.showToast({
      title: '登录已过期，请重新登录',
      icon: 'none',
      duration: 2000
    })

    // 跳转到登录页 (这里简化处理，实际应该跳转到 web 端登录)
    // TODO: 跳转到登录页面
  }
}

// 导出单例
export default new Request()
