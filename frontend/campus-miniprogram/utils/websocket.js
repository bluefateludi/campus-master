const config = require('./config.js')
let socket
let connected = false
let receiver

function ws_connect(onMessage, id) {
  receiver = onMessage
  if (socket) return
  const task = wx.connectSocket({
    url: config.websocketServer + id,
    header: { token: wx.getStorageSync('token') },
    complete() {}
  })
  socket = task
  task.onOpen(() => {
    if (socket === task) connected = true
  })
  function disconnect() {
    if (socket !== task) return
    connected = false
    socket = null
  }
  task.onClose(disconnect)
  task.onError(disconnect)
  task.onMessage(event => {
    if (socket === task) receiver(event.data)
  })
}

function sendMsg(message, success, fail) {
  if (!connected || !socket) return fail()
  socket.send({ data: JSON.stringify(message), success, fail })
}

module.exports = { ws_connect, sendMsg }
