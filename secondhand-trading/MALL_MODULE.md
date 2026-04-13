# 商城模块开发完成说明

## ✅ 已完成功能

### 一、数据库设计

已创建5张新表：

1. **product_spec** - 商品规格表
   - 支持多规格（颜色、尺寸等）
   - 每个规格有独立的价格和库存
   - 支持排序

2. **cart** - 购物车表
   - 支持添加商品和规格
   - 支持选中/取消选中
   - 支持修改数量

3. **order_info** - 订单表
   - 订单号唯一
   - 支持多种状态：待支付(0)、待配送(1)、已完成(2)、已取消(3)、退款中(4)、已退款(5)
   - 记录收货信息
   - 记录支付时间和配送时间

4. **order_item** - 订单项表
   - 一个订单可以有多个商品
   - 记录商品快照（名称、图片、规格、价格）

5. **refund** - 退款表
   - 退款单号唯一
   - 支持退款状态：待审核(0)、同意退款(1)、拒绝退款(2)、退款成功(3)
   - 支持上传退款凭证图片
   - 记录审核信息和时间

### 二、后端API接口

#### 1. 购物车接口 (`/api/cart`)

- `POST /api/cart/add` - 添加到购物车
- `POST /api/cart/update` - 更新购物车数量
- `POST /api/cart/check` - 选中/取消选中
- `POST /api/cart/delete/{cartId}` - 删除购物车项
- `GET /api/cart/list` - 获取购物车列表
- `GET /api/cart/checked` - 获取选中的购物车项

#### 2. 订单接口 (`/api/order`)

**用户端：**
- `POST /api/order/create` - 从购物车创建订单
- `POST /api/order/buyNow` - 立即购买
- `POST /api/order/pay` - 支付订单
- `POST /api/order/cancel` - 取消订单
- `POST /api/order/confirm` - 确认收货
- `GET /api/order/list` - 获取订单列表（可按状态筛选）
- `GET /api/order/detail/{orderNo}` - 获取订单详情

**管理端：**
- `POST /api/order/admin/delivery` - 管理员确认配送完成
- `GET /api/order/admin/pending-delivery` - 获取待配送订单
- `GET /api/order/admin/list` - 获取所有订单

#### 3. 退款接口 (`/api/refund`)

**用户端：**
- `POST /api/refund/apply` - 申请退款
- `GET /api/refund/list` - 获取退款列表
- `GET /api/refund/detail/{refundNo}` - 获取退款详情

**管理端：**
- `POST /api/refund/admin/audit` - 审核退款
- `GET /api/refund/admin/pending` - 获取待审核退款

#### 4. 支付接口 (`/api/payment`)

- `POST /api/payment/wechat` - 发起微信支付（模拟）
- `POST /api/payment/alipay` - 发起支付宝支付（模拟）
- `POST /api/payment/wechat/notify` - 微信支付回调
- `POST /api/payment/alipay/notify` - 支付宝支付回调

### 三、核心业务逻辑

#### 1. 订单流程

```
用户下单 → 待支付(0) → 支付成功 → 待配送(1) → 配送完成 → 已完成(2)
                    ↓                              ↓
                取消订单(3)                   申请退款 → 退款中(4) → 已退款(5)
```

#### 2. 订单状态说明

- **0 - 待支付**：用户下单后未支付，可以取消订单
- **1 - 待配送**：用户已支付，等待线下配送
- **2 - 已完成**：配送完成，可以申请退款
- **3 - 已取消**：用户取消订单或超时未支付
- **4 - 退款中**：用户申请退款，等待管理员审核
- **5 - 已退款**：管理员同意退款并已完成退款

#### 3. 退款流程

```
已完成订单 → 用户申请退款 → 待审核(0) → 管理员审核
                                    ↓           ↓
                               同意退款(1)    拒绝退款(2)
                                    ↓
                               退款成功(3)
```

### 四、实体类和Mapper

已创建以下实体类和Mapper：

- `ProductSpec` / `ProductSpecMapper` - 商品规格
- `Cart` / `CartMapper` - 购物车
- `OrderInfo` / `OrderInfoMapper` - 订单
- `OrderItem` / `OrderItemMapper` - 订单项
- `Refund` / `RefundMapper` - 退款

### 五、Service层

已创建以下Service：

1. **CartService** - 购物车服务
   - 添加/更新/删除购物车
   - 查询购物车列表
   - 获取选中的购物车项

