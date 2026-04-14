const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    sessionId: null,
    sellerId: null,
    productId: null,
    messages: [],
    inputValue: '',
    currentUserId: null,
    scrollToView: ''
  },

  onLoad(options) {
    this.setData({
      sessionId: options.sessionId,
      sellerId: options.sellerId,
      productId: options.productId,
      currentUserId: wx.getStorageSync('userId')
    });

    this.loadMessages();
    this.markAsRead();
  },

  loadMessages() {
    wx.request({
      url: `${app.globalData.baseUrl}/api/chat/messages?sessionId=${this.data.sessionId}&pageNum=1&pageSize=50`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        if (res.data.code === 200) {
          console.log('聊天消息数据:', res.data.data);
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
    wx.request({
      url: `${app.globalData.baseUrl}/api/chat/read`,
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

    const content = this.data.inputValue;
    this.setData({
      inputValue: ''
    });

    wx.request({
      url: `${app.globalData.baseUrl}/api/chat/send`,
      method: 'POST',
      header: {
        token: app.globalData.token
      },
      data: {
        sessionId: this.data.sessionId,
        receiverId: this.data.sellerId,
        messageType: 1,
        content: content
      },
      success: () => {
        this.loadMessages();
      }
    });
  },

  chooseImage() {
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
          url: `${app.globalData.baseUrl}/api/file/upload`,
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
                url: `${app.globalData.baseUrl}/api/chat/send`,
                method: 'POST',
                header: {
                  token: app.globalData.token
                },
                data: {
                  sessionId: this.data.sessionId,
                  receiverId: this.data.sellerId,
                  messageType: 2,
                  content: imageUrl
                },
                success: () => {
                  this.loadMessages();
                }
              });
            }
          }
        });
      }
    });
  },

  previewImage(e) {
    const url = e.currentTarget.dataset.url;
    wx.previewImage({
      urls: [url]
    });
  }
});
