const app = getApp();

Page({
  data: {
    images: [],
    name: '',
    price: '',
    description: ''
  },

  chooseImage() {
    const maxCount = 9 - this.data.images.length;
    
    wx.chooseImage({
      count: maxCount,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePaths = res.tempFilePaths;
        
        // 上传图片
        wx.showLoading({
          title: '上传中...'
        });

        const uploadPromises = tempFilePaths.map((path) => {
          return new Promise((resolve, reject) => {
            wx.uploadFile({
              url: `${app.globalData.baseUrl}/api/file/upload`,
              filePath: path,
              name: 'file',
              header: {
                token: app.globalData.token
              },
              success: (uploadRes) => {
                const data = JSON.parse(uploadRes.data);
                if (data.code === 200) {
                  resolve(data.data.url);
                } else {
                  reject(data.message);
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
              images: [...this.data.images, ...urls]
            });
          })
          .catch((err) => {
            wx.hideLoading();
            wx.showToast({
              title: '上传失败',
              icon: 'none'
            });
          });
      }
    });
  },

  deleteImage(e) {
    const index = e.currentTarget.dataset.index;
    const images = this.data.images.filter((_, i) => i !== index);
    this.setData({ images });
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
    if (this.data.images.length === 0) {
      wx.showToast({
        title: '请至少上传一张图片',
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

    wx.request({
      url: `${app.globalData.baseUrl}/api/product/publish`,
      method: 'POST',
      header: {
        token: app.globalData.token
      },
      data: {
        name: this.data.name,
        price: parseFloat(this.data.price),
        description: this.data.description,
        images: this.data.images.join(',')
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          wx.showToast({
            title: '发布成功',
            icon: 'success'
          });
          
          setTimeout(() => {
            wx.navigateBack();
          }, 1500);
        } else {
          wx.showToast({
            title: res.data.message || '发布失败',
            icon: 'none'
          });
        }
      }
    });
  }
});
