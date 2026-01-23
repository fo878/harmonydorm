import request from '@/utils/request'
import type { PageParams, PageResponse, Student } from '@/types'

export interface StudentQueryParams extends PageParams {
  keyword?: string
  class?: string
  dormId?: number
  role?: string  // 角色筛选：STUDENT/TEACHER/ADMIN
}

export const studentApi = {
  // 获取学生列表（分页）
  getStudents(params: StudentQueryParams) {
    return request.get<PageResponse<Student>>('/students', { params })
  },

  // 获取学生详情
  getStudent(studentId: string) {
    return request.get<Student>(`/students/${studentId}`)
  },

  // 搜索学生
  searchStudents(keyword: string) {
    return request.get<Student[]>('/students/search', { params: { keyword } })
  },

  // 获取学生统计
  getStudentStatistics(studentId: string) {
    return request.get(`/students/${studentId}/statistics`)
  },

  // 创建学生
  createStudent(data: Partial<Student>) {
    return request.post<Student>('/students', data)
  },

  // 批量创建学生
  batchCreateStudents(data: Partial<Student>[]) {
    return request.post<Student[]>('/students/batch', data)
  },

  // 更新学生
  updateStudent(studentId: string, data: Partial<Student>) {
    return request.put<Student>(`/students/${studentId}`, data)
  },

  // 删除学生
  deleteStudent(studentId: string) {
    return request.delete(`/students/${studentId}`)
  },

  // 修改密码
  changePassword(studentId: string, oldPassword: string, newPassword: string) {
    return request.post(`/students/${studentId}/change-password`, {
      oldPassword,
      newPassword
    })
  },

  // 重置密码（管理员）
  resetPassword(studentId: string) {
    return request.post(`/students/${studentId}/reset-password`)
  },

  // 按班级查询
  getStudentsByClass(class_: string) {
    return request.get<Student[]>(`/students/by-class/${encodeURIComponent(class_)}`)
  },

  // 按宿舍查询
  getStudentsByDorm(dormId: number) {
    return request.get<Student[]>(`/students/by-dorm/${dormId}`)
  }
}
