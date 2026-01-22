/**
 * 格式化工具函数
 */

import type { UserRole } from '@/types'

/**
 * 格式化用户角色
 */
export function formatRole(role: UserRole): string {
  const roleMap: Record<UserRole, string> = {
    ADMIN: '管理员',
    TEACHER: '班主任',
    STUDENT: '学生'
  }
  return roleMap[role] || '未知'
}

/**
 * 格式化日期 (YYYY-MM-DD)
 */
export function formatDate(date: string | Date): string {
  const d = typeof date === 'string' ? new Date(date) : date
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * 格式化日期时间 (YYYY-MM-DD HH:mm)
 */
export function formatDateTime(date: string | Date): string {
  const d = typeof date === 'string' ? new Date(date) : date
  const dateStr = formatDate(d)
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  return `${dateStr} ${hours}:${minutes}`
}

/**
 * 格式化相对时间 (如: "3天前")
 */
export function formatRelativeTime(date: string | Date): string {
  const d = typeof date === 'string' ? new Date(date) : date
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) {
    return '今天'
  } else if (days === 1) {
    return '昨天'
  } else if (days < 7) {
    return `${days}天前`
  } else if (days < 30) {
    const weeks = Math.floor(days / 7)
    return `${weeks}周前`
  } else if (days < 365) {
    const months = Math.floor(days / 30)
    return `${months}个月前`
  } else {
    const years = Math.floor(days / 365)
    return `${years}年前`
  }
}

/**
 * 格式化分数 (带正负号)
 */
export function formatPoints(points: number): string {
  if (points > 0) {
    return `+${points}`
  } else if (points < 0) {
    return `${points}`
  } else {
    return '0'
  }
}

/**
 * 获取扣分类别对应的颜色
 */
export function getCategoryColor(category: string): string {
  const colorMap: Record<string, string> = {
    '内务卫生': '#88C9A1',
    '纪律': '#FFB347',
    '安全': '#6BB6E6'
  }
  return colorMap[category] || '#88C9A1'
}

/**
 * 获取扣分类别对应的浅色背景
 */
export function getCategoryBgColor(category: string): string {
  const bgColorMap: Record<string, string> = {
    '内务卫生': '#E8F5E9',
    '纪律': '#FFF3E0',
    '安全': '#E3F2FD'
  }
  return bgColorMap[category] || '#E8F5E9'
}
