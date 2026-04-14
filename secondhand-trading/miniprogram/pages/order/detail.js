const app = getApp();

Page({
  data: {
    baseUrl: app.globalData.baseUrl || 'http://192.168.2.4:8081',
    order: {},
    items: []
  },

  onLoad(options) {
    if (options.orderNo) {
      this.loadOrderDetail(options.orderNo);
    }
  },

  loadOrderDetail(orderNo) {
    wx.showLoading({ title: '加载中...' });
    wx.request({
      url: `${this.data.baseUrl}/api/order/detail/${orderNo}`,
      header: {
        token: app.globalData.token
      },
      success: (res) => {
        wx.hideLoading();
        if (res.data.code === 200) {
          const data = res.data.data;
          this.setData({
            order: data.order,
            items: data.items || []
          });
        } else {
          wx.showToast({ title: res.data.message || '加载失败', icon: 'none' });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({ title: '加载失败', icon: 'none' });
      }
    });
  },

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

  cancelOrder() {
    const orderNo = this.data.order.orderNo;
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
                this.loadOrderDetail(orderNo);
              } else {
                wx.showToast({ title: res.data.message || '操作失败', icon: 'none' });
              }
            }
          });
        }
      }
    });
  },

  payOrder() {
    const order = this.data.order;
    wx.showModal({
      title: '提示',
      content: `确认支付 ¥${order.payAmount}？`,
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: `${this.data.baseUrl}/api/order/pay`,
            method: 'POST',
            header: {
              'Content-Type': 'application/json',
              token: app.globalData.token
            },
            data: { orderNo: order.orderNo, payType: 1 },
            success: (res) => {
              if (res.data.code === 200) {
                wx.showToast({ title: '支付成功', icon: 'success' });
                this.loadOrderDetail(order.orderNo);
              } else {
                wx.showToast({ title: res.data.message || '支付失败', icon: 'none' });
              }
            }
          });
        }
      }
    });
  },

  applyRefund() {
    const orderNo = this.data.order.orderNo;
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
                this.loadOrderDetail(orderNo);
              } else {
                wx.showToast({ title: res.data.message || '申请失败', icon: 'none' });
              }
            }
          });
        }
      }
    });
  }
});
