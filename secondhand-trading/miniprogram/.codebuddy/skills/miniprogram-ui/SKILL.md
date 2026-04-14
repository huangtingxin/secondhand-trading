---
name: miniprogram-ui
description: 微信小程序 UI 开发技能，提供 WXML/WXSS 模板、组件样式规范、WeUI 组件使用指南。适用于小程序页面布局、按钮样式、列表卡片、表单组件等 UI 开发场景。
---

# 微信小程序 UI 技能

## 概述

提供微信小程序 UI 开发的标准化模板和最佳实践，涵盖页面布局、按钮、表单、列表卡片等常用组件样式。

## 常用 WXSS 模板

### 页面容器

```css
.container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 20rpx;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
  box-sizing: border-box;
}
```

### Flex 布局工具类

```css
.flex { display: flex; }
.flex-col { display: flex; flex-direction: column; }
.flex-center { display: flex; align-items: center; justify-content: center; }
.flex-between { display: flex; align-items: center; justify-content: space-between; }
.flex-wrap { flex-wrap: wrap; }
.flex-1 { flex: 1; }
```

### 按钮样式

```css
.btn {
  padding: 20rpx 40rpx;
  border-radius: 8rpx;
  font-size: 28rpx;
  text-align: center;
  border: none;
  box-sizing: border-box;
  line-height: 1.5;
}

.btn-primary {
  background-color: #07c160;
  color: white;
}

.btn-default {
  background-color: #f5f5f5;
  color: #666;
}

.btn-danger {
  background-color: #ff4d4f;
  color: white;
}
```

### 卡片组件

```css
.card {
  background: white;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}
```

### 商品列表项

```css
.product-item {
  display: flex;
  background: white;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.product-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  margin-left: 20rpx;
  overflow: hidden;
}

.product-name {
  font-size: 30rpx;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  font-size: 36rpx;
  color: #ff4d4f;
  font-weight: bold;
}
```

### 表单输入框

```css
.input-group {
  margin-bottom: 30rpx;
}

.input-label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 12rpx;
}

.input-field {
  width: 100%;
  padding: 20rpx;
  border: 1rpx solid #ddd;
  border-radius: 8rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.input-field:focus {
  border-color: #07c160;
}
```

### 图片上传

```css
.upload-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.upload-item {
  width: 200rpx;
  height: 200rpx;
  position: relative;
}

.upload-img {
  width: 100%;
  height: 100%;
  border-radius: 8rpx;
}

.upload-add {
  width: 200rpx;
  height: 200rpx;
  border: 2rpx dashed #ddd;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 60rpx;
  color: #999;
}
```

### 空状态

```css
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}

.empty-icon {
  font-size: 120rpx;
  margin-bottom: 30rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
  margin-bottom: 40rpx;
}
```

## 常用 WXML 模板

### 商品卡片

```wxml
<view class="product-item" bindtap="goToDetail" data-id="{{item.id}}">
  <image class="product-image" src="{{baseUrl}}{{item.images}}" mode="aspectFill"></image>
  <view class="product-info">
    <view class="product-name">{{item.name}}</view>
    <view class="product-price">?{{item.price}}</view>
    <view class="product-meta">
      <text>{{item.viewCount}}浏览</text>
      <text>{{item.wantCount}}想要</text>
    </view>
  </view>
</view>
```

### 操作按钮组

```wxml
<view class="action-btns">
  <button class="action-btn edit-btn" bindtap="goToEdit" data-id="{{item.id}}">编辑</button>
  <button class="action-btn {{item.status === 1 ? 'offline-btn' : 'online-btn'}}" 
          bindtap="{{item.status === 1 ? 'offlineProduct' : 'onlineProduct'}}">
    {{item.status === 1 ? '下架' : '上架'}}
  </button>
</view>
```

## 设计规范

### 颜色系统

- 主色：`#07c160` (微信绿)
- 危险色：`#ff4d4f`
- 警告色：`#faad14`
- 背景色：`#f5f5f5`
- 文字主色：`#333333`
- 文字次要：`#666666`
- 文字辅助：`#999999`

### 间距规范

- 页面内边距：`20rpx` / `24rpx`
- 卡片间距：`20rpx`
- 元素间距：`16rpx` - `24rpx`
- 按钮内边距：`20rpx 40rpx`

### 圆角规范

- 小圆角：`6rpx` - `8rpx`
- 中圆角：`12rpx`
- 大圆角：`16rpx` - `24rpx`
- 全圆角：`50%`

### 安全区域

始终为底部导航、底部按钮留出安全区域：

```css
padding-bottom: constant(safe-area-inset-bottom);
padding-bottom: env(safe-area-inset-bottom);
```
