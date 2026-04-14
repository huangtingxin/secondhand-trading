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
    
    wx.navigateTo({
      url: '/pages/user/my-products'
    });
  },

  goToMessages() {
    if (!app.checkLogin()) return;
    
    wx.navigateTo({
      url: '/pages/chat/sessions'
    });
  },

  goToOrders() {
    if (!app.checkLogin()) return;
    
    wx.navigateTo({
      url: '/pages/order/list'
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
