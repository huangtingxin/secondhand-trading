const app = getApp();

Page({
  data: {
    sessions: [],
    currentUserId: null
  },

  onLoad() {
    this.setData({
      currentUserId: wx.getStorageSync('userId')
    });
    this.loadSessions();
  },

  onShow() {
    this.loadSessions();
  },

  loadSessions() {
    wx.request({
      url: `${app.globalData.baseUrl}/api/chat/sessions`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.setData({
            sessions: res.data.data
          });
        }
      }
    });
  },

  goToChat(e) {
    const session = e.currentTarget.dataset.session;
    wx.navigateTo({
      url: `/pages/chat/chat?sessionId=${session.id}&sellerId=${session.sellerId}&productId=${session.productId}`
    });
  }
});
