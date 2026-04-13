const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    collections: []
  },

  onLoad() {
    this.loadCollections();
  },

  loadCollections() {
    wx.showLoading({
      title: '加载中...'
    });

    wx.request({
      url: `${app.globalData.baseUrl}/api/collection/my`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          this.setData({
            collections: res.data.data
          });
        }
      }
    });
  },

  goToDetail(e) {
    const productId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/product/detail?id=${productId}`
    });
  },

  cancelCollection(e) {
    const productId = e.currentTarget.dataset.id;
    
    wx.showModal({
      title: '提示',
      content: '确定要取消收藏吗？',
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: `${app.globalData.baseUrl}/api/collection/cancel`,
            method: 'POST',
            header: {
              token: app.globalData.token
            },
            data: {
              productId: productId
            },
            success: (result) => {
              if (result.data.code === 200) {
                wx.showToast({
                  title: '已取消',
                  icon: 'success'
                });
                this.loadCollections();
              }
            }
          });
        }
      }
    });
  }
});
