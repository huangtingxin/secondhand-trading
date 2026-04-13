# 二手交易小程序项目说明

## 项目结构

```
secondhand-trading/
├── src/main/java/com/secondhand/     # 后端Java代码
│   ├── controller/                    # 控制器层
│   ├── service/                       # 服务层
│   ├── mapper/                        # 数据访问层
│   ├── entity/                        # 实体类
│   ├── common/                        # 通用类
│   ├── config/                        # 配置类
│   ├── interceptor/                   # 拦截器
│   └── utils/                         # 工具类
├── src/main/resources/                # 资源文件
│   ├── application.yml                # 配置文件
│   └── schema.sql                     # 数据库脚本
├── miniprogram/                       # 微信小程序前端
│   ├── pages/                         # 页面
│   │   ├── index/                     # 首页（商品列表）
│   │   ├── login/                     # 登录页
│   │   ├── product/                   # 商品相关页面
│   │   │   ├── detail.js              # 商品详情
│   │   │   ├── publish.js             # 发布商品
│   │   │   └── edit.js                # 编辑商品
│   │   ├── chat/                      # 聊天相关页面
│   │   │   ├── chat.js                # 聊天窗口
│   │   │   └── sessions.js            # 消息列表
│   │   └── user/                      # 用户相关页面
│   │       ├── user.js                # 个人中心
│   │       └── collections.js         # 我的收藏
│   ├── app.js                         # 小程序入口
│   ├── app.json                       # 小程序配置
│   └── app.wxss                       # 全局样式
└── pom.xml                            # Maven配置
```

## 功能模块

### 一、用户端功能

#### 1. 登录功能
- ✅ 微信手机号一键登录
- ✅ JWT Token认证
- ✅ 登录状态校验

#### 2. 闲置二手模块
- ✅ 发布商品（最多9张图片）
- ✅ 商品名称、描述、价格
- ✅ 重新编辑后重新发布
- ✅ 按最新上传排序
- ✅ 自己发布的商品显示下架按钮
- ✅ 非本人不显示下架按钮

#### 3. 聊天功能
- ✅ 点击"我想要"进入聊天
- ✅ 发送文字消息
- ✅ 发送图片消息
- ✅ 消息中心显示未读数
- ✅ 我的消息在右边，对方在左边
- ✅ 会话列表展示

#### 4. 分享功能
- ✅ 支持分享到微信

#### 5. 收藏功能
- ✅ 收藏商品
- ✅ 取消收藏
- ✅ 查看我的收藏

### 二、后台管理功能

#### 1. 用户管理
- ✅ 查看用户列表
- ✅ 对用户禁言（设置状态）

#### 2. 商品管理
- ✅ 查看所有商品
- ✅ 商品置顶
- ✅ 商品下架

## 技术栈

### 后端
- Spring Boot 2.7.14
- MyBatis Plus 3.5.3.1
- MySQL
- JWT (JSON Web Token)
- FastJSON
- Lombok

### 前端
- 微信小程序原生开发
- WXML + WXSS + JavaScript

## 部署步骤

### 1. 数据库配置

执行 `src/main/resources/schema.sql` 创建数据库和表：

```bash
mysql -u root -p < src/main/resources/schema.sql
```

修改 `application.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/secondhand_trading
    username: your_username
    password: your_password
```

### 2. 微信配置

修改 `application.yml` 中的微信配置：
```yaml
wechat:
  appid: your-wechat-appid
  secret: your-wechat-secret
```

### 3. 文件上传路径

修改 `application.yml` 中的上传路径：
```yaml
file:
  upload-path: D:/uploads/secondhand/
```

### 4. 启动后端

```bash
cd secondhand-trading
mvn clean install
mvn spring-boot:run
```

后端将在 http://localhost:8080 启动

### 5. 配置小程序

1. 下载并安装微信开发者工具
2. 导入 `miniprogram` 目录
3. 修改 `app.js` 中的 `baseUrl` 为后端地址
4. 编译运行

## API接口说明

### 认证接口
- POST `/api/auth/login` - 微信登录
- GET `/api/auth/userinfo` - 获取用户信息
- POST `/api/auth/update` - 更新用户信息

### 商品接口
- POST `/api/product/publish` - 发布商品
- POST `/api/product/update` - 更新商品
- POST `/api/product/offline/{id}` - 下架商品
- GET `/api/product/list` - 商品列表
- GET `/api/product/detail/{id}` - 商品详情
- GET `/api/product/my` - 我的商品
- GET `/api/product/search` - 搜索商品

### 收藏接口
- POST `/api/collection/add` - 添加收藏
- POST `/api/collection/cancel` - 取消收藏
- GET `/api/collection/check` - 检查是否收藏
- GET `/api/collection/my` - 我的收藏

### 聊天接口
- POST `/api/chat/session` - 创建/获取会话
- POST `/api/chat/send` - 发送消息
- GET `/api/chat/messages` - 获取消息列表
- GET `/api/chat/sessions` - 获取会话列表
- POST `/api/chat/read` - 标记已读
- GET `/api/chat/unread` - 获取未读数

### 文件接口
- POST `/api/file/upload` - 上传文件

### 管理接口
- GET `/api/admin/users` - 用户列表
- POST `/api/admin/user/ban` - 禁言用户
- GET `/api/admin/product/list` - 商品列表（管理端）
- POST `/api/admin/product/offline/{id}` - 下架商品（管理端）
- POST `/api/admin/product/top` - 置顶商品

## 注意事项

1. **微信配置**：需要在微信公众平台申请appid和secret
2. **HTTPS**：生产环境需要使用HTTPS
3. **图片存储**：建议使用OSS等云存储服务
4. **实时通讯**：当前使用轮询方式，生产环境建议使用WebSocket
5. **安全性**：需要添加更完善的权限验证和数据校验

## 待优化项

1. 添加商品分类功能
2. 添加商品筛选功能（价格区间、地区等）
3. 添加订单管理功能
4. 添加支付功能
5. 添加评价系统
6. 优化聊天实时性（使用WebSocket）
7. 添加消息推送功能
8. 添加举报功能
9. 完善后台管理系统界面

## 联系方式

如有问题，请提交Issue或联系开发者。