2. **OrderService** - 订单服务
   - 从购物车创建订单
   - 立即购买创建订单
   - 支付订单
   - 取消订单
   - 确认收货
   - 管理员确认配送
   - 查询订单列表和详情

3. **RefundService** - 退款服务
   - 申请退款
   - 审核退款
   - 查询退款列表和详情

### 六、Controller层

已创建以下Controller：

- `CartController` - 购物车控制器
- `OrderController` - 订单控制器
- `RefundController` - 退款控制器
- `PaymentController` - 支付控制器（模拟）

## 📝 使用说明

### 1. 初始化数据库

执行更新后的 `schema.sql` 文件，会创建所有商城相关的表：

```bash
mysql -u root -p < src/main/resources/schema.sql
```

### 2. API调用示例

#### 添加到购物车
```json
POST /api/cart/add
{
  "productId": 1,
  "specId": 2,
  "quantity": 1
}
```

#### 创建订单（从购物车）
```json
POST /api/order/create
{
  "cartIds": [1, 2, 3],
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "receiverAddress": "北京市朝阳区xxx",
  "remark": "请尽快配送"
}
```

#### 立即购买
```json
POST /api/order/buyNow
{
  "productId": 1,
  "specId": 2,
  "quantity": 1,
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "receiverAddress": "北京市朝阳区xxx"
}
```

#### 支付订单
```json
POST /api/order/pay
{
  "orderNo": "ORD20260410123456",
  "payType": 1  // 1-微信 2-支付宝
}
```

#### 申请退款
```json
POST /api/refund/apply
{
  "orderNo": "ORD20260410123456",
  "refundAmount": 99.00,
  "refundReason": "商品质量问题",
  "refundImages": "/uploads/refund1.jpg,/uploads/refund2.jpg"
}
```

#### 管理员审核退款
```json
POST /api/refund/admin/audit
{
  "refundNo": "REF20260410123456",
  "status": 1,  // 1-同意 2-拒绝
  "auditRemark": "同意退款"
}
```

## ⚠️ 注意事项

### 1. 支付接口

当前支付接口是**模拟实现**，返回假数据。实际项目中需要：

- **微信支付**：集成微信支付SDK，配置商户号、API密钥等
- **支付宝支付**：集成支付宝SDK，配置应用ID、私钥、公钥等
- **支付回调**：实现真实的回调处理逻辑，验证签名并更新订单状态

### 2. 商品规格

后台需要实现商品规格管理功能：
- 添加/编辑商品时设置多个规格
- 每个规格设置不同的价格和库存
- 规格排序功能

### 3. 库存管理

当前未实现库存扣减逻辑，实际项目中需要：
- 下单时扣减库存
- 取消订单时恢复库存
- 防止超卖（使用数据库锁或Redis）

### 4. 订单超时取消

建议添加定时任务：
- 超过30分钟未支付的订单自动取消
- 释放库存

### 5. 前端页面

还需要开发以下小程序页面：
- 购物车页面
- 确认订单页面
- 订单列表页面（待支付、待配送、已完成）
- 订单详情页面
- 退款申请页面
- 退款列表页面
- 后台订单管理页面
- 后台退款审核页面

## 🎯 下一步工作

1. **完善后台商品管理**
   - 商品规格管理界面
   - 商品排序功能

2. **开发小程序前端页面**
   - 购物车页面
   - 订单相关页面
   - 退款相关页面

3. **集成真实支付**
   - 对接微信支付
   - 对接支付宝支付

4. **优化功能**
   - 库存管理
   - 订单超时自动取消
   - 物流跟踪（如果需要）

5. **测试和优化**
   - 功能测试
   - 性能优化
   - 安全加固

## 📊 功能完成度

| 模块 | 后端API | 前端页面 | 完成度 |
|------|---------|----------|--------|
| 购物车 | ✅ 100% | ❌ 0% | 50% |
| 订单管理 | ✅ 100% | ❌ 0% | 50% |
| 支付功能 | ⚠️ 模拟实现 | ❌ 0% | 30% |
| 退款管理 | ✅ 100% | ❌ 0% | 50% |
| 商品规格 | ⚠️ 部分实现 | ❌ 0% | 30% |

**总体完成度**: 后端API基本完成，前端页面待开发

---

商城模块后端API已全部完成，可以开始开发前端页面了！
