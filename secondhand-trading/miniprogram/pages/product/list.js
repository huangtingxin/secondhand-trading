const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl,
    products: [],
    pageNum: 1,
    pageSize: 20,
    hasMore: true,
    loading: false,
    keyword: '',
    type: 0
  },

  onLoad(options) {
    const type = options.type === 'mall' ? 1 : 0;
    this.setData({
      type: type
    });
    // 设置页面标题
    wx.setNavigationBarTitle({
      title: type === 1 ? '商城' : '闲置二手'
    });
    this.loadProducts();
  },

  onShow() {
    // 每次显示页面时刷新数据（从发布页返回时生效）
    this.setData({
      pageNum: 1,
      hasMore: true,
      products: []
    });
    this.loadProducts();
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMore();
    }
  },

  onSearchInput(e) {
    this.setData({ keyword: e.detail.value });
  },

  onSearch() {
    console.log('Search triggered, keyword:', this.data.keyword);
    wx.showLoading({ title: '搜索中...' });
    
    this.setData({
      products: [],
      pageNum: 1,
      hasMore: true,
      loading: false
    });
    
    this.loadProducts();
  },

  loadProducts() {
    if (this.data.loading) {
      console.log('Already loading, skip');
      return;
    }
    
    console.log('Loading products, page:', this.data.pageNum, 'keyword:', this.data.keyword, 'type:', this.data.type);
    this.setData({ loading: true });

    let url = '';
    if (this.data.keyword) {
      // 搜索模式 - 闲置商品搜索
      url = `${this.data.baseUrl}/api/product/search?keyword=${encodeURIComponent(this.data.keyword)}&pageNum=${this.data.pageNum}&pageSize=${this.data.pageSize}&type=0`;
    } else if (this.data.type === 1) {
      // 商城商品
      url = `${this.data.baseUrl}/api/product/mall/list?pageNum=${this.data.pageNum}&pageSize=${this.data.pageSize}`;
    } else {
      // 闲置二手
      url = `${this.data.baseUrl}/api/product/list?pageNum=${this.data.pageNum}&pageSize=${this.data.pageSize}`;
    }

    console.log('Request URL:', url);

    wx.request({
      url: url,
      method: 'GET',
      success: (res) => {
        console.log('Response:', res.data);
        wx.hideLoading();
        if (res.data.code === 200) {
          const { records, current, pages } = res.data.data;
          
          const processedRecords = records.map(product => {
            let imageUrl = '';
            // 使用后端返回的 imageUrl 字段
            if (product.imageUrl) {
              imageUrl = product.imageUrl.startsWith('http') ? product.imageUrl : `${this.data.baseUrl}${product.imageUrl}`;
            }
            // 兼容旧数据
            else if (product.images) {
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
            products: this.data.pageNum === 1 ? processedRecords : [...this.data.products, ...processedRecords],
            hasMore: current < pages,
            loading: false
          });
        } else {
          this.setData({ loading: false });
          wx.showToast({ title: res.data.message || '加载失败', icon: 'none' });
        }
      },
      fail: (err) => {
        console.error('Request failed:', err);
        wx.hideLoading();
        this.setData({ loading: false });
        wx.showToast({ title: '网络请求失败', icon: 'none' });
      }
    });
  },

  loadMore() {
    this.setData({ pageNum: this.data.pageNum + 1 });
    this.loadProducts();
  },

  goToDetail(e) {
    const productId = e.currentTarget.dataset.id;
    // 根据类型跳转
    if (this.data.type === 1) {
      wx.navigateTo({
        url: `/pages/mall/detail?id=${productId}`
      });
    } else {
      wx.navigateTo({
        url: `/pages/product/detail?id=${productId}`
      });
    }
  },

  onImageError(e) {
    const index = e.currentTarget.dataset.index;
    const products = this.data.products;
    if (products[index]) {
      products[index].imageError = true;
      this.setData({ products });
    }
  },

  getImageUrl(images) {
    if (!images || images === '[]') {
      return '/images/default-product.png';
    }
    
    let imageUrl = '';
    try {
      const imagesArray = JSON.parse(images);
      if (imagesArray.length > 0) {
        imageUrl = `${this.data.baseUrl}${imagesArray[0]}`;
      }
    } catch (e) {
      const imageArray = images.split(',');
      if (imageArray.length > 0 && imageArray[0]) {
        imageUrl = `${this.data.baseUrl}${imageArray[0]}`;
      }
    }
    
    return imageUrl || '/images/default-product.png';
  }
});
