// app.js
const config = require('./utils/config')
var websocket = require('./utils/websocket')
App({
  onLaunch() {
    // 展示本地存储能力
    const logs = wx.getStorageSync('logs') || []
    logs.unshift(Date.now())
    wx.setStorageSync('logs', logs)
    // 启动时登录，并等到 token 和用户资料写入缓存
    this.ensureSession()
    //获取系统信息，配置导航栏高度，直接用<cu-custom bgColor="bg-gradual-blue">不会生效，要先把高度配置好
    wx.getSystemInfo({
      success: e => {
        this.globalData.StatusBar = e.statusBarHeight;
        let capsule = wx.getMenuButtonBoundingClientRect();
        if (capsule) {
          this.globalData.Custom = capsule;
          this.globalData.CustomBar = capsule.bottom + capsule.top - e.statusBarHeight;
        } else {
          this.globalData.CustomBar = e.statusBarHeight + 50;
        }
      }
    })
  },
  globalData: {
    userInfo: null,
    apiUrl: config.apiUrl,
    fileApi: config.fileApi,
    apiService: config.apiService
  },

  //封装wx.request
  //此函数实现的使用wx.request()发送请求
  after_request(params) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: params.url,
        method: params.method || 'GET',
        data: params.data || {},
        header: params.header,
        success(res) {
          resolve(res)
        },
        fail: function (e) {
          reject(e)
        }
      })
    })
  },

  // 首次登录和重新登录共用。接口返回 ApiResponse，token 在 data 字段。
  loginByCode() {
    const that = this
    return new Promise((resolve, reject) => {
      wx.login({
        timeout: 3000,
        success(loginRes) {
          if (!loginRes.code) {
            reject(loginRes)
            return
          }
          wx.request({
            url: that.globalData.apiUrl + '/authorization/getTokenByCode/' + loginRes.code,
            method: 'GET',
            success(res) {
              const token = res.data && res.data.data
              if (!token) {
                reject(res)
                return
              }
              wx.setStorageSync('token', token)
              resolve(token)
            },
            fail(e) {
              reject(e)
            }
          })
        },
        fail(e) {
          reject(e)
        }
      })
    })
  },

  fetchUser(token) {
    const that = this
    return new Promise((resolve, reject) => {
      wx.request({
        url: that.globalData.apiUrl + '/user/get',
        method: 'GET',
        header: {
          token: token
        },
        success(res) {
          const user = res.data && res.data.data
          if (res.statusCode === 401 || !user || user.id == null) {
            reject(res)
            return
          }
          wx.setStorageSync('user', user)
          that.globalData.userInfo = user
          resolve(user)
        },
        fail(e) {
          reject(e)
        }
      })
    })
  },

  // 清缓存后等待 token 和用户资料都就绪。进行中的登录会被后续调用复用。
  ensureSession() {
    if (this._session) {
      return this._session
    }
    const token = wx.getStorageSync('token')
    const user = wx.getStorageSync('user')
    let task
    if (token && user && user.id != null) {
      this.globalData.userInfo = user
      task = Promise.resolve(user)
    } else if (token) {
      task = this.fetchUser(token).catch(() => {
        wx.removeStorageSync('token')
        return this.loginByCode().then((newToken) => this.fetchUser(newToken))
      })
    } else {
      task = this.loginByCode().then((newToken) => this.fetchUser(newToken))
    }
    const that = this
    this._session = task.catch((err) => {
      that._session = null
      return Promise.reject(err)
    })
    return this._session
  },

  openid() {
    wx.showLoading({
      title: '正在获取合法请求',
    })
    wx.removeStorageSync('token')
    this._session = null
    return this.ensureSession().then((res) => {
      wx.hideLoading()
      return res
    }, (e) => {
      wx.hideLoading()
      return Promise.reject(e)
    })
  },

  attachToken(params) {
    if (!params.header) {
      params.header = {}
    }
    params.header.token = wx.getStorageSync('token')
  },

  // 发送前补上登录态。登录过期只重新登录并重试一次，避免循环登录。
  request(params, retried) {
    var that = this
    if (params.method) {
      params.method = params.method.toUpperCase()
    }
    const missing = !wx.getStorageSync('token')
    if (missing && !retried) {
      wx.showLoading({
        title: '正在获取合法请求',
      })
    }
    return that.ensureSession().then(() => {
      if (missing && !retried) {
        wx.hideLoading()
      }
      that.attachToken(params)
      return that.after_request(params).then((res) => {
        if (res.statusCode === 401 && !retried) {
          wx.removeStorageSync('token')
          that._session = null
          return that.request(params, true)
        }
        return res
      })
    }).catch((err) => {
      wx.hideLoading()
      return Promise.reject(err)
    })
  },
})
