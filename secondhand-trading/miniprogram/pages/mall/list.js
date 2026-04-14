// pages/mall/list.js
const app = getApp();

Page({
  data: {
    products: [],
    pageNum: 1,
    pageSize: 20,
    hasMore: true,
    loading: false,
    baseUrl: app.globalData.baseUrl || 'http://192.168.2.4:8081',
    categories: [],        // 父类品类列表
    selectedCategoryId: null,  // 选中的品类ID
  },

  onLoad() {
    this.loadCategories();
    this.loadProducts();
  },

  onShow() {
    // 每次显示时刷新数据
    this.setData({ products: [], pageNum: 1, hasMore: true });
    this.loadProducts();
  },

  onPullDownRefresh() {
    this.setData({ products: [], pageNum: 1, hasMore: true });
    this.loadCategories();
    this.loadProducts();
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.setData({ pageNum: this.data.pageNum + 1 });
      this.loadProducts();
    }
  },

  // 加载父类品类
  loadCategories() {
    wx.request({
      url: `${this.data.baseUrl}/api/category/tree`,
      success: (res) => {
        if (res.data.code === 200) {
          const categories = res.data.data || [];
          // 只取父类（没有parentId或parentId为0的）
          const parentCategories = categories.filter(c => !c.parentId || c.parentId === 0);
          this.setData({ categories: parentCategories });
        }
      }
    });
  },

  // 选择品类筛选
  selectCategory(e) {
    const categoryId = e.currentTarget.dataset.id;
    // 切换选中状态
    const newCategoryId = this.data.selectedCategoryId === categoryId ? null : categoryId;
    this.setData({ 
      selectedCategoryId: newCategoryId,
      products: [],
      pageNum: 1,
      hasMore: true
    });
    this.loadProducts();
  },

  loadProducts() {
    if (this.data.loading || !this.data.hasMore) return;
    
    this.setData({ loading: true });
    
    const url = `${this.data.baseUrl}/api/product/mall/list`;
    const data = {
      pageNum: this.data.pageNum,
      pageSize: this.data.pageSize
    };
    
    // 如果选中了品类，添加品类筛选参数
    if (this.data.selectedCategoryId) {
      data.categoryId = this.data.selectedCategoryId;
    }
    
    wx.request({
      url: url,
      data: data,
      success: (res) => {
        if (res.data.code === 200) {
          const data = res.data.data;
          
          // 处理图片路径
          const processedRecords = (data.records || []).map(product => {
            let imageUrl = '';
            if (product.images) {
              const firstImage = product.images.split(',')[0];
              // 如果是相对路径，拼接 baseUrl
              if (firstImage.startsWith('http')) {
                imageUrl = firstImage;
              } else {
                imageUrl = this.data.baseUrl + firstImage;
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
