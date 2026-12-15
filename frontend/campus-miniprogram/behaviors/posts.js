module.exports = Behavior({
  methods: {
    openAuthor(e) {
      const id = e.currentTarget.dataset.id
      if (id && !(this.route === 'pages/show/show' && this.data.id == id)) {
        wx.navigateTo({ url: '/pages/show/show?id=' + id })
      }
    },
    previewPhotos(e) {
      const { pics, current } = e.currentTarget.dataset
      const base = this.data.fileApi + '/media/images/'
      wx.previewImage({ current: base + current, urls: pics.filter(Boolean).map(pic => base + pic) })
    },
    togglePostLike(e) {
      const { item, own } = e.currentTarget.dataset
      if (own) return item.liked ? this.cancelLikeMine(e) : this.giveALikeMine(e)
      return item.liked ? this.cancelLike(e) : this.giveALike(e)
    }
  }
})
