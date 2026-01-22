// 通用类型定义

// API 响应格式
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 分页参数
export interface PageParams {
  page: number
  size: number
}

// 分页响应
export interface PageResponse<T> {
  total: number
  records: T[]
}

// 用户角色
export enum UserRole {
  ADMIN = 'ADMIN',
  TEACHER = 'TEACHER',
  STUDENT = 'STUDENT'
}

// 用户信息
export interface UserInfo {
  studentId: string
  name: string
  role: UserRole
  class?: string
  dormId?: number
}

// 扣分类别
export enum DeductionCategory {
  HYGIENE = '内务卫生',
  DISCIPLINE = '纪律',
  SAFETY = '安全'
}

// 扣分规则
export interface DeductionRule {
  ruleId: number
  category: DeductionCategory
  itemName: string
  points: number
  description?: string
  isActive: boolean
}

// 宿舍
export interface Dormitory {
  dormId: number
  dormNumber: string
  floor: number
  capacity: number
  building?: string
}

// 学生
export interface Student {
  studentId: string
  name: string
  class: string
  dormId: number
  phone?: string
  role: UserRole
  dormitory?: Dormitory
}

// 扣分记录
export interface DeductionRecord {
  recordId: number
  studentId: string
  ruleId: number
  deductionDate: string
  points: number
  remarks?: string
  recorderId: string
  student?: Student
  rule?: DeductionRule
}

// 统计数据
export interface Statistics {
  totalCount: number
  totalPoints: number
  avgPoints: number
}
