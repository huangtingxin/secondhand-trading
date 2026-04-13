const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    uploadUrls: [],  // 服务器返回的URLs
    localImages: [], // 本地预览图片
    name: '',
    price: '',
    description: ''
  },

  chooseImage() {
    const maxCount = 9 - this.data.localImages.length;
    
    wx.chooseImage({
      count: maxCount,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePaths = res.tempFilePaths;
        
        // 先显示本地预览
        this.setData({
          localImages: [...this.data.localImages, ...tempFilePaths]
        });
        
        // 上传图片到服务器
        this.uploadImages(tempFilePaths);
      }
    });
  },

  uploadImages(tempPaths) {
    wx.showLoading({ title: '上传中...' });

    const uploadPromises = tempPaths.map((path) => {
      return new Promise((resolve, reject) => {
        wx.uploadFile({
          url: `${app.globalData.baseUrl}/api/file/upload`,
          filePath: path,
          name: 'file',
          header: {
            token: app.globalData.token
          },
          success: (uploadRes) => {
            try {
              const data = JSON.parse(uploadRes.data);
              if (data.code === 200) {
                resolve(data.data.url);
              } else {
                reject(data.message || '上传失败');
              }
            } catch (e) {
              reject('解析响应失败');
            }
          },
          fail: reject
        });
      });
    });

    Promise.all(uploadPromises)
      .then((urls) => {
        wx.hideLoading();
        this.setData({
          uploadUrls: [...this.data.uploadUrls, ...urls]
        });
        console.log('上传成功，服务器返回的URLs:', urls);
      })
      .catch((err) => {
        wx.hideLoading();
        wx.showToast({
          title: '上传失败: ' + err,
          icon: 'none'
        });
      });
  },

  deleteImage(e) {
    const index = e.currentTarget.dataset.index;
    const localImages = this.data.localImages.filter((_, i) => i !== index);
    const uploadUrls = this.data.uploadUrls.filter((_, i) => i !== index);
    this.setData({ localImages, uploadUrls });
  },

  onNameInput(e) {
    this.setData({ name: e.detail.value });
  },

  onPriceInput(e) {
    this.setData({ price: e.detail.value });
  },

  onDescriptionInput(e) {
    this.setData({ description: e.detail.value });
  },

  submitProduct() {
    if (this.data.uploadUrls.length === 0) {
      wx.showToast({
        title: '请等待图片上传完成',
        icon: 'none'
      });
      return;
    }

    if (!this.data.name) {
      wx.showToast({
        title: '请输入商品名称',
        icon: 'none'
      });
      return;
    }

    if (!this.data.price) {
      wx.showToast({
        title: '请输入商品价格',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '发布中...'
    });

    // 提交时使用服务器返回的 URLs
    wx.request({
      url: `${app.globalData.baseUrl}/api/product/publish`,
      method: 'POST',
      header: {
        token: app.globalData.token,
        'Content-Type': 'application/json'
      },
      data: {
        name: this.data.name,
        price: parseFloat(this.data.price),
        description: this.data.description,
        images: this.data.uploadUrls.join(',')
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          wx.showToast({
            title: '发布成功',
            icon: 'success'
          });
          
          // 返回上一页（列表页会自动触发 onShow 刷新）
          setTimeout(() => {
            wx.navigateBack({
              success: () => {
                // 通知列表页刷新
                const pages = getCurrentPages();
                const listPage = pages[pages.length - 1];
                if (listPage && listPage.loadProducts) {
                  listPage.loadProducts();
                }
              }
            });
          }, 1500);
        } else {
          wx.showToast({
            title: res.data.message || '发布失败',
            icon: 'none'
          });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        });
      }
    });
  }
});
