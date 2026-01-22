// pages/statistics/statistics.js
const request = require('../../utils/request.js')
const auth = require('../../utils/auth.js')
const format = require('../../utils/format.js')

Page({
  data: {
    activeTab: 'all',
    statistics: {},
    categoryStats: [],
    canAccessClassStats: false
  },

  onLoad() {
    this.setData({
      canAccessClassStats: auth.canAccessClassStats()
    })
    this.loadStatistics()
  },

  onPullDownRefresh() {
    this.loadStatistics().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 切换时间范围
  changeTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
    this.loadStatistics()
  },

  // 加载统计数据
  async loadStatistics() {
    try {
      const userInfo = auth.getUserInfo()
      
      // 获取学生统计
      const stats = await new Promise((resolve, reject) => {
        request({
          url: `/statistics/student/${userInfo.studentId}`,
          success: (res) => resolve(res.data),
          fail: reject
        })
      })

      this.setData({ statistics: stats })

      // 计算分类统计
      this.calculateCategoryStats()
    } catch (error) {
      console.error('加载统计数据失败:', error)
    }
  },

  // 计算分类统计
  async calculateCategoryStats() {
    try {
      const userInfo = auth.getUserInfo()
      
      // 获取所有记录
      const records = await new Promise((resolve, reject) => {
        request({
          url: `/records/student/${userInfo.studentId}`,
          data: { page: 1, size: 1000 },
          success: (res) => resolve(res.data.records || []),
          fail: reject
        })
      })

      // 按分类统计
      const categoryMap = {}
      records.forEach(record => {
        const category = record.rule?.category || '内务卫生'
        if (!categoryMap[category]) {
          categoryMap[category] = { category, count: 0, points: 0 }
        }
        categoryMap[category].count += 1
        categoryMap[category].points += record.points
      })

      // 转换为数组并计算百分比
      const categoryStats = Object.values(categoryMap).map(item => ({
        ...item,
        color: format.getCategoryColor(item.category),
        percent: (item.count / records.length * 100).toFixed(1)
      }))

      this.setData({ categoryStats })
    } catch (error) {
      console.error('计算分类统计失败:', error)
    }
  },

  // 跳转到班级统计
  goToClassStats() {
    wx.navigateTo({
      url: '/pages/class/class'
    })
  }
})
