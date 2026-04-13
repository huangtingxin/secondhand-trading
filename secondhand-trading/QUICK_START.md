# 快速开始指南

## 环境要求

### 后端
- JDK 1.8 或以上
- Maven 3.6+
- MySQL 5.7 或以上

### 前端
- 微信开发者工具（最新版本）

## 快速启动步骤

### 第一步：初始化数据库

1. 确保MySQL服务已启动
2. 执行数据库脚本：

```bash
# Windows
mysql -u root -p < src\main\resources\schema.sql

# Linux/Mac
mysql -u root -p < src/main/resources/schema.sql
```

或者直接在MySQL客户端中执行 `schema.sql` 文件的内容。

### 第二步：配置后端

1. 打开 `src/main/resources/application.yml`
2. 修改数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/secondhand_trading?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root        # 改为你的MySQL用户名
    password: root        # 改为你的MySQL密码
```

3. 修改微信配置（可选，用于测试可以先不配置）：

```yaml
wechat:
  appid: your-wechat-appid      # 替换为你的微信小程序AppID
  secret: your-wechat-secret     # 替换为你的微信小程序AppSecret
```

4. 配置文件上传路径：

```yaml
file:
  upload-path: D:/uploads/secondhand/   # Windows
  # 或
  upload-path: /home/uploads/secondhand/ # Linux/Mac
```

### 第三步：启动后端

#### 方式一：使用启动脚本（推荐）

**Windows:**
```bash
start-backend.bat
```

**Linux/Mac:**
```bash
chmod +x start-backend.sh
./start-backend.sh
```

#### 方式二：使用Maven命令

```bash
cd secondhand-trading
mvn clean package -DskipTests
mvn spring-boot:run
```

启动成功后，你会看到类似这样的输出：
```
Started SecondhandTradingApplication in X.XXX seconds
```

访问 http://localhost:8080 确认服务已启动。

### 第四步：配置小程序

1. 下载并安装 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)

2. 打开微信开发者工具

3. 选择"导入项目"

4. 项目目录选择：`E:\project-java\secondhand-trading\miniprogram`

5. AppID填写：
   - 如果有正式AppID，填写你的AppID
   - 如果只是测试，可以选择"测试号"

6. 项目名称：二手交易小程序

7. 点击"导入"

### 第五步：配置小程序后端地址

1. 在微信开发者工具中打开 `app.js`

2. 确认 `baseUrl` 配置正确：

```javascript
globalData: {
  baseUrl: 'http://localhost:8080',  // 确保端口与后端一致
  token: '',
  userInfo: null
}
```

3. **重要**：由于是本地开发，需要配置不校验合法域名
   
   - 点击右上角"详情"
   - 选择"本地设置"
   - 勾选"不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书"

### 第六步：编译运行

1. 在微信开发者工具中点击"编译"按钮

2. 如果一切正常，你应该能看到小程序的首页

3. 点击登录按钮进行测试

## 功能测试流程

### 1. 登录测试
- 点击登录按钮
- 授权手机号（开发环境下会模拟成功）
- 登录成功后跳转到首页

### 2. 发布商品
- 点击首页右下角的"+"按钮
- 上传图片（最多9张）
- 填写商品名称、价格、描述
- 点击"发布商品"

### 3. 浏览商品
- 首页展示所有上架商品
- 点击商品卡片查看详情
- 可以搜索商品

### 4. 收藏商品
- 进入商品详情页
- 点击收藏按钮
- 在"我的-我的收藏"查看

### 5. 聊天功能
- 进入商品详情页（非自己发布的）
- 点击"我想要"按钮
- 进入聊天页面
- 发送文字或图片消息

### 6. 查看消息
- 点击底部"消息"标签
- 查看所有会话
- 未读消息会显示红点

### 7. 个人中心
- 点击底部"我的"标签
- 查看个人信息
- 查看我的收藏
- 查看我的发布
- 退出登录

## 常见问题

### 1. 后端启动失败

**问题**: 连接数据库失败
**解决**: 
- 检查MySQL是否启动
- 检查数据库配置是否正确
- 确认数据库 `secondhand_trading` 已创建

**问题**: 端口被占用
**解决**: 
- 修改 `application.yml` 中的端口号
- 或关闭占用8080端口的程序

### 2. 小程序无法请求后端

**问题**: 请求失败，网络错误
**解决**:
- 确认后端服务已启动
- 确认 `baseUrl` 配置正确
- 确认已勾选"不校验合法域名"

### 3. 图片上传失败

**问题**: 上传文件失败
**解决**:
- 检查配置的上传路径是否存在
- 检查文件夹是否有写入权限
- 创建上传目录：`mkdir -p D:/uploads/secondhand/`

### 4. 微信登录失败

**问题**: 获取手机号失败
**解决**:
- 检查微信AppID和Secret配置
- 开发环境下会使用模拟数据，不影响测试

## 开发建议

### 后端开发
- 使用IDEA或其他Java IDE打开项目
- 安装Lombok插件
- 配置热部署（可选）

### 小程序开发
- 熟悉微信小程序开发文档
- 使用微信开发者工具的调试工具
- 注意真机测试

## 下一步

项目已经可以正常运行和使用，你可以：

1. 根据需求调整UI样式
2. 添加更多功能（分类、筛选、订单等）
3. 优化性能
4. 部署到生产环境
5. 完善后台管理系统界面

## 技术支持

如遇到问题，请检查：
1. README.md 文档
2. 代码注释
3. 控制台错误信息

祝使用愉快！🎉
