/**
 * 小程序只配置这一个网关基地址。
 * 开发者工具可以用 http://127.0.0.1:8000。
 * 真机调试必须改成手机能访问的电脑局域网地址，例如 http://192.168.1.10:8000。
 * 不能把 127.0.0.1 或 localhost 发给手机，手机访问不到电脑的回环地址。
 */
const gateway = 'http://127.0.0.1:8000'

function websocketBase(httpBase) {
  if (/^https:\/\//i.test(httpBase)) {
    return 'wss://' + httpBase.replace(/^https:\/\//i, '')
  }
  return 'ws://' + httpBase.replace(/^http:\/\//i, '')
}

module.exports = {
  gateway: gateway,
  apiUrl: gateway + '/portal',
  fileApi: gateway + '/file',
  apiService: gateway,
  websocketServer: websocketBase(gateway) + '/websocket/'
}
