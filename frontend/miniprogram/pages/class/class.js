// pages/class/class.js
const request = require('../../utils/request.js')
const auth = require('../../utils/auth.js')

Page({
  data: {
    classStats: {},
    ranking: [],
    sortBy: 'totalPoints',
    loading: false
  },

  onLoad() {
    // 检查权限
    if (!auth.canAccessClassStats()) {
      wx.showModal({
        title: '无权限访问',
        content: '仅班主任和管理员可查看班级统计',
        showCancel: false,
        success: () => {
          wx.navigateBack()
        }
      })
      return
    }

    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 切换排序方式
  changeSort(e) {
    const sort = e.currentTarget.dataset.sort
    this.setData({ sortBy: sort })
    this.loadRanking()
  },

  // 加载数据
  async loadData() {
    this.setData({ loading: true })

    try {
      await Promise.all([
        this.loadClassStats(),
        this.loadRanking()
      ])
    } catch (error) {
      console.error('加载数据失败:', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 加载班级统计
  loadClassStats() {
    return new Promise((resolve, reject) => {
      const userInfo = auth.getUserInfo()
      const class_ = encodeURIComponent(userInfo.class)
      
      request({
        url: '/statistics/class/' + class_,
        success: (res) => {
          this.setData({ classStats: res.data })
          resolve(res)
        },
        fail: reject
      })
    })
  },

  // 加载学生排名
  loadRanking() {
    return new Promise((resolve, reject) => {
      const userInfo = auth.getUserInfo()
      
      request({
        url: '/students',
        data: { 
          class: userInfo.class,
          page: 1,
          size: 100
        },
        success: (res) => {
          // 添加排名
          const students = res.data.records || []
          const sortedStudents = students
            .sort((a, b) => {
              const sortBy = this.data.sortBy
              const aVal = a[sortBy] || 0
              const bVal = b[sortBy] || 0
              return bVal - aVal
            })
            .map((item, index) => ({
              ...item,
              rank: index + 1
            }))

          this.setData({ ranking: sortedStudents })
          resolve(res)
        },
        fail: reject
      })
    })
  },

  // 查看学生详情（预留功能）
  viewStudentDetail(e) {
    const student = e.currentTarget.dataset.student
    console.log('查看学生详情:', student)
    // 可以跳转到学生详情页面
  }
})
