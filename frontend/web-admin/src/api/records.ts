import request from '@/utils/request'
import type { PageParams, PageResponse, DeductionRecord } from '@/types'

export interface RecordQueryParams extends PageParams {
  studentId?: string
  date?: string
  startDate?: string
  endDate?: string
}

export const recordApi = {
  // 创建扣分记录
  createRecord(data: Partial<DeductionRecord>) {
    return request.post<DeductionRecord>('/records', data)
  },

  // 批量创建记录
  batchCreateRecords(data: Partial<DeductionRecord>[]) {
    return request.post<DeductionRecord[]>('/records/batch', data)
  },

  // 获取记录详情
  getRecord(recordId: number) {
    return request.get<DeductionRecord>(`/records/${recordId}`)
  },

  // 获取学生记录（分页）
  getStudentRecords(studentId: string, params: PageParams) {
    return request.get<PageResponse<DeductionRecord>>(`/records/student/${studentId}`, { params })
  },

  // 按日期查询
  getRecordsByDate(date: string) {
    return request.get<DeductionRecord[]>(`/records/date/${date}`)
  },

  // 按日期范围查询
  getRecordsByRange(startDate: string, endDate: string) {
    return request.get<DeductionRecord[]>('/records/range', {
      params: { startDate, endDate }
    })
  },

  // 获取今日统计
  getTodayStatistics() {
    return request.get('/records/today')
  },

  // 更新记录
  updateRecord(recordId: number, data: Partial<DeductionRecord>) {
    return request.put<DeductionRecord>(`/records/${recordId}`, data)
  },

  // 删除记录
  deleteRecord(recordId: number) {
    return request.delete(`/records/${recordId}`)
  }
}
