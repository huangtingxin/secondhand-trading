const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    products: [],
    loading: true
  },

  onLoad() {
    // 同步最新 token
    const token = wx.getStorageSync('token');
    if (token) {
      app.globalData.token = token;
    }
  },

  onShow() {
    this.loadMyProducts();
  },

  loadMyProducts() {
    if (!app.globalData.token) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      setTimeout(() => {
        wx.navigateTo({
          url: '/pages/login/login'
        });
      }, 1500);
      return;
    }

    this.setData({ loading: true });

    wx.request({
      url: `${app.globalData.baseUrl}/api/product/my`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        this.setData({ loading: false });
        
        if (res.data.code === 200) {
          // 处理图片路径
          const products = (res.data.data || []).map(product => {
            let imageUrl = '';
            if (product.images) {
              imageUrl = `${this.data.baseUrl}${product.images}`;
            }
            return { ...product, imageUrl };
          });
          
          this.setData({
            products: products
          });
        } else {
          wx.showToast({
            title: res.data.message || '加载失败',
            icon: 'none'
          });
        }
      },
      fail: () => {
        this.setData({ loading: false });
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        });
      }
    });
  },

  goToDetail(e) {
    const productId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/product/detail?id=${productId}`
    });
  },

  goToPublish() {
    wx.switchTab({
      url: '/pages/product/publish'
    });
  },

  getImageUrl(images) {
    if (!images) {
      return '/images/default-product.png';
    }
    return `${this.data.baseUrl}${images}`;
  },

  goToEdit(e) {
    const productId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/product/edit?id=${productId}`
    });
  },

  toggleProduct(e) {
    const productId = e.currentTarget.dataset.id;
    const status = e.currentTarget.dataset.status;
    
    if (status === 1) {
      // 已上架 -> 下架
      wx.showModal({
        title: '提示',
        content: '确定要下架该商品吗？',
        success: (res) => {
          if (res.confirm) {
            this.offlineProductById(productId);
          }
        }
      });
    } else {
      // 已下架 -> 上架
      this.onlineProductById(productId);
    }
  },

  // 根据商品ID下架
  offlineProductById(productId) {
    wx.request({
      url: `${this.data.baseUrl}/api/product/offline/${productId}`,
      method: 'POST',
      header: {
        token: app.globalData.token
      },
      success: (result) => {
        if (result.data.code === 200) {
          wx.showToast({
            title: '下架成功',
            icon: 'success'
          });
          this.loadMyProducts();
        } else {
          wx.showToast({
            title: result.data.message || '下架失败',
            icon: 'none'
          });
        }
      },
      fail: () => {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        });
      }
    });
  },

  // 根据商品ID上架
  onlineProductById(productId) {
    wx.request({
      url: `${this.data.baseUrl}/api/product/online/${productId}`,
      method: 'POST',
      header: {
        token: app.globalData.token
      },
      success: (result) => {
        if (result.data.code === 200) {
          wx.showToast({
            title: '上架成功',
            icon: 'success'
          });
          this.loadMyProducts();
        } else {
          wx.showToast({
            title: result.data.message || '上架失败',
            icon: 'none'
          });
        }
      },
      fail: () => {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        });
      }
    });
  },

  offlineProduct(e) {
    const productId = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要下架该商品吗？',
      success: (res) => {
        if (res.confirm) {
          this.offlineProductById(productId);
        }
      }
    });
  },

  onlineProduct(e) {
    const productId = e.currentTarget.dataset.id;
    this.onlineProductById(productId);
  }
});
