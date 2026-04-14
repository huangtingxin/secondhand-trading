const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl || 'http://192.168.2.4:8081',
    orders: [],
    currentStatus: -1,  // -1表示全部
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    loading: false
  },

  onLoad(options) {
    // 如果有传入状态参数
    if (options.status) {
      this.setData({ currentStatus: parseInt(options.status) });
    }
    this.loadOrders();
  },

  onShow() {
    // 每次显示刷新订单
    this.setData({ pageNum: 1, orders: [], hasMore: true });
    this.loadOrders();
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.setData({ pageNum: this.data.pageNum + 1 });
      this.loadOrders();
    }
  },

  // 切换标签
  switchTab(e) {
    const status = parseInt(e.currentTarget.dataset.status);
    this.setData({
      currentStatus: status,
      pageNum: 1,
      orders: [],
      hasMore: true
    });
    this.loadOrders();
  },

  // 加载订单列表
  loadOrders() {
    if (this.data.loading || !this.data.hasMore) return;
    
    this.setData({ loading: true });

    const url = this.data.currentStatus === -1
      ? `${this.data.baseUrl}/api/order/list?pageNum=${this.data.pageNum}&pageSize=${this.data.pageSize}`
      : `${this.data.baseUrl}/api/order/list?status=${this.data.currentStatus}&pageNum=${this.data.pageNum}&pageSize=${this.data.pageSize}`;

    wx.request({
      url: url,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        if (res.data.code === 200) {
          const data = res.data.data;
          const newOrders = this.data.pageNum === 1 
            ? (data.records || []) 
            : [...this.data.orders, ...(data.records || [])];
          
          this.setData({
            orders: newOrders,
            hasMore: newOrders.length < data.total
          });
        } else {
          wx.showToast({ title: res.data.message || '加载失败', icon: 'none' });
        }
      },
      fail: () => {
        wx.showToast({ title: '加载失败', icon: 'none' });
      },
      complete: () => {
        this.setData({ loading: false });
      }
    });
  },

  // 获取状态文本
  getStatusText(status) {
    const statusMap = {
      0: '待支付',
      1: '待发货',
      2: '已完成',
      3: '已取消',
      4: '退款中',
      5: '已退款'
    };
    return statusMap[status] || '未知';
  },

  // 取消订单
  cancelOrder(e) {
    const orderNo = e.currentTarget.dataset.orderno;
    wx.showModal({
      title: '提示',
      content: '确定要取消该订单吗？',
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: `${this.data.baseUrl}/api/order/cancel`,
            method: 'POST',
            header: {
              'Content-Type': 'application/json',
              token: app.globalData.token
            },
            data: { orderNo: orderNo },
            success: (res) => {
              if (res.data.code === 200) {
                wx.showToast({ title: '订单已取消', icon: 'success' });
                this.refreshOrders();
              } else {
                wx.showToast({ title: res.data.message || '操作失败', icon: 'none' });
              }
            }
          });
        }
      }
    });
  },

  // 支付订单
  payOrder(e) {
    const orderNo = e.currentTarget.dataset.orderno;
    const amount = e.currentTarget.dataset.amount;
    
    wx.showModal({
      title: '提示',
      content: `确认支付 ¥${amount}？`,
      success: (res) => {
        if (res.confirm) {
          // 模拟支付
          wx.request({
            url: `${this.data.baseUrl}/api/order/pay`,
            method: 'POST',
            header: {
              'Content-Type': 'application/json',
              token: app.globalData.token
            },
            data: { orderNo: orderNo, payType: 1 },
            success: (res) => {
              if (res.data.code === 200) {
                wx.showToast({ title: '支付成功', icon: 'success' });
                this.refreshOrders();
              } else {
                wx.showToast({ title: res.data.message || '支付失败', icon: 'none' });
              }
            }
          });
        }
      }
    });
  },

  // 申请退款
  applyRefund(e) {
    const orderNo = e.currentTarget.dataset.orderno;
    wx.showModal({
      title: '申请退款',
      content: '请输入退款原因',
      editable: true,
      placeholderText: '请输入退款原因',
      success: (res) => {
        if (res.confirm && res.content) {
          wx.request({
            url: `${this.data.baseUrl}/api/order/refund/apply`,
            method: 'POST',
            header: {
              'Content-Type': 'application/json',
              token: app.globalData.token
            },
            data: { orderNo: orderNo, reason: res.content },
            success: (res) => {
              if (res.data.code === 200) {
                wx.showToast({ title: '申请已提交', icon: 'success' });
                this.refreshOrders();
              } else {
                wx.showToast({ title: res.data.message || '申请失败', icon: 'none' });
              }
            }
          });
        }
      }
    });
  },

  // 删除订单
  deleteOrder(e) {
    const orderNo = e.currentTarget.dataset.orderno;
    wx.showModal({
      title: '提示',
      content: '确定要删除该订单吗？',
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: `${this.data.baseUrl}/api/order/delete`,
            method: 'POST',
            header: {
              token: app.globalData.token
            },
            data: { orderNo: orderNo },
            success: (res) => {
              if (res.data.code === 200) {
                wx.showToast({ title: '订单已删除', icon: 'success' });
                this.refreshOrders();
              } else {
                wx.showToast({ title: res.data.message || '删除失败', icon: 'none' });
              }
            }
          });
        }
      }
    });
  },

  // 刷新订单列表
  refreshOrders() {
    this.setData({ pageNum: 1, orders: [], hasMore: true });
    this.loadOrders();
  },

  // 跳转订单详情
  goToDetail(e) {
    const orderNo = e.currentTarget.dataset.orderno;
    wx.navigateTo({
      url: `/pages/order/detail?orderNo=${orderNo}`
    });
  }
});
