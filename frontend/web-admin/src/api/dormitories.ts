import request from '@/utils/request'
import type { Dormitory } from '@/types'

export const dormitoryApi = {
  // 获取所有宿舍
  getDormitories() {
    return request.get<Dormitory[]>('/dormitories')
  },

  // 获取宿舍详情
  getDormitory(dormId: number) {
    return request.get<Dormitory>(`/dormitories/${dormId}`)
  },

  // 根据宿舍号查询
  getDormitoryByNumber(dormNumber: string) {
    return request.get<Dormitory>(`/dormitories/number/${dormNumber}`)
  },

  // 获取宿舍统计
  getDormitoryStatistics(dormId: number) {
    return request.get(`/dormitories/${dormId}/statistics`)
  },

  // 创建宿舍
  createDormitory(data: Partial<Dormitory>) {
    return request.post<Dormitory>('/dormitories', data)
  },

  // 批量创建宿舍
  batchCreateDormitories(data: Partial<Dormitory>[]) {
    return request.post<Dormitory[]>('/dormitories/batch', data)
  },

  // 更新宿舍
  updateDormitory(dormId: number, data: Partial<Dormitory>) {
    return request.put<Dormitory>(`/dormitories/${dormId}`, data)
  },

  // 删除宿舍
  deleteDormitory(dormId: number) {
    return request.delete(`/dormitories/${dormId}`)
  }
}
