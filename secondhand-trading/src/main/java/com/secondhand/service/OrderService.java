package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.*;
import com.secondhand.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class OrderService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductSpecMapper productSpecMapper;

    @Autowired
    private CartService cartService;

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Random random = new Random();
        int randomNum = random.nextInt(9000) + 1000;
        return "ORD" + dateStr + randomNum;
    }

    /**
     * 创建订单（从购物车）
     */
    @Transactional
    public Map<String, Object> createOrderFromCart(Long userId, List<Long> cartIds, 
                                                    String receiverName, String receiverPhone, 
                                                    String receiverAddress, String remark) {
        if (cartIds == null || cartIds.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        // 直接查询购物车项
        List<Cart> carts = new ArrayList<>();
        for (Long cartId : cartIds) {
            Cart cart = cartMapper.selectById(cartId);
            if (cart != null && cart.getUserId().equals(userId)) {
                carts.add(cart);
            }
        }

        if (carts.isEmpty()) {
            throw new RuntimeException("购物车为空或无权操作");
        }

        return createOrder(userId, carts, receiverName, receiverPhone, receiverAddress, remark);
    }

    /**
     * 立即购买创建订单
     */
    @Transactional
    public Map<String, Object> createOrderDirect(Long userId, Long productId, Long specId, 
                                                  Integer quantity,
                                                  String receiverName, String receiverPhone, 
                                                  String receiverAddress, String remark) {
        // 创建临时购物车项
        Cart tempCart = new Cart();
        tempCart.setProductId(productId);
        tempCart.setSpecId(specId);
        tempCart.setQuantity(quantity);

        List<Cart> carts = new ArrayList<>();
        carts.add(tempCart);

        return createOrder(userId, carts, receiverName, receiverPhone, receiverAddress, remark);
    }

    /**
     * 创建订单核心逻辑
     */
    @Transactional
    private Map<String, Object> createOrder(Long userId, List<Cart> carts, 
                                             String receiverName, String receiverPhone, 
                                             String receiverAddress, String remark) {
        String orderNo = generateOrderNo();
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // 计算总金额并创建订单项
        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null) {
                throw new RuntimeException("商品不存在：" + cart.getProductId());
            }

            BigDecimal price = product.getPrice();
            ProductSpec spec = null;
            
            if (cart.getSpecId() != null) {
                spec = productSpecMapper.selectById(cart.getSpecId());
                if (spec != null) {
                    price = spec.getPrice();
                }
            }

            BigDecimal itemTotal = price.multiply(new BigDecimal(cart.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderNo(orderNo);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImages() != null ? product.getImages().split(",")[0] : "");
            orderItem.setProductType(product.getType());
            orderItem.setSpecId(cart.getSpecId());
            orderItem.setSpecInfo(spec != null ? spec.getSpecName() + ":" + spec.getSpecValue() : "");
            orderItem.setPrice(price);
            orderItem.setQuantity(cart.getQuantity());
            orderItem.setTotalAmount(itemTotal);
            
            orderItems.add(orderItem);
        }

        // 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setStatus(0); // 待支付
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setRemark(remark);
        
        orderInfoMapper.insert(order);

        // 保存订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 返回订单信息
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getId());
        result.put("orderNo", orderNo);
        result.put("payAmount", totalAmount);

        return result;
    }

    /**
     * 支付订单（支付成功后扣减库存）
     */
    @Transactional
    public void payOrder(String orderNo, Integer payType) {
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确");
        }

        // 获取订单项并扣减库存
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderNo, orderNo));

        for (OrderItem item : items) {
            if (item.getSpecId() != null) {
                // 有规格，扣减规格库存
                ProductSpec spec = productSpecMapper.selectById(item.getSpecId());
                if (spec == null) {
                    throw new RuntimeException("商品规格不存在");
                }
                if (spec.getStock() < item.getQuantity()) {
                    throw new RuntimeException("库存不足，规格：" + spec.getSpecName() + "，剩余库存：" + spec.getStock());
                }
                // 扣减库存
                spec.setStock(spec.getStock() - item.getQuantity());
                productSpecMapper.updateById(spec);
            } else {
                // 无规格，扣减商品总库存（如果Product表有stock字段）
                // 目前Product表没有stock字段，暂时跳过
            }
        }

        // 更新订单状态为待配送
        order.setStatus(1);
        order.setPayType(payType);
        order.setPayTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
    }

    /**
     * 取消订单（取消后恢复库存）
     */
    @Transactional
    public void cancelOrder(String orderNo, Long userId) {
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getUserId, userId));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new RuntimeException("订单不能取消");
        }

        // 如果已支付，恢复库存
        if (order.getStatus() == 1) {
            List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderNo, orderNo));

            for (OrderItem item : items) {
                if (item.getSpecId() != null) {
                    ProductSpec spec = productSpecMapper.selectById(item.getSpecId());
                    if (spec != null) {
                        // 恢复库存
                        spec.setStock(spec.getStock() + item.getQuantity());
                        productSpecMapper.updateById(spec);
                    }
                }
            }
        }

        order.setStatus(3); // 已取消
        order.setCancelTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
    }

    /**
     * 确认收货（完成订单）
     */
    @Transactional
    public void confirmOrder(String orderNo, Long userId) {
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getUserId, userId));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setStatus(2); // 已完成
        order.setDeliveryTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
    }

    /**
     * 申请退款/退货
     */
    @Transactional
    public void applyRefund(String orderNo, Long userId, String reason) {
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getUserId, userId));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new RuntimeException("该订单不支持退款");
        }

        // 状态改为退款中
        order.setStatus(4);
        order.setRefundReason(reason);
        order.setRefundTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
    }

    /**
     * 删除订单（仅已取消/已退款状态可删除）
     */
    @Transactional
    public void deleteOrder(String orderNo, Long userId) {
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getUserId, userId));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 3 && order.getStatus() != 5) {
            throw new RuntimeException("该订单不可删除");
        }

        // 删除订单项
        orderItemMapper.delete(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderNo, orderNo));

        // 删除订单
        orderInfoMapper.deleteById(order.getId());
    }

    /**
     * 管理员确认配送完成
     */
    @Transactional
    public void adminConfirmDelivery(String orderNo) {
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setStatus(2); // 已完成
        order.setDeliveryTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
    }

    /**
     * 获取用户订单列表
     */
    public Page<Map<String, Object>> getUserOrders(Long userId, Integer status, 
                                                    Integer pageNum, Integer pageSize) {
        Page<OrderInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getUserId, userId);
        
        if (status != null) {
            wrapper.eq(OrderInfo::getStatus, status);
        }
        
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        
        Page<OrderInfo> orderPage = orderInfoMapper.selectPage(page, wrapper);

        // 组装订单详情
        Page<Map<String, Object>> resultPage = new Page<>();
        resultPage.setCurrent(orderPage.getCurrent());
        resultPage.setSize(orderPage.getSize());
        resultPage.setTotal(orderPage.getTotal());
        resultPage.setPages(orderPage.getPages());

        List<Map<String, Object>> records = new ArrayList<>();
        for (OrderInfo order : orderPage.getRecords()) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("order", order);

            // 获取订单项
            List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderNo, order.getOrderNo()));
            orderMap.put("items", items);

            records.add(orderMap);
        }

        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 获取订单详情
     */
    public Map<String, Object> getOrderDetail(String orderNo) {
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo));

        if (order == null) {
            return null;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);

        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderNo, orderNo));
        result.put("items", items);

        return result;
    }

    /**
     * 后台获取待配送订单
     */
    public Page<OrderInfo> getPendingDeliveryOrders(Integer pageNum, Integer pageSize) {
        Page<OrderInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getStatus, 1); // 待配送
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        return orderInfoMapper.selectPage(page, wrapper);
    }

    /**
     * 后台获取所有订单
     */
    public Page<OrderInfo> getAllOrders(Integer pageNum, Integer pageSize) {
        Page<OrderInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        return orderInfoMapper.selectPage(page, wrapper);
    }
}
