const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl || 'http://192.168.2.4:8081',
    sessionId: null,
    sellerId: null,
    productId: null,
    messages: [],
    inputValue: '',
    currentUserId: null,
    scrollToView: '',
    chatTitle: '聊天',
    isCustomerService: false,  // 是否是客服模式
    productInfo: null          // 客服模式下传递的商品信息
  },

  onLoad(options) {
    this.setData({
      currentUserId: wx.getStorageSync('userId')
    });

    // 客服模式（从商城详情页进入）
    if (options.type === 'customer') {
      this.setData({
        isCustomerService: true,
        productId: options.productId,
        chatTitle: '在线客服'
      });
      
      // 解析商品信息
      if (options.productInfo) {
        try {
          const productInfo = JSON.parse(decodeURIComponent(options.productInfo));
          this.setData({ productInfo });
        } catch (e) {
          console.error('解析商品信息失败', e);
        }
      }
      
      // 初始化客服会话
      this.initCustomerServiceSession();
    } else {
      // 普通商品咨询模式
      this.setData({
        sessionId: options.sessionId,
        sellerId: options.sellerId,
        productId: options.productId
      });
      this.loadMessages();
    }
    
    this.markAsRead();
  },

  // 初始化客服会话
  initCustomerServiceSession() {
    wx.request({
      url: `${this.data.baseUrl}/api/chat/customer/init`,
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        token: app.globalData.token
      },
      success: (res) => {
        if (res.data.code === 200) {
          const sessionData = res.data.data;
          this.setData({
            sessionId: sessionData.sessionId,
            sellerId: sessionData.serviceId  // 客服ID
          });
          this.loadMessages();
          
          // 如果有商品信息，发送商品卡片消息
          if (this.data.productInfo) {
            this.sendProductCard();
          }
        } else {
          wx.showToast({ title: res.data.message || '连接客服失败', icon: 'none' });
        }
      },
      fail: () => {
        wx.showToast({ title: '连接客服失败', icon: 'none' });
      }
    });
  },

  // 发送商品卡片（客服模式）
  sendProductCard() {
    const productInfo = this.data.productInfo;
    if (!productInfo) return;

    wx.request({
      url: `${this.data.baseUrl}/api/chat/send`,
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        token: app.globalData.token
      },
      data: {
        sessionId: this.data.sessionId,
        receiverId: this.data.sellerId,
        messageType: 3,  // 3=商品卡片
        content: JSON.stringify(productInfo)
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.loadMessages();
        }
      }
    });
  },

  loadMessages() {
    if (!this.data.sessionId) return;

    wx.request({
      url: `${this.data.baseUrl}/api/chat/messages?sessionId=${this.data.sessionId}&pageNum=1&pageSize=50`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.setData({
            messages: res.data.data
          });
          
          // 滚动到底部
          setTimeout(() => {
            const lastMsg = res.data.data[res.data.data.length - 1];
            if (lastMsg) {
              this.setData({
                scrollToView: `msg${lastMsg.id}`
              });
            }
          }, 300);
        }
      }
    });
  },

  markAsRead() {
    if (!this.data.sessionId) return;
    
    wx.request({
      url: `${this.data.baseUrl}/api/chat/read`,
      method: 'POST',
      header: {
        token: app.globalData.token
      },
      data: {
        sessionId: this.data.sessionId
      }
    });
  },

  onInput(e) {
    this.setData({
      inputValue: e.detail.value
    });
  },

  sendMessage() {
    if (!this.data.inputValue.trim()) {
      return;
    }
    if (!this.data.sessionId) {
      wx.showToast({ title: '请先连接客服', icon: 'none' });
      return;
    }

    const content = this.data.inputValue;
    this.setData({
      inputValue: ''
    });

    wx.request({
      url: `${this.data.baseUrl}/api/chat/send`,
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        token: app.globalData.token
      },
      data: {
        sessionId: this.data.sessionId,
        receiverId: this.data.sellerId,
        messageType: 1,
        content: content
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.loadMessages();
        } else {
          wx.showToast({ title: res.data.message || '发送失败', icon: 'none' });
        }
      },
      fail: () => {
        wx.showToast({ title: '发送失败', icon: 'none' });
      }
    });
  },

  chooseImage() {
    if (!this.data.sessionId) {
      wx.showToast({ title: '请先连接客服', icon: 'none' });
      return;
    }

    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePath = res.tempFilePaths[0];
        
        wx.showLoading({
          title: '上传中...'
        });

        wx.uploadFile({
          url: `${this.data.baseUrl}/api/file/upload`,
          filePath: tempFilePath,
          name: 'file',
          header: {
            token: app.globalData.token
          },
          success: (uploadRes) => {
            const data = JSON.parse(uploadRes.data);
            wx.hideLoading();
            
            if (data.code === 200) {
              const imageUrl = data.data.url;
              
              // 发送图片消息
              wx.request({
                url: `${this.data.baseUrl}/api/chat/send`,
                method: 'POST',
                header: {
                  'Content-Type': 'application/json',
                  token: app.globalData.token
                },
                data: {
                  sessionId: this.data.sessionId,
                  receiverId: this.data.sellerId,
                  messageType: 2,
                  content: imageUrl
                },
                success: (res) => {
                  if (res.data.code === 200) {
                    this.loadMessages();
                  } else {
                    wx.showToast({ title: '发送失败', icon: 'none' });
                  }
                }
              });
            } else {
              wx.showToast({ title: '上传失败', icon: 'none' });
            }
          },
          fail: () => {
            wx.hideLoading();
            wx.showToast({ title: '上传失败', icon: 'none' });
          }
        });
      }
    });
  },

  previewImage(e) {
    const url = e.currentTarget.dataset.url;
    // 处理图片URL
    let fullUrl = url;
    if (url && !url.startsWith('http')) {
      fullUrl = this.data.baseUrl + url;
    }
    wx.previewImage({
      urls: [fullUrl],
      current: fullUrl
    });
  },

  // 跳转到商品详情
  goToProduct(e) {
    const productId = e.currentTarget.dataset.id;
    if (productId) {
      wx.navigateTo({
        url: `/pages/mall/detail?id=${productId}`
      });
    }
  }
});
