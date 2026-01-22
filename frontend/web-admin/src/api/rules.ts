import request from '@/utils/request'
import type { DeductionRule, DeductionCategory } from '@/types'

export const ruleApi = {
  // 获取所有规则
  getRules() {
    return request.get<DeductionRule[]>('/rules')
  },

  // 获取启用的规则
  getActiveRules() {
    return request.get<DeductionRule[]>('/rules/active')
  },

  // 按类别获取规则
  getRulesByCategory(category: DeductionCategory) {
    return request.get<DeductionRule[]>('/rules', { params: { category } })
  },

  // 获取规则详情
  getRule(ruleId: number) {
    return request.get<DeductionRule>(`/rules/${ruleId}`)
  },

  // 创建规则
  createRule(data: Partial<DeductionRule>) {
    return request.post<DeductionRule>('/rules', data)
  },

  // 更新规则
  updateRule(ruleId: number, data: Partial<DeductionRule>) {
    return request.put<DeductionRule>(`/rules/${ruleId}`, data)
  },

  // 删除规则
  deleteRule(ruleId: number) {
    return request.delete(`/rules/${ruleId}`)
  },

  // 启用/禁用规则
  toggleRuleStatus(ruleId: number, isActive: boolean) {
    return request.patch(`/rules/${ruleId}/status`, { isActive })
  }
}
