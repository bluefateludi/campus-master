// pages/index/search/search.js
import Notify from '@vant/weapp/notify/notify';
Page({
  behaviors: [require('../../../behaviors/media')],

	/**
	 * 页面的初始数据
	 */
	data: {
    list: [],
	},

	/**
	 * 生命周期函数--监听页面加载
	 */
	onLoad(options) {
		var list = JSON.parse(options.data)
		this.setData({
      list: list
		})
		let that = this;
		for(var i=0;i<list.length;i++){
			WxParse.wxParse('parse'+i, 'html', list[i].summary, that, 5)
		}
	},

	/**
	 * 生命周期函数--监听页面初次渲染完成
	 */
	onReady() {

	},

	/**
	 * 生命周期函数--监听页面显示
	 */
	onShow() {

	},

	/**
	 * 生命周期函数--监听页面隐藏
	 */
	onHide() {

	},

	/**
	 * 生命周期函数--监听页面卸载
	 */
	onUnload() {

	},

	/**
	 * 页面相关事件处理函数--监听用户下拉动作
	 */
	onPullDownRefresh() {

	},

	/**
	 * 页面上拉触底事件的处理函数
	 */
	onReachBottom() {

	},

	/**
	 * 用户点击右上角分享
	 */
	onShareAppMessage() {

	},
	  //跳转到文章页面
		gotoPassage(e) {
			console.log(e.currentTarget.dataset.id)
			wx.navigateTo({
				url: '/pages/index/passage/passage?id=' + e.currentTarget.dataset.id,
			})
		}
})