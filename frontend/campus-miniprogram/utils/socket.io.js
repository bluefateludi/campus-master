const config = require('./config.js')
const callback = () => {};

const initSocket = (option = {}) => {
  const websocket_url = option.websocket_url || config.websocketServer
  const websocket_token = option.websocket_token || wx.getStorageSync('token')
  const socketTask = wx.connectSocket({
    url: websocket_url,
    header: {
      token: websocket_token
    },
    success: function (res) {
      console.log(res);
    },
    fail: function (fail) {
      console.log(fail);
    }
  });
  // 发送token
  wx.onSocketOpen(function () {
    wx.sendSocketMessage({
      data: websocket_token,
    })
  })
  wx.onSocketError(function (res) {
    console.log('WebSocket连接打开失败，请检查！')
  })
  // 接收推送
  return socketTask;
}

function resiverMessage(context) {
  wx.onSocketMessage(function (data) {
    try {
      context.onMessage(JSON.parse(data.data)) //这里定义一个onMessage方法，用于每个页面的回调
    } catch (e) {
      console.log(e);
    }
  })
}
module.exports = {
  initSocket,
  resiverMessage
}