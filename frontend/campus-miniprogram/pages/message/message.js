// pages/message/message.js
var websocket = require('../../utils/websocket')
const app = getApp()
import Notify from '@vant/weapp/notify/notify';
import pinyin from "wl-pinyin"
Page({
  behaviors: [require('../../behaviors/media'), require('../../behaviors/section')],
  data: {
    user: {}, messages: {}, unreadCount: 0, unreadTab: false, threadIds: [],
    indexList: [], friends: {}, online: [], friendsDTO: {}, loadModal: true
  },

  onShow() {
    this.getTabBar().init()
    return app.request({ url: app.globalData.apiUrl + '/follow/friends' }).then(res => {
      if (res.statusCode !== 200 || res.data.code !== 200 || !Array.isArray(res.data.data)) throw new Error()
      const user = wx.getStorageSync('user')
      const friends = {}
      const friendsDTO = {}
      res.data.data.forEach(friend => {
        if (!friend || friend.id == user.id) return
        const initial = (pinyin.getFirstLetter(friend.name || '') || '#')[0].toUpperCase()
        if (!friends[initial]) friends[initial] = []
        friends[initial].push(friend)
        friendsDTO[friend.id] = friend
      })
      this.setData({ user, friends, friendsDTO, indexList: Object.keys(friends).sort(), loadModal: false })
      websocket.ws_connect(data => this.receive(JSON.parse(data)), user.id)
    }).catch(() => {
      this.setData({ loadModal: false })
      Notify('好友列表加载失败，请重试')
    })
  },

  receive(event) {
    const type = Number(event.messageType)
    if (type === 3) {
      this.setData({ online: JSON.parse(event.message) || [] })
      return
    }
    if (type === 1 || type === 2) {
      const online = this.data.online.filter(id => id != event.fromId)
      if (type === 1) online.push(event.fromId)
      this.setData({ online })
      return
    }
    if (type !== 4 && type !== 5) return
    const incoming = type === 5 ? event.messages.map(raw => JSON.parse(raw)) : [event]
    const messages = { ...this.data.messages }
    incoming.forEach(message => {
      const id = message.fromId
      if (this.chat && this.chat.data.friend.id == id) {
        this.chat.appendMessage(message)
        return
      }
      const thread = messages[id] || []
      if (type === 5 && thread.some(m => m.time === message.time && m.message === message.message)) return
      messages[id] = thread.concat(message)
    })
    this.storeThreads(messages)
  },

  storeThreads(messages) {
    const lastTime = id => messages[id][messages[id].length - 1].time
    const threadIds = Object.keys(messages).sort((a, b) => lastTime(b) - lastTime(a))
    const unreadCount = threadIds.reduce((sum, id) => sum + messages[id].length, 0)
    this.setData({ messages, threadIds, unreadCount })
  },

  onClick(e) {
    this.setData({ unreadTab: e.currentTarget.dataset.tab === 'unread' })
  },

  gotoChat(e) {
    const { uid, id } = e.currentTarget.dataset
    const friend = id || { id: uid, name: '校园用户 ' + uid }
    wx.navigateTo({
      url: '/pages/message/chat/chat?id=' + encodeURIComponent(JSON.stringify(friend))
    })
  },

  openChat(chat) {
    this.chat = chat
    const id = chat.data.friend.id
    const messages = { ...this.data.messages }
    const unread = messages[id] || []
    delete messages[id]
    this.storeThreads(messages)
    return unread
  },

  gotoShow(e) {
    wx.navigateTo({ url: '/pages/show/show?id=' + e.currentTarget.dataset.id })
  }
})
