// pages/life/life.js
const app = getApp()
import Notify from '@vant/weapp/notify/notify';
Page({
  behaviors: [require('../../behaviors/posts'), require('../../behaviors/media'), require('../../behaviors/section')],

	/**
	 * 页面的初始数据
	 */
	data: {
		dynamics: [],
		mine: [],
		//分页查询变量初始值
		offset: 0,
		score: null,
		index: 0,
		modalName:'',
    temp:'',
    loadModal:true
	},

  selectFeed(e) {
    const index = Number(e.currentTarget.dataset.tab)
    if (index !== this.data.index) this.reload(index)
  },

  onShow() {
    this.getTabBar().init()
    this.reload(this.data.index)
    if (this.scrollToLatest) {
      this.scrollToLatest = false
      wx.pageScrollTo({ scrollTop: 0, duration: 0 })
    }
  },

  reload(index) {
    this.setData({ index, [index ? 'mine' : 'dynamics']: [], offset: 0, score: Number.MAX_SAFE_INTEGER })
    return this.loadPosts()
  },

  onReachBottom() {
    if (!this.data.loadModal && this.data.offset != null && this.data.score != null) {
      return this.loadPosts()
    }
  },

  loadPosts() {
    const { index, offset, score } = this.data
    const key = index ? 'mine' : 'dynamics'
    const request = {}
    this.activeRequest = request
    this.setData({ loadModal: true })
    return app.ensureSession().then(user => {
      const path = index ? user.id + '/' + offset + '/' + score + '/' + user.id : 'all/' + offset + '/' + score
      return app.request({ url: app.globalData.apiUrl + '/dynamic/' + path })
    }).then(res => {
      if (request !== this.activeRequest) return
      if (res.statusCode !== 200 || res.data.code !== 200 || !res.data.data) throw new Error()
      const page = res.data.data
      this.setData({
        [key]: this.data[key].concat(page.list || []),
        offset: page.offset == null ? null : page.offset,
        score: page.minTime == null ? null : page.minTime,
        loadModal: false
      })
    }).catch(() => {
      if (request !== this.activeRequest) return
      this.setData({ loadModal: false })
      Notify('动态加载失败，请稍后重试')
    })
  },

	//跳转到新增界面
	gotoadd() {
		wx.navigateTo({
			url: '/pages/life/add/add',
		})
	},
	//点赞
	giveALike(item) {
		var dynamic = item.currentTarget.dataset.item
		var index = item.currentTarget.dataset.index
		app.request({
			url: app.globalData.apiUrl + '/dynamic/dianzan/' + dynamic.id,
			method: 'POST',
		}).then(res => {
			if (res.statusCode == 200) {
				dynamic.liked = 1;
				dynamic.likes = dynamic.likes + 1;
				this.setData({
					['dynamics[' + index + ']']: dynamic
				})
			} else {
				Notify('服务错误，稍后重试');
			}
		})
	},
	//取消赞
	cancelLike(item) {
		var dynamic = item.currentTarget.dataset.item
		var index = item.currentTarget.dataset.index
		app.request({
			url: app.globalData.apiUrl + '/dynamic/cancel/' + dynamic.id,
			method: 'POST',
		}).then(res => {
			if (res.statusCode == 200) {
				dynamic.liked = 0;
				dynamic.likes = dynamic.likes - 1
				this.setData({
					['dynamics[' + index + ']']: dynamic
				})
			} else {
				Notify('服务错误，稍后重试');
			}
		})
	},
	//点赞（我的）
	giveALikeMine(item) {
		var dynamic = item.currentTarget.dataset.item
		var index = item.currentTarget.dataset.index
		app.request({
			url: app.globalData.apiUrl + '/dynamic/dianzan/' + dynamic.id,
			method: 'POST',
		}).then(res => {
			if (res.statusCode == 200) {
				dynamic.liked = 1;
				dynamic.likes = dynamic.likes + 1;
				this.setData({
					['mine[' + index + ']']: dynamic
				})
			} else {
				Notify('服务错误，稍后重试');
			}
		})
	},
	//取消赞(我的)
	cancelLikeMine(item) {
		var dynamic = item.currentTarget.dataset.item
		var index = item.currentTarget.dataset.index
		app.request({
			url: app.globalData.apiUrl + '/dynamic/cancel/' + dynamic.id,
			method: 'POST',
		}).then(res => {
			if (res.statusCode == 200) {
				dynamic.liked = 0;
				dynamic.likes = dynamic.likes - 1
				this.setData({
					['mine[' + index + ']']: dynamic
				})
			} else {
				Notify('服务错误，稍后重试');
			}
		})
	},
	getLikes(id) {
		app.request({
			url: app.globalData.apiUrl + '/dynamic/likes/' + id,
			method: 'GET',
		}).then(res => {
			if (res.statusCode == 200) {
				return res.data.data;
			} else {}
		})
	},
	updateDynamic(item) {
		//携带参数页面跳转
		var dynamic = JSON.stringify(item.currentTarget.dataset.item)
		wx.navigateTo({
			url: '/pages/life/update/update?dynamic=' + encodeURIComponent(dynamic),
		})
	},
	deleteDynamic() {
		//弹出模态框,携带删除文章的id,可以把这个id存入页面data中，点击模态框的确认键后直接从data取这个id去进行删除。
		app.request({
			url: app.globalData.apiUrl + '/dynamic/' + this.data.temp,
			method: 'DELETE',
		}).then(res => {
			if (res.statusCode == 200) {
				Notify('删除动态成功');
				this.onShow()
			} else {
				Notify('服务错误，稍后重试');
			}
		})
		this.hideModal()
	},
	showModal(e) {
    this.setData({
			modalName: e.currentTarget.dataset.target,
			temp:e.currentTarget.dataset.id
		})
		console.log(this.data.temp)
  },
  hideModal(e) {
    this.setData({
      modalName: null
    })
	},
	gotoCommit(item){
		var dynamic = JSON.stringify(item.currentTarget.dataset.item)
		wx.navigateTo({
			url: '/pages/life/comment/comment?dynamic='+encodeURIComponent(dynamic),
		})
	}
})
