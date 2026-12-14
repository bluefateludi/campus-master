// pages/index/announce/announce.js
const app = getApp()
import Notify from '@vant/weapp/notify/notify';
Page({

	/**
	 * 页面的初始数据
	 */
	data: {
    list:[],
    loadModel:true
	},

	/**
	 * 生命周期函数--监听页面加载
	 */
	onLoad(options) {

	},

	/**
	 * 生命周期函数--监听页面显示
	 */
	onShow() {
		this.getall()
	},
	getall(){
		app.request({
      url: app.globalData.apiUrl + '/announce/all' ,
      method: 'GET',
    }).then(res => {
      if (res.statusCode == 200) {
        this.setData({
          loadModel:false,
          list:res.data.data
        })
      } else {
        this.setData({
          loadModel: false
        })
        Notify('服务错误，稍后重试');
      }
		})
	}
})