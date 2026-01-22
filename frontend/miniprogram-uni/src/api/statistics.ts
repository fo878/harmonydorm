/**
 * 统计相关 API
 */

import request from '@/utils/request'
import type {
  OverallStatisticsResponse,
  TodayStatisticsResponse,
  StudentStatisticsResponse,
  ClassStatisticsResponse,
  DormitoryStatisticsResponse,
  TrendDataResponse
} from '@/types'

export const statisticsApi = {
  /**
   * 获取总体统计
   */
  getOverall() {
    return request.get<OverallStatisticsResponse>('/statistics/overall')
  },

  /**
   * 获取今日统计
   */
  getToday() {
    return request.get<TodayStatisticsResponse>('/records/today')
  },

  /**
   * 获取学生统计
   */
  getStudent(studentId: string) {
    return request.get<StudentStatisticsResponse>(`/statistics/student/${studentId}`)
  },

  /**
   * 获取班级统计列表
   */
  getClassStatistics(orderBy: 'totalPoints' | 'avgPoints' = 'totalPoints') {
    return request.get<ClassStatisticsResponse[]>('/statistics/class', {
      data: { orderBy }
    })
  },

  /**
   * 获取指定班级统计
   */
  getClassStatisticsByClass(class_: string) {
    return request.get<ClassStatisticsResponse>(
      `/statistics/class/${encodeURIComponent(class_)}`
    )
  },

  /**
   * 获取宿舍统计列表
   */
  getDormitoryStatistics() {
    return request.get<DormitoryStatisticsResponse[]>('/statistics/dormitory')
  },

  /**
   * 获取指定宿舍统计
   */
  getDormitoryStatisticsById(dormId: number) {
    return request.get<DormitoryStatisticsResponse>(`/statistics/dormitory/${dormId}`)
  },

  /**
   * 获取趋势数据
   */
  getTrend(startDate: string, endDate: string) {
    return request.get<TrendDataResponse[]>('/statistics/trend', {
      data: { startDate, endDate }
    })
  }
}
