const app = getApp();

Page({
  data: {
    userInfo: null
  },

  onShow() {
    const userInfo = app.globalData.userInfo;
    if (userInfo) {
      this.setData({ userInfo });
    }
  },

  goToCollections() {
    if (!app.checkLogin()) return;
    
    wx.navigateTo({
      url: '/pages/user/collections'
    });
  },

  goToMyProducts() {
    if (!app.checkLogin()) return;
    
    wx.showLoading({
      title: '加载中...'
    });

    wx.request({
      url: `${app.globalData.baseUrl}/api/product/my`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          // 这里可以跳转到我的发布页面，暂时用弹窗展示
          if (res.data.data.length === 0) {
            wx.showToast({
              title: '暂无发布',
              icon: 'none'
            });
          } else {
            wx.showModal({
              title: '我的发布',
              content: `共发布了${res.data.data.length}个商品`,
              showCancel: false
            });
          }
        }
      }
    });
  },

  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.clearStorageSync();
          app.globalData.token = '';
          app.globalData.userInfo = null;
          
          wx.showToast({
            title: '已退出',
            icon: 'success'
          });

          setTimeout(() => {
            wx.reLaunch({
              url: '/pages/login/login'
            });
          }, 1500);
        }
      }
    });
  }
});
