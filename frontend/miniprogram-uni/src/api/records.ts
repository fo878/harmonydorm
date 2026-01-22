/**
 * 扣分记录相关 API
 */

import request from '@/utils/request'
import type { DeductionRecord, PageResponse } from '@/types'

export const recordsApi = {
  /**
   * 获取学生扣分记录
   */
  getStudentRecords(studentId: string, page: number = 1, size: number = 10) {
    return request.get<PageResponse<DeductionRecord>>(
      `/records/student/${studentId}`,
      { page, size }
    )
  },

  /**
   * 获取今日记录
   */
  getTodayRecords() {
    return request.get<DeductionRecord[]>('/records/today')
  },

  /**
   * 获取记录详情
   */
  getRecordDetail(recordId: number) {
    return request.get<DeductionRecord>(`/records/${recordId}`)
  }
}
