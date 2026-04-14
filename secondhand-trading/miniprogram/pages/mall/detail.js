// pages/mall/detail.js
const app = getApp();

Page({
  data: {
    product: null,
    images: [],
    specs: [],
    selectedSpec: null,
    quantity: 1,
    currentPrice: 0,
    currentStock: 0,
    baseUrl: app.globalData.baseUrl || 'http://192.168.2.4:8081',
    currentIndex: 0,
    userId: null,
    showOrderForm: false,
    receiverName: '',
    receiverPhone: '',
    receiverAddress: '',
    remark: '',
    payType: 1,
    totalAmount: 0,
    submitting: false
  },

  onLoad(options) {
    const userInfo = app.globalData.userInfo;
    this.setData({ userId: userInfo ? userInfo.id : null });
    
    if (options.id) {
      this.loadProductDetail(options.id);
    }
  },

  loadProductDetail(id) {
    wx.showLoading({ title: '加载中...' });
    
    wx.request({
      url: `${this.data.baseUrl}/api/product/detail/${id}`,
      success: (res) => {
        wx.hideLoading();
        if (res.data.code === 200) {
          const product = res.data.data;
          const images = product.images ? product.images.split(',') : [];
          
          // 获取规格列表
          const specs = product.specList || [];
          let currentPrice = product.price;
          let currentStock = product.stock || 0;
          
          this.setData({ 
            product, 
            images,
            specs,
            currentPrice,
            currentStock,
            totalAmount: currentPrice * this.data.quantity
          });
        } else {
          wx.showToast({ title: res.data.message || '加载失败', icon: 'none' });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({ title: '网络请求失败', icon: 'none' });
      }
    });
  },

  onImageChange(e) {
    this.setData({ currentIndex: e.detail.current });
  },

  previewImage(e) {
    const index = e.currentTarget.dataset.index;
    const urls = this.data.images.map(img => this.data.baseUrl + img);
    wx.previewImage({
      current: urls[index],
      urls: urls
    });
  },

  // 选择规格
  selectSpec(e) {
    const specId = e.currentTarget.dataset.id;
    const spec = this.data.specs.find(s => s.id === specId);
    if (spec) {
      this.setData({
        selectedSpec: spec,
        currentPrice: spec.price,
        currentStock: spec.stock || 0,
        totalAmount: spec.price * this.data.quantity
      });
    }
  },

  // 减少数量
  decreaseQty() {
    if (this.data.quantity > 1) {
      const newQty = this.data.quantity - 1;
      this.setData({
        quantity: newQty,
        totalAmount: this.data.currentPrice * newQty
      });
    }
  },

  // 增加数量
  increaseQty() {
    const maxStock = this.data.currentStock;
    if (this.data.quantity < maxStock) {
      const newQty = this.data.quantity + 1;
      this.setData({
        quantity: newQty,
        totalAmount: this.data.currentPrice * newQty
      });
    } else {
      wx.showToast({ title: '库存不足', icon: 'none' });
    }
  },

  goToChat() {
    if (!app.checkLogin()) {
      return;
    }
    // 跳转到客服聊天页面
    // 传递商品信息给客服
    const productInfo = {
      id: this.data.product.id,
      name: this.data.product.name,
      price: this.data.currentPrice,
      image: this.data.images.length > 0 ? this.data.images[0] : ''
    };
    wx.navigateTo({
      url: `/pages/chat/chat?type=customer&productId=${this.data.product.id}&productInfo=${encodeURIComponent(JSON.stringify(productInfo))}`
    });
  },

  // 显示订单表单
  showOrderForm() {
    if (!this.data.userId) {
      wx.showModal({
        title: '提示',
        content: '请先登录',
        success: (res) => {
          if (res.confirm) {
            wx.switchTab({ url: '/pages/user/user' });
          }
        }
      });
      return;
    }
    
    // 检查是否有规格需要选择
    if (this.data.specs.length > 0 && !this.data.selectedSpec) {
      wx.showToast({ title: '请先选择规格', icon: 'none' });
      return;
    }
    
    this.setData({ showOrderForm: true });
  },

  hideOrderForm() {
    this.setData({ showOrderForm: false });
  },

  onReceiverNameInput(e) {
    this.setData({ receiverName: e.detail.value });
  },

  onReceiverPhoneInput(e) {
    this.setData({ receiverPhone: e.detail.value });
  },

  onReceiverAddressInput(e) {
    this.setData({ receiverAddress: e.detail.value });
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  selectPayType(e) {
    this.setData({ payType: parseInt(e.currentTarget.dataset.type) });
  },

  // 提交订单
  submitOrder() {
    // 验证表单
    if (!this.data.receiverName) {
      wx.showToast({ title: '请输入收货人姓名', icon: 'none' });
      return;
    }
    if (!this.data.receiverPhone) {
      wx.showToast({ title: '请输入联系电话', icon: 'none' });
      return;
    }
    if (!this.data.receiverAddress) {
      wx.showToast({ title: '请输入收货地址', icon: 'none' });
      return;
    }

    this.setData({ submitting: true });

    const params = {
      productId: this.data.product.id,
      specId: this.data.selectedSpec ? this.data.selectedSpec.id : null,
      quantity: this.data.quantity,
      receiverName: this.data.receiverName,
      receiverPhone: this.data.receiverPhone,
      receiverAddress: this.data.receiverAddress,
      remark: this.data.remark
    };

    wx.request({
      url: `${this.data.baseUrl}/api/order/buyNow`,
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        'token': app.globalData.token
      },
      data: params,
      success: (res) => {
        if (res.data.code === 200) {
          const orderNo = res.data.data.orderNo;
          // 测试阶段：模拟支付成功
          this.mockPayOrder(orderNo);
        } else {
          wx.showToast({ title: res.data.message || '创建订单失败', icon: 'none' });
          this.setData({ submitting: false });
        }
      },
      fail: () => {
        wx.showToast({ title: '网络请求失败', icon: 'none' });
        this.setData({ submitting: false });
      }
    });
  },

  // 模拟支付（测试阶段）
  mockPayOrder(orderNo) {
    wx.request({
      url: `${this.data.baseUrl}/api/order/pay`,
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        'token': app.globalData.token
      },
      data: {
        orderNo: orderNo,
        payType: this.data.payType
      },
      success: (res) => {
        this.setData({ submitting: false });
        if (res.data.code === 200) {
          wx.showModal({
            title: '支付成功',
            content: '订单已提交，请等待发货',
            showCancel: false,
            success: () => {
              this.hideOrderForm();
              // 重置表单
              this.setData({
                receiverName: '',
                receiverPhone: '',
                receiverAddress: '',
                remark: '',
                quantity: 1
              });
            }
          });
        } else {
          wx.showToast({ title: res.data.message || '支付失败', icon: 'none' });
        }
      },
      fail: () => {
        this.setData({ submitting: false });
        wx.showToast({ title: '支付请求失败', icon: 'none' });
      }
    });
  }
});
