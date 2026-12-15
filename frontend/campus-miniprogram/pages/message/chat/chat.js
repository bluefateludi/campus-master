// pages/message/chat/chat.js
var websocket = require('../../../utils/websocket')
const app = getApp()
import Notify from '@vant/weapp/notify/notify';
Page({
  behaviors: [require('../../../behaviors/media')],
  data: {
    messages: [], user: {}, friend: {}, sendmessage: '', loading: false, retry: false
  },

  onLoad(options) {
    this.setData({
      friend: JSON.parse(decodeURIComponent(options.id)),
      user: wx.getStorageSync('user')
    })
    const pages = getCurrentPages()
    this.inbox = pages[pages.length - 2]
    this.setData({ messages: this.inbox.openChat(this) })
    this.url = app.globalData.apiUrl + '/message/' + this.data.user.id + '/' + this.data.friend.id
    return this.gethistory()
  },

  onUnload() {
    this.inbox.chat = null
    this.closed = true
    app.request({ url: this.url, method: 'DELETE' }).then(res => {
      if (res.statusCode !== 200 || res.data.code !== 200) throw new Error()
    }).catch(() => wx.showToast({ title: '已读状态同步失败', icon: 'none' }))
  },

  appendMessage(message) {
    this.setData({ messages: this.data.messages.concat(message) }, () => this.removeBottom())
  },

  send() {
    const message = this.data.sendmessage.trim()
    if (!message) return Notify('请先输入消息')
    if (this.sending) return
    this.sending = true
    websocket.sendMsg({ message, to: this.data.friend.id }, () => {
      this.sending = false
      if (this.data.sendmessage.trim() === message) this.setData({ sendmessage: '' })
      this.appendMessage({
        fromId: this.data.user.id, toId: this.data.friend.id, time: Date.now(), messageType: '4', message
      })
    }, () => {
      this.sending = false
      Notify('消息未发送，请返回消息页重连后重试')
    })
  },

  onClickLeft() {
    wx.navigateBack({ delta: 1 })
  },

  updateMessage(e) {
    this.setData({ sendmessage: e.detail.value })
  },

  removeBottom() {
    wx.createSelectorQuery().select('#chatBody').boundingClientRect(rect => {
      if (rect && !this.closed) wx.pageScrollTo({ scrollTop: rect.height, duration: 100 })
    }).exec()
  },

  gotoShow(e) {
    wx.navigateTo({ url: '/pages/show/show?id=' + e.currentTarget.dataset.id })
  },

  gethistory() {
    this.setData({ loading: true, retry: false })
    return app.request({ url: this.url }).then(res => {
      if (this.closed) return
      if (res.statusCode !== 200 || res.data.code !== 200 || !Array.isArray(res.data.data)) throw new Error()
      // 历史接口也包含未读消息，合并时保留请求期间收到的新消息。
      const history = res.data.data.map(raw => JSON.parse(raw))
      const key = m => JSON.stringify([String(m.fromId), m.time, m.message])
      const known = new Set(history.map(key))
      const messages = history.concat(this.data.messages.filter(m => !known.has(key(m))))
      messages.sort((a, b) => a.time - b.time)
      this.setData({ messages, loading: false }, () => this.removeBottom())
    }).catch(() => {
      if (!this.closed) this.setData({ loading: false, retry: true })
    })
  }
})
