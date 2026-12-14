// index.js
// 获取应用实例
import Notify from '@vant/weapp/notify/notify';
const app = getApp()
Page({
  behaviors: [require('../../behaviors/media')],
  data: {
    //搜索内容
    value: '',
    //轮播图
    fileApi: '',
    swiperList: [{
      id: 0,
      type: 'image',
      url: '/images/hero.png'
    }, {
      id: 1,
      type: 'image',
      url: '/images/hero-2.png'
    }, {
      id: 2,
      type: 'image',
      url: '/images/hero-3.png'
    }],
    list: [{
      text: "校园资讯",
      url: "/images/svc-news.png",
      id: 0
    },
    {
      text: "二手集市",
      url: "/images/svc-shop.png",
      id: 1
    },
    {
      text: "失物招领",
      url: "/images/svc-found.png",
      id: 2
    },
    {
      text: "校园互助",
      url: "/images/svc-help.png",
      id: 3
    },
    {
      text: "我的订单",
      url: "/images/svc-order.png",
      id: 4
    },
    {
      text: "交友广场",
      url: "/images/svc-friend.png",
      id: 5
    }, {
      text: "通知公告",
      url: "/images/svc-notice.png",
      id: 6
    },
    {
      text: "个人空间",
      url: "/images/svc-mine.png",
      id: 7
		}],
		//热点资讯
    hot:[],
    loadModal:true
  },
  
  onLoad() {
   
  },
  onShow() {
		this.setData({ fileApi: app.globalData.fileApi })
		this.getTabBar().init();
		this.getHots()
  },
  //跳转到资讯界面
  gotoSome(e) {
    console.log(e.currentTarget.dataset.id)
    let page=e.currentTarget.dataset.id
    if(page==0){
      //全部资讯
      wx.navigateTo({
        url: '/pages/index/all/all',
      })
    }else if(page==1){
			//跳蚤市场
			wx.navigateTo({
        url: '/pages/index/shop/shop',
      })
		}else if(page==2){
			//失物招领
			wx.navigateTo({
        url: '/pages/index/found/found',
      })
		}else if(page==4){
			//失物招领
			wx.navigateTo({
        url: '/pages/index/order/order',
      })
		}else if(page==3){
			//互助
			wx.navigateTo({
        url: '/pages/index/question/question',
      })
		}else if(page==5){
			wx.navigateTo({
				url: '/pages/index/friend/friend',
			})
		}else if(page==6){
			wx.navigateTo({
				url: '/pages/index/announce/announce',
			})
		}else if(page==7){
			var user=wx.getStorageSync('user')
			wx.navigateTo({
				url: '/pages/show/show?id='+user.id,
			})
		}
	},
	//获取热点文章
	getHots(){
		app.request({
      url: app.globalData.apiUrl + '/passage/hot' ,
      method: 'GET',
    }).then(res => {
      if (res.statusCode == 200) {
				this.setData({
          hot:res.data.data,
          loadModal:false
				})
      } else {
        this.setData({
          loadModal:false
        })
      }
    })
	},
	search(){
    this.setData({
      loadModal:true
    })
		app.request({
      url: app.globalData.apiService + '/search/get/' + this.data.value,
      method: 'GET',
    }).then(res => {
      if (res.statusCode == 200) {
				var getData=res.data.data
				wx.navigateTo({
					url: '/pages/index/search/search?data='+JSON.stringify(getData),
				})
				this.setData({
          value:'',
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
	onChange(e){
		this.setData({
			value:e.detail
		})
	},
	gotoPassage(e) {
		console.log(e.currentTarget.dataset.id)
		wx.navigateTo({
			url: '/pages/index/passage/passage?id=' + e.currentTarget.dataset.id,
		})
	}
})