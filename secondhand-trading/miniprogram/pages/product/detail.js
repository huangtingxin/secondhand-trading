const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    productId: null,
    product: {},
    images: [],
    isOwner: false,
    isCollected: false
  },

  onLoad(options) {
    // 同步最新 token
    const token = wx.getStorageSync('token');
    if (token) {
      app.globalData.token = token;
    }
    this.setData({
      productId: options.id
    });
    this.loadProductDetail();
    this.checkCollection();
  },

  onShow() {
    // 每次显示页面时刷新数据（编辑返回后）
    if (this.data.productId) {
      this.loadProductDetail();
      this.checkCollection();
    }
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
          const userId = wx.getStorageSync('userId');
          
          // 确保类型一致进行比较
          const isOwner = product.userId !== undefined && String(product.userId) === String(userId);
          
          console.log('Detail check - product.userId:', product.userId, 'stored userId:', userId, 'isOwner:', isOwner);
          
          // 处理图片数组
          let images = [];
          if (product.imageUrl) {
            // 使用后端返回的 imageUrl 字段
            images = [product.imageUrl.startsWith('http') ? product.imageUrl : `${app.globalData.baseUrl}${product.imageUrl}`];
          }
          // 兼容旧数据：如果没有 imageUrl 但有 images 字段
          else if (product.images) {
            try {
              const parsed = JSON.parse(product.images);
              if (Array.isArray(parsed)) {
                images = parsed.map(img => img.startsWith('http') ? img : `${app.globalData.baseUrl}${img}`);
              } else {
                const parts = product.images.split(',');
                images = parts.map(img => img.trim().startsWith('http') ? img.trim() : `${app.globalData.baseUrl}${img.trim()}`);
              }
            } catch (e) {
              const parts = product.images.split(',');
              images = parts.map(img => img.trim().startsWith('http') ? img.trim() : `${app.globalData.baseUrl}${img.trim()}`);
            }
          }
          
          this.setData({
            product: product,
            images: images,
            isOwner: isOwner
          });
        }
      }
    });
  },

  checkCollection() {
    if (!app.globalData.token) return;

    wx.request({
      url: `${app.globalData.baseUrl}/api/collection/check?productId=${this.data.productId}`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.setData({
            isCollected: res.data.data.isCollected
          });
        }
      }
    });
  },

  toggleCollection() {
    if (!app.checkLogin()) return;

    const url = this.data.isCollected 
      ? '/api/collection/cancel'
      : '/api/collection/add';

    wx.request({
      url: `${app.globalData.baseUrl}${url}`,
      method: 'POST',
      header: {
        token: app.globalData.token
      },
      data: {
        productId: this.data.productId
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.setData({
            isCollected: !this.data.isCollected
          });
          wx.showToast({
            title: this.data.isCollected ? '收藏成功' : '取消收藏',
            icon: 'success'
          });
        }
      }
    });
  },

  contactSeller() {
    if (!app.checkLogin()) return;

    wx.request({
      url: `${app.globalData.baseUrl}/api/chat/session`,
      method: 'POST',
      header: {
        token: app.globalData.token
      },
      data: {
        sellerId: this.data.product.userId,
        productId: this.data.productId
      },
      success: (res) => {
        if (res.data.code === 200) {
          const sessionId = res.data.data.sessionId;
          wx.navigateTo({
            url: `/pages/chat/chat?sessionId=${sessionId}&sellerId=${this.data.product.userId}&productId=${this.data.productId}`
          });
        }
      }
    });
  },

  // 立即购买 - 商城商品
  buyNow() {
    if (!app.checkLogin()) return;

    const product = this.data.product;
    wx.showModal({
      title: '确认购买',
      content: `确定购买「${product.name}」？\n价格：¥${product.price}`,
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '创建订单中...' });
          
          // 创建订单
          wx.request({
            url: `${app.globalData.baseUrl}/api/order/buyNow`,
            method: 'POST',
            header: {
              token: app.globalData.token,
              'Content-Type': 'application/json'
            },
            data: {
              productId: product.id,
              specId: null,
              quantity: 1,
              receiverName: '测试用户',
              receiverPhone: '13800138000',
              receiverAddress: '测试地址',
              remark: ''
            },
            success: (result) => {
              wx.hideLoading();
              if (result.data.code === 200) {
                const orderNo = result.data.data.orderNo;
                wx.showToast({
                  title: '下单成功',
                  icon: 'success'
                });
                // 跳转到订单详情页
                setTimeout(() => {
                  wx.navigateTo({
                    url: `/pages/order/detail?orderNo=${orderNo}`
                  });
                }, 1000);
              } else {
                wx.showToast({
                  title: result.data.message || '下单失败',
                  icon: 'none'
                });
              }
            },
            fail: () => {
              wx.hideLoading();
              wx.showToast({ title: '网络错误', icon: 'none' });
            }
          });
        }
      }
    });
  },

  goToEdit() {
    wx.navigateTo({
      url: `/pages/product/edit?id=${this.data.productId}`
    });
  },

  offlineProduct() {
    wx.showModal({
      title: '提示',
      content: '确定要下架该商品吗？',
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: `${app.globalData.baseUrl}/api/product/offline/${this.data.productId}`,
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
                this.loadProductDetail();
              }
            }
          });
        }
      }
    });
  },

  onShareAppMessage() {
    return {
      title: this.data.product.name,
      path: `/pages/product/detail?id=${this.data.productId}`,
      imageUrl: this.data.images.length > 0 ? this.data.images[0] : ''
    };
  },

  onShare() {
    wx.showShareMenu({
      withShareTicket: true,
      menus: ['shareAppMessage', 'shareTimeline']
    });
    
    wx.showToast({
      title: '请点击右上角分享',
      icon: 'none'
    });
  },

  onImageError(e) {
    const index = e.currentTarget.dataset.index;
    const images = this.data.images;
    if (images[index]) {
      images[index] = ''; // 清空无效图片
      this.setData({ images });
    }
  }
});
