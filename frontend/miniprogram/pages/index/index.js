// pages/index/index.js
const request = require('../../utils/request.js')
const auth = require('../../utils/auth.js')
const format = require('../../utils/format.js')

Page({
  data: {
    userInfo: {},
    stats: {},
    recentRecords: [],
    loading: true
  },

  onLoad(options) {
    this.checkLogin()
    this.loadData()
  },

  onShow() {
    // 页面显示时刷新数据
    if (auth.isLoggedIn()) {
      this.loadData()
    }
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 检查登录状态
  checkLogin() {
    const isLoggedIn = auth.isLoggedIn()
    if (!isLoggedIn) {
      wx.showModal({
        title: '提示',
        content: '您还未登录，请先登录',
        showCancel: false,
        success: () => {
          // 跳转到 Web 登录页面
          wx.navigateTo({
            url: '/pages/webview/webview?url=' + encodeURIComponent('https://harmonydorm.com/login')
          })
        }
      })
      return
    }

    const userInfo = auth.getUserInfo()
    userInfo.roleName = format.formatRole(userInfo.role)
    this.setData({ userInfo })
  },

  // 加载数据
  async loadData() {
    this.setData({ loading: true })

    try {
      await Promise.all([
        this.loadStats(),
        this.loadRecentRecords()
      ])
    } catch (error) {
      console.error('加载数据失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  // 加载统计数据
  loadStats() {
    return new Promise((resolve, reject) => {
      const userInfo = auth.getUserInfo()
      
      request({
        url: `/statistics/student/${userInfo.studentId}`,
        success: (res) => {
          this.setData({ stats: res.data })
          resolve(res)
        },
        fail: reject
      })
    })
  },

  // 加载最近记录
  loadRecentRecords() {
    return new Promise((resolve, reject) => {
      const userInfo = auth.getUserInfo()
      
      request({
        url: `/records/student/${userInfo.studentId}`,
        data: { page: 1, size: 5 },
        success: (res) => {
          this.setData({ recentRecords: res.data.records || [] })
          resolve(res)
        },
        fail: reject
      })
    })
  },

  // 跳转到个人页面
  goToProfile() {
    wx.switchTab({
      url: '/pages/profile/profile'
    })
  }
})
