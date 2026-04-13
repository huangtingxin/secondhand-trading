# 微信登录配置说明

## 小程序配置
- AppID: `wxe6f2799b2d9ae335` (已配置)
- Secret: 需要在 `application.yml` 中填入

## 获取Secret步骤
1. 登录 [微信公众平台](https://mp.weixin.qq.com/)
2. 使用 AppID: `wxe6f2799b2d9ae335` 对应的小程序登录
3. 进入 **开发管理** -> **开发设置**
4. 找到 **AppSecret**，点击"重置"获取
5. 将 Secret 填入 `application.yml` 的 `wechat.secret` 字段
6. 重启后端服务

## 手机号授权说明
- `getPhoneNumber` 接口已实现完整调用微信API
- 用户点击"微信一键登录"按钮时，会自动弹出手机号授权
- 授权成功后获取真实手机号并登录/注册
