const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    productId: null,
    product: {},
    images: []
  },

  onLoad(options) {
    this.setData({
      productId: options.id
    });
    this.loadProductDetail();
  },

  loadProductDetail() {
    wx.showLoading({
      title: '加载中...'
    });

    wx.request({
      url: `${app.globalData.baseUrl}/api/product/detail/${this.data.productId}`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          const product = res.data.data;
          this.setData({
            product: product,
            images: product.images ? product.images.split(',') : []
          });
        }
      }
    });
  },

  chooseImage() {
    wx.chooseImage({
      count: 9 - this.data.images.length,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePaths = res.tempFilePaths;
        const images = [...this.data.images, ...tempFilePaths];
        this.setData({ images });
      }
    });
  },

  deleteImage(e) {
    const index = e.currentTarget.dataset.index;
    const images = this.data.images;
    images.splice(index, 1);
    this.setData({ images });
  },

  onSubmit(e) {
    const { name, description, price } = e.detail.value;

    if (!name) {
      wx.showToast({
        title: '请输入商品名称',
        icon: 'none'
      });
      return;
    }

    if (!price) {
      wx.showToast({
        title: '请输入商品价格',
        icon: 'none'
      });
      return;
    }

    if (this.data.images.length === 0) {
      wx.showToast({
        title: '请至少上传一张图片',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '上传中...'
    });

    // 分离已有图片（服务器路径）和新图片（本地临时路径）
    const existingImages = this.data.images.filter(img => img.startsWith('/uploads/') || img.startsWith('http'));
    const newImages = this.data.images.filter(img => !img.startsWith('/uploads/') && !img.startsWith('http'));

    // 如果有新图片需要上传
    if (newImages.length > 0) {
      const uploadPromises = newImages.map((imagePath) => {
        return new Promise((resolve, reject) => {
          wx.uploadFile({
            url: `${app.globalData.baseUrl}/api/file/upload`,
            filePath: imagePath,
            name: 'file',
            header: {
              token: app.globalData.token
            },
            success: (res) => {
              const data = JSON.parse(res.data);
              if (data.code === 200) {
                resolve(data.data.url);
              } else {
                reject(new Error(data.message));
              }
            },
            fail: reject
          });
        });
      });

      Promise.all(uploadPromises)
        .then((uploadedUrls) => {
          // 合并已有图片URL和新上传的图片URL
          const allImageUrls = [...existingImages, ...uploadedUrls];
          this.updateProduct(name, description, price, allImageUrls);
        })
        .catch((error) => {
          wx.hideLoading();
          console.error('图片上传失败:', error);
          wx.showToast({
            title: '图片上传失败',
            icon: 'none'
          });
        });
    } else {
      // 没有新图片，直接更新
      this.updateProduct(name, description, price, existingImages);
    }
  },

  updateProduct(name, description, price, imageUrls) {
    wx.request({
      url: `${app.globalData.baseUrl}/api/product/update`,
      method: 'POST',
      header: {
        token: app.globalData.token,
        'Content-Type': 'application/json'
      },
      data: {
        id: this.data.productId,
        name: name,
        description: description,
        price: parseFloat(price),
        images: imageUrls.join(',')
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          wx.showToast({
            title: '修改成功',
            icon: 'success'
          });
          
          setTimeout(() => {
            wx.navigateBack();
          }, 1500);
        } else {
          wx.showToast({
            title: res.data.message || '修改失败',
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
