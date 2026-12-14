// pages/life/add/add.js
const app = getApp()
import Notify from '@vant/weapp/notify/notify';
Page({

	/**
	 * 页面的初始数据
	 */
	data: {
    message: '',
    name:'',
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

	},
	submit() {
		var question = JSON.stringify({
      title: this.data.name,
      body:this.data.message,
		})
		app.request({
			url: app.globalData.apiUrl + '/question/'+question,
			method: 'POST',
		}).then(res => {
			if (res.statusCode == 200) {
				Notify({
          type: 'primary',
          message: '发布成功'
        })
				setTimeout(() => {
					// wx.navigateBack({
					// 	delta: 1,
					// 	success: function (e) {
					// 		var page = getCurrentPages().pop();
					// 		if (page == undefined || page == null) return;
					// 		page.onLoad();
					// 	}
					// })
					wx.navigateBack({
						delta: 1,
					}) //返回上一个页面更新数据
				}, 1000);
			} else {
				Notify('服务错误，稍后重试');
			}
		})
	}
})