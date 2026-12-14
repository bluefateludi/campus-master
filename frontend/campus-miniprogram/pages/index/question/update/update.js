// pages/life/add/add.js
const app = getApp()
import Notify from '@vant/weapp/notify/notify';
Page({

	/**
	 * 页面的初始数据
	 */
	data: {
		id:'',
    message: '',
    name:'',
	},

	/**
	 * 生命周期函数--监听页面加载
	 */
	onLoad(options) {
		console.log(options.question)
		var question=JSON.parse(options.question)
		this.setData({
			id:question.id,
			title:question.title,
			body:question.body
		})
	},
	/**
	 * 生命周期函数--监听页面显示
	 */
	onShow() {

	},
	submit() {
		var question = JSON.stringify({
			id:this.data.id,
      title: this.data.title,
      body:this.data.body,
		})
		app.request({
			url: app.globalData.apiUrl + '/question/'+question,
			method: 'PUT',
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