const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    collections: []
  },

  onLoad() {
    this.loadCollections();
  },

  loadCollections() {
    wx.showLoading({
      title: '加载中...'
    });

    wx.request({
      url: `${app.globalData.baseUrl}/api/collection/my`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          // 处理图片URL
          const processedCollections = res.data.data.map(product => {
            let imageUrl = '';
            if (product.imageUrl) {
              imageUrl = product.imageUrl.startsWith('http') ? product.imageUrl : `${this.data.baseUrl}${product.imageUrl}`;
            } else if (product.images) {
              try {
                const parsed = JSON.parse(product.images);
                if (Array.isArray(parsed) && parsed.length > 0) {
                  imageUrl = parsed[0].startsWith('http') ? parsed[0] : `${this.data.baseUrl}${parsed[0]}`;
                }
              } catch (e) {
                const parts = product.images.split(',');
                if (parts.length > 0 && parts[0]) {
                  imageUrl = parts[0].trim().startsWith('http') ? parts[0].trim() : `${this.data.baseUrl}${parts[0].trim()}`;
                }
              }
            }
            return { ...product, imageUrl };
          });
          
          this.setData({
            collections: processedCollections
          });
        }
      }
    });
  },

  goToDetail(e) {
    const productId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/product/detail?id=${productId}`
    });
  },

  cancelCollection(e) {
    const productId = e.currentTarget.dataset.id;
    
    wx.showModal({
      title: '提示',
      content: '确定要取消收藏吗？',
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: `${app.globalData.baseUrl}/api/collection/cancel`,
            method: 'POST',
            header: {
              token: app.globalData.token
            },
            data: {
              productId: productId
            },
            success: (result) => {
              if (result.data.code === 200) {
                wx.showToast({
                  title: '已取消',
                  icon: 'success'
                });
                this.loadCollections();
              }
            }
          });
        }
      }
    });
  }
});
