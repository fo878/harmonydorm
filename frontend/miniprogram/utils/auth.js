// utils/auth.js - 认证工具
const app = getApp()

// 保存登录信息
function saveLoginInfo(token, userInfo) {
  wx.setStorageSync('token', token)
  wx.setStorageSync('userInfo', userInfo)
}

// 清除登录信息
function clearLoginInfo() {
  wx.removeStorageSync('token')
  wx.removeStorageSync('userInfo')
}

// 获取用户信息
function getUserInfo() {
  return wx.getStorageSync('userInfo')
}

// 获取 Token
function getToken() {
  return wx.getStorageSync('token')
}

// 检查是否登录
function isLoggedIn() {
  const token = wx.getStorageSync('token')
  const userInfo = wx.getStorageSync('userInfo')
  return !!(token && userInfo)
}

// 检查是否是管理员
function isAdmin() {
  const userInfo = getUserInfo()
  return userInfo && userInfo.role === 'ADMIN'
}

// 检查是否是班主任
function isTeacher() {
  const userInfo = getUserInfo()
  return userInfo && userInfo.role === 'TEACHER'
}

// 检查是否是学生
function isStudent() {
  const userInfo = getUserInfo()
  return userInfo && userInfo.role === 'STUDENT'
}

// 检查是否可以访问班级统计
function canAccessClassStats() {
  return isAdmin() || isTeacher()
}

module.exports = {
  saveLoginInfo,
  clearLoginInfo,
  getUserInfo,
  getToken,
  isLoggedIn,
  isAdmin,
  isTeacher,
  isStudent,
  canAccessClassStats
}
