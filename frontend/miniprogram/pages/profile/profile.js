// pages/profile/profile.js
const request = require('../../utils/request.js')
const auth = require('../../utils/auth.js')
const format = require('../../utils/format.js')

Page({
  data: {
    isLoggedIn: false,
    userInfo: {},
    stats: {},
    allRecords: [],
    loading: false
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    // 页面显示时检查登录状态
    if (auth.isLoggedIn()) {
      this.checkLogin()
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
    this.setData({ isLoggedIn })

    if (isLoggedIn) {
      const userInfo = auth.getUserInfo()
      userInfo.roleName = format.formatRole(userInfo.role)
      this.setData({ userInfo })
      this.loadData()
    } else {
      wx.showModal({
        title: '提示',
        content: '您还未登录，请先登录',
        showCancel: false,
        success: () => {
          wx.navigateTo({
            url: '/pages/webview/webview?url=' + encodeURIComponent('https://harmonydorm.com/login')
          })
        }
      })
    }
  },

  // 加载数据
  async loadData() {
    if (!this.data.isLoggedIn) return

    this.setData({ loading: true })

    try {
      const userInfo = auth.getUserInfo()

      // 并行加载统计数据和所有记录
      const [statsRes, recordsRes] = await Promise.all([
        new Promise((resolve, reject) => {
          request({
            url: `/statistics/student/${userInfo.studentId}`,
            success: (res) => resolve(res),
            fail: reject
          })
        }),
        new Promise((resolve, reject) => {
          request({
            url: `/records/student/${userInfo.studentId}`,
            data: { page: 1, size: 100 },
            success: (res) => resolve(res),
            fail: reject
          })
        })
      ])

      this.setData({
        stats: statsRes.data || {},
        allRecords: recordsRes.data.records || []
      })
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

  // 退出登录
  handleLogout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          auth.clearLoginInfo()
          this.setData({
            isLoggedIn: false,
            userInfo: {},
            stats: {},
            allRecords: []
          })
          wx.showToast({
            title: '已退出登录',
            icon: 'success'
          })
        }
      }
    })
  }
})
