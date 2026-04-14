// pages/mall/list.js
const app = getApp();

Page({
  data: {
    products: [],
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    loading: false,
    baseUrl: app.globalData.baseUrl || 'http://192.168.2.66:8081'
  },

  onLoad() {
    this.loadProducts();
  },

  onShow() {
    // 每次显示时刷新数据
    this.setData({ products: [], pageNum: 1, hasMore: true });
    this.loadProducts();
  },

  onPullDownRefresh() {
    this.setData({ products: [], pageNum: 1, hasMore: true });
    this.loadProducts();
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.setData({ pageNum: this.data.pageNum + 1 });
      this.loadProducts();
    }
  },

  loadProducts() {
    if (this.data.loading || !this.data.hasMore) return;
    
    this.setData({ loading: true });
    
    wx.request({
      url: `${this.data.baseUrl}/api/product/mall/list`,
      data: {
        pageNum: this.data.pageNum,
        pageSize: this.data.pageSize
      },
      success: (res) => {
        if (res.data.code === 200) {
          const data = res.data.data;
          
          // 处理图片路径
          const processedRecords = (data.records || []).map(product => {
            let imageUrl = '';
            if (product.images) {
              // 如果是相对路径，拼接 baseUrl
              if (product.images.startsWith('http')) {
                imageUrl = product.images;
              } else {
                imageUrl = this.data.baseUrl + product.images;
              }
            }
            return { ...product, imageUrl };
          });
          
          const newProducts = this.data.pageNum === 1 
            ? processedRecords 
            : [...this.data.products, ...processedRecords];
          
          this.setData({
            products: newProducts,
            hasMore: this.data.pageNum < data.pages,
            loading: false
          });
        } else {
          wx.showToast({ title: res.data.message || '加载失败', icon: 'none' });
        }
      },
      fail: () => {
        wx.showToast({ title: '网络请求失败', icon: 'none' });
      },
      complete: () => {
        this.setData({ loading: false });
        wx.stopPullDownRefresh();
      }
    });
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/mall/detail?id=${id}`
    });
  }
});
