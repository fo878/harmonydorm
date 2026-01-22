// app.js
App({
  onLaunch() {
    // 检查登录状态
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')

    if (!token || !userInfo) {
      // 跳转到登录页（这里简化处理，实际应该跳转到 web 端登录）
      console.log('未登录，需要先登录')
    }

    // 获取系统信息
    wx.getSystemInfo({
      success: (res) => {
        this.globalData.systemInfo = res
      }
    })
  },

  globalData: {
    systemInfo: null,
    baseUrl: 'https://api.harmonydorm.com/api/v1'
  }
})
