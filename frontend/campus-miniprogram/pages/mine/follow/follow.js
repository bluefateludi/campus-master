// pages/mine/follow/follow.js
const app = getApp()
import Notify from '@vant/weapp/notify/notify';
Page({
  behaviors: [require('../../../behaviors/media')],

	/**
	 * 页面的初始数据
	 */
	data: {
    userList:[],
    loadModal:true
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
		app.request({
			url: app.globalData.apiUrl + "/follow/followers",
			method: 'GET',
		}).then(res => {
			if (res.statusCode == 200) {
				this.setData({
          userList:res.data.data,
          loadModal:false
				})
			} else {
        this.setData({
          loadModal:false
        })
				Notify('服务错误，稍后重试');
			}
		})
	},
	gotoShow(e){
    console.log(e)
		wx.navigateTo({
			url: '/pages/show/show?id='+e.currentTarget.dataset.id,
		})
	}
})