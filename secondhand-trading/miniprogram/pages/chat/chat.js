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
          // 处理图片消息，确保URL完整
          const messages = (res.data.data || []).map(msg => {
            if (msg.messageType === 2 && msg.content && !msg.content.startsWith('http')) {
              msg.content = `${app.globalData.baseUrl}${msg.content}`;
            }
            return msg;
          });
          
          this.setData({
            messages: messages
          });
          
          // 滚动到底部
          setTimeout(() => {
            if (messages.length > 0) {
              this.setData({
                scrollToView: `msg${messages[messages.length - 1].id}`
              });
            }
          }, 100);
        }
      }
    });
  },

  markAsRead() {
    if (!this.data.sessionId) return;
    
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
        token: app.globalData.token,
        'Content-Type': 'application/json'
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
          wx.showToast({
            title: '发送失败',
            icon: 'none'
          });
          // 恢复输入内容
          this.setData({
            inputValue: content
          });
        }
      },
      fail: () => {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        });
        this.setData({
          inputValue: content
        });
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
            try {
              const data = JSON.parse(uploadRes.data);
              wx.hideLoading();
              
              if (data.code === 200) {
                const imageUrl = data.data.url;
                
                // 发送图片消息
                wx.request({
                  url: `${app.globalData.baseUrl}/api/chat/send`,
                  method: 'POST',
                  header: {
                    token: app.globalData.token,
                    'Content-Type': 'application/json'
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
                      wx.showToast({
                        title: '发送失败',
                        icon: 'none'
                      });
                    }
                  }
                });
              } else {
                wx.showToast({
                  title: data.message || '上传失败',
                  icon: 'none'
                });
              }
            } catch (e) {
              wx.hideLoading();
              wx.showToast({
                title: '上传失败',
                icon: 'none'
              });
            }
          },
          fail: () => {
            wx.hideLoading();
            wx.showToast({
              title: '上传失败',
              icon: 'none'
            });
          }
        });
      }
    });
  },

  previewImage(e) {
    const url = e.currentTarget.dataset.url;
    if (!url) {
      wx.showToast({
        title: '图片加载失败',
        icon: 'none'
      });
      return;
    }
    
    wx.previewImage({
      urls: [url],
      fail: () => {
        wx.showToast({
          title: '预览失败',
          icon: 'none'
        });
      }
    });
  },

  onImageError(e) {
    console.log('图片加载失败:', e);
  }
});
