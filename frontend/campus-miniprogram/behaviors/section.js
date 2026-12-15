// 对齐微信原生菜单，顶部栏不模拟系统状态栏。
module.exports = Behavior({
  lifetimes: {
    attached() {
      const { StatusBar, Custom } = getApp().globalData
      const uiStatus = StatusBar || wx.getSystemInfoSync().statusBarHeight || 20
      const capsule = Custom || wx.getMenuButtonBoundingClientRect()
      const uiNav = capsule && capsule.height && capsule.top >= uiStatus
        ? capsule.height + 2 * (capsule.top - uiStatus) : 44
      this.setData({ uiStatus, uiNav })
    }
  }
})
