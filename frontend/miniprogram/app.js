// app.js
App({
  globalData: {
    userInfo: null,
    token: null,
    baseUrl: 'https://api.harmonydorm.com/api/v1' // 替换为实际API地址
  },

  onLaunch() {
    // 检查登录状态
    this.checkLoginStatus()
  },

  // 检查登录状态
  checkLoginStatus() {
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')

    if (token && userInfo) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
    }
  },

  // 请求封装
  request(options) {
    const { url, method = 'GET', data = {}, success, fail } = options

    wx.request({
      url: this.globalData.baseUrl + url,
      method,
      data,
      header: {
        'Authorization': `Bearer ${this.globalData.token}`,
        'Content-Type': 'application/json'
      },
      success: (res) => {
        if (res.statusCode === 200) {
          success && success(res.data)
        } else if (res.statusCode === 401) {
          // Token过期，重新登录
          this.handleTokenExpired()
        } else {
          wx.showToast({
            title: res.data.message || '请求失败',
            icon: 'none'
          })
          fail && fail(res.data)
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
        fail && fail(err)
      }
    })
  },

  // Token过期处理
  handleTokenExpired() {
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    this.globalData.token = null
    this.globalData.userInfo = null

    wx.showToast({
      title: '登录已过期，请重新登录',
      icon: 'none'
    })

    setTimeout(() => {
      wx.navigateTo({
        url: '/pages/login/login'
      })
    }, 1500)
  }
})
