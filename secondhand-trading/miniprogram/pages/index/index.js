const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    products: [],
    services: [],
    pageNum: 1,
    pageSize: 20,
    hasMore: true,
    keyword: '',
    advertisements: [],
    currentModule: 'secondhand',
    currentModuleName: '闲置二手'
  },

  onLoad() {
    this.loadAdvertisements();
    this.loadCurrentModuleData();
  },

  onReachBottom() {
    if (this.data.hasMore && (this.data.currentModule === 'secondhand' || this.data.currentModule === 'mall')) {
      this.loadMore();
    }
  },

  loadAdvertisements() {
    wx.request({
      url: `${app.globalData.baseUrl}/api/advertisement/list`,
      success: (res) => {
        if (res.data.code === 200) {
          this.setData({
            advertisements: res.data.data || []
          });
        }
      }
    });
  },

  loadCurrentModuleData() {
    const module = this.data.currentModule;
    
    if (module === 'secondhand') {
      this.loadProducts();
    } else if (module === 'mall') {
      this.loadMallProducts();
    } else if (module === 'service') {
      this.loadServices();
    } else if (module === 'affairs') {
      // 办事通模块 - 暂时显示空列表或提示
      wx.showToast({
        title: '办事通模块开发中',
        icon: 'none'
      });
    }
  },

  loadProducts() {
    wx.showLoading({
      title: '加载中...'
    });

    wx.request({
      url: `${app.globalData.baseUrl}/api/product/list?pageNum=${this.data.pageNum}&pageSize=${this.data.pageSize}`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          const { records, current, pages } = res.data.data;
          
          // 处理图片路径 - 使用后端返回的 imageUrl 字段
          const processedRecords = records.map(product => {
            let imageUrl = '';
            if (product.imageUrl) {
              imageUrl = product.imageUrl.startsWith('http') ? product.imageUrl : `${this.data.baseUrl}${product.imageUrl}`;
            }
            return { ...product, imageUrl };
          });
          
          this.setData({
            products: this.data.pageNum === 1 ? processedRecords : [...this.data.products, ...processedRecords],
            hasMore: current < pages
          });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({
          title: '加载失败',
          icon: 'none'
        });
      }
    });
  },

  loadMallProducts() {
    wx.showLoading({
      title: '加载中...'
    });

    wx.request({
      url: `${app.globalData.baseUrl}/api/product/mall/list?pageNum=${this.data.pageNum}&pageSize=${this.data.pageSize}`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          const { records, current, pages } = res.data.data;
          
          // 处理图片路径 - 使用后端返回的 imageUrl 字段
          const processedRecords = records.map(product => {
            let imageUrl = '';
            if (product.imageUrl) {
              imageUrl = product.imageUrl.startsWith('http') ? product.imageUrl : `${this.data.baseUrl}${product.imageUrl}`;
            }
            return { ...product, imageUrl };
          });
          
          this.setData({
            products: this.data.pageNum === 1 ? processedRecords : [...this.data.products, ...processedRecords],
            hasMore: current < pages
          });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({
          title: '加载失败',
          icon: 'none'
        });
      }
    });
  },

  loadServices() {
    wx.showLoading({
      title: '加载中...'
    });

    wx.request({
      url: `${app.globalData.baseUrl}/api/service/list`,
      success: (res) => {
        wx.hideLoading();
        
        if (res.data.code === 200) {
          this.setData({
            services: res.data.data || [],
            hasMore: false
          });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({
          title: '加载失败',
          icon: 'none'
        });
      }
    });
  },

  loadMore() {
    this.setData({
      pageNum: this.data.pageNum + 1
    });
    this.loadCurrentModuleData();
  },

  goToModule(e) {
    const module = e.currentTarget.dataset.module;
    const moduleNames = {
      'secondhand': '闲置二手',
      'mall': '商城',
      'service': '便民服务',
      'affairs': '办事通'
    };
    
    this.setData({
      currentModule: module,
      currentModuleName: moduleNames[module],
      pageNum: 1,
      products: [],
      services: [],
      hasMore: true
    });
    this.loadCurrentModuleData();
  },

  goToDetail(e) {
    const productId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/product/detail?id=${productId}`
    });
  },

  goToServiceDetail(e) {
    const serviceId = e.currentTarget.dataset.id;
    // TODO: 创建服务项目详情页
    wx.showToast({
      title: '服务详情页开发中',
      icon: 'none'
    });
  },

  goToPublish() {
    if (!app.checkLogin()) {
      return;
    }
    
    wx.navigateTo({
      url: '/pages/product/publish'
    });
  },

  // 跳转到商品列表页
  goToProductList() {
    wx.navigateTo({
      url: `/pages/product/list?type=${this.data.currentModule}`
    });
  },

  // 获取图片URL（备用方法，现在后端已返回 imageUrl）
  getImageUrl(images) {
    if (!images) {
      return '';
    }
    // 尝试解析JSON数组
    try {
      const parsed = JSON.parse(images);
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed[0].startsWith('http') ? parsed[0] : `${this.data.baseUrl}${parsed[0]}`;
      }
    } catch (e) {
      // 逗号分隔的字符串
      const parts = images.split(',');
      if (parts.length > 0 && parts[0]) {
        return parts[0].trim().startsWith('http') ? parts[0].trim() : `${this.data.baseUrl}${parts[0].trim()}`;
      }
    }
    return '';
  }
});
