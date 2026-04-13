const app = getApp();

Page({
  data: {
    phone: '',
    code: '',
    userId: '1',
    countdown: 0
  },

  // 输入手机号
  onInputPhone(e) {
    this.setData({
      phone: e.detail.value
    });
  },

  // 输入验证码
  onInputCode(e) {
    this.setData({
      code: e.detail.value
    });
  },

  // 发送验证码
  sendCode() {
    const phone = this.data.phone;
    
    if (!phone || phone.length !== 11) {
      wx.showToast({
        title: '请输入11位手机号',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({ title: '发送中...' });

    wx.request({
      url: `${app.globalData.baseUrl}/api/auth/send-code`,
      method: 'POST',
      data: { phone: phone },
      success: (res) => {
        wx.hideLoading();
        if (res.data.code === 200) {
          wx.showToast({
            title: '验证码已发送（查看控制台）',
            icon: 'success'
          });
          // 开始倒计时
          this.startCountdown();
        } else {
          wx.showToast({
            title: res.data.message || '发送失败',
            icon: 'none'
          });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({ title: '网络错误', icon: 'none' });
      }
    });
  },

  // 倒计时
  startCountdown() {
    let count = 60;
    this.setData({ countdown: count });
    
    const timer = setInterval(() => {
      count--;
      if (count <= 0) {
        clearInterval(timer);
        this.setData({ countdown: 0 });
      } else {
        this.setData({ countdown: count });
      }
    }, 1000);
  },

  // 短信验证码登录
  onSmsLogin() {
    const phone = this.data.phone;
    const code = this.data.code;
    
    if (!phone || phone.length !== 11) {
      wx.showToast({
        title: '请输入11位手机号',
        icon: 'none'
      });
      return;
    }

    if (!code || code.length !== 6) {
      wx.showToast({
        title: '请输入6位验证码',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({ title: '登录中...' });

    wx.request({
      url: `${app.globalData.baseUrl}/api/auth/sms-login`,
      method: 'POST',
      data: { phone: phone, code: code },
      success: (result) => {
        wx.hideLoading();
        
        if (result.data.code === 200) {
          const { token, userId, phone, nickname, avatar } = result.data.data;
          
          wx.setStorageSync('token', token);
          wx.setStorageSync('userId', userId);
          
          app.globalData.token = token;
          app.globalData.userInfo = {
            userId,
            phone,
            nickname,
            avatar
          };

          wx.showToast({
            title: '登录成功',
            icon: 'success'
          });

          setTimeout(() => {
            wx.switchTab({
              url: '/pages/index/index'
            });
          }, 1500);
        } else {
          wx.showToast({
            title: result.data.message || '登录失败',
            icon: 'none'
          });
        }
      },
      fail: (err) => {
        wx.hideLoading();
        console.error('登录请求失败:', err);
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        });
      }
    });
  },

  // 输入用户ID
  onInputUserId(e) {
    this.setData({
      userId: e.detail.value
    });
  },

  // 测试登录 - 直接调用后端测试接口
  onTestLogin() {
    const userId = this.data.userId;
    
    if (!userId || userId <= 0) {
      wx.showToast({
        title: '请输入有效的用户ID',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '登录中...'
    });

    // 调用后端测试登录接口
    wx.request({
      url: `${app.globalData.baseUrl}/api/auth/test-login`,
      method: 'POST',
      data: {
        userId: parseInt(userId)
      },
      success: (result) => {
        wx.hideLoading();
        
        if (result.data.code === 200) {
          const { token, userId, phone, nickname, avatar } = result.data.data;
          
          // 保存token和用户信息
          wx.setStorageSync('token', token);
          wx.setStorageSync('userId', userId);
          
          app.globalData.token = token;
          app.globalData.userInfo = {
            userId,
            phone,
            nickname,
            avatar
          };

          wx.showToast({
            title: '登录成功',
            icon: 'success'
          });

          // 跳转到首页
          setTimeout(() => {
            wx.switchTab({
              url: '/pages/index/index'
            });
          }, 1500);
        } else {
          wx.showToast({
            title: result.data.message || '登录失败',
            icon: 'none'
          });
        }
      },
      fail: (err) => {
        wx.hideLoading();
        console.error('登录请求失败:', err);
        wx.showToast({
          title: '网络错误，请检查后端服务',
          icon: 'none',
          duration: 2000
        });
      }
    });
  },

  // 微信登录(需要真实AppID)
  onGetPhoneNumber(e) {
    if (e.detail.errMsg !== 'getPhoneNumber:ok') {
      wx.showToast({
        title: '授权失败',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '登录中...'
    });

    // 获取微信登录code
    wx.login({
      success: (res) => {
        if (res.code) {
          // 调用后端登录接口
          wx.request({
            url: `${app.globalData.baseUrl}/api/auth/login`,
            method: 'POST',
            data: {
              code: res.code,
              phoneCode: e.detail.code
            },
            success: (result) => {
              wx.hideLoading();
              
              if (result.data.code === 200) {
                const { token, userId, phone, nickname, avatar } = result.data.data;
                
                // 保存token和用户信息
                wx.setStorageSync('token', token);
                wx.setStorageSync('userId', userId);
                
                app.globalData.token = token;
                app.globalData.userInfo = {
                  userId,
                  phone,
                  nickname,
                  avatar
                };

                wx.showToast({
                  title: '登录成功',
                  icon: 'success'
                });

                // 跳转到首页
                setTimeout(() => {
                  wx.switchTab({
                    url: '/pages/index/index'
                  });
                }, 1500);
              } else {
                wx.showToast({
                  title: result.data.message || '登录失败',
                  icon: 'none'
                });
              }
            },
            fail: () => {
              wx.hideLoading();
              wx.showToast({
                title: '网络错误',
                icon: 'none'
              });
            }
          });
        }
      }
    });
  }
});
