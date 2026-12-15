// pages/index/friend/friend.js
const app = getApp()
import Notify from '@vant/weapp/notify/notify';
Page({
  behaviors: [require('../../../behaviors/media')],

	/**
	 * 页面的初始数据
	 */
	data: {
		all:[],
    mine:[],
    loadModel:true
	},

	/**
	 * 生命周期函数--监听页面加载
	 */
	onLoad(options) {

	},

	onShow() {
		this.getall()
	},
	gotoadd(){
		wx.navigateTo({
			url: '/pages/index/friend/add/add',
		})
	},
	getall(){
		app.request({
      url: app.globalData.apiUrl + '/friend/all' ,
      method: 'GET',
    }).then(res => {
      if (res.statusCode == 200) {
        this.setData({
          all:res.data.data,
          loadModel:false
        })
      } else {
				this.setData({
					loadModel: false
				})

        Notify('服务错误，稍后重试');
      }
		})
		var user=wx.getStorageSync('user')
		app.request({
      url: app.globalData.apiUrl + '/friend/'+user.id ,
      method: 'GET',
    }).then(res => {
      if (res.statusCode == 200) {
        this.setData({
          mine:res.data.data
        })
      } else {
        loadModel: false
        Notify('服务错误，稍后重试');
      }
    })
	},
	delete(e){
		var id=e.currentTarget.dataset.id
		app.request({
      url: app.globalData.apiUrl + '/friend/'+id ,
      method: 'DELETE',
    }).then(res => {
      if (res.statusCode == 200) {
				Notify({
          type: 'primary',
          message: '删除成功'
        })
        this.getall()
      } else {
        loadModel: false
        Notify('服务错误，稍后重试');
      }
    })
	},
	gotoUpdate(e){
		var question=JSON.stringify(e.currentTarget.dataset.question)
		wx.navigateTo({
			url: '/pages/index/friend/update/update?question='+question,
		})
	},
	gotoShow(e){
    console.log(e)
		wx.navigateTo({
			url: '/pages/show/show?id='+e.currentTarget.dataset.id,
		})
	}
})
