package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.Result;
import com.secondhand.entity.OrderInfo;
import com.secondhand.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 从购物车创建订单
     */
    @PostMapping("/create")
    public Result<Map<String, Object>> createOrder(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        
        @SuppressWarnings("unchecked")
        java.util.List<Integer> cartIdsInt = (java.util.List<Integer>) params.get("cartIds");
        if (cartIdsInt == null || cartIdsInt.isEmpty()) {
            return Result.error("购物车为空");
        }
        java.util.List<Long> cartIds = cartIdsInt.stream().map(Long::valueOf).collect(java.util.stream.Collectors.toList());
        
        String receiverName = (String) params.get("receiverName");
        String receiverPhone = (String) params.get("receiverPhone");
        String receiverAddress = (String) params.get("receiverAddress");
        String remark = (String) params.get("remark");

        Map<String, Object> order = orderService.createOrderFromCart(userId, cartIds, 
                receiverName, receiverPhone, receiverAddress, remark);
        return Result.success(order);
    }

    /**
     * 立即购买
     */
    @PostMapping("/buyNow")
    public Result<Map<String, Object>> buyNow(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(params.get("productId").toString());
        Long specId = params.get("specId") != null ? Long.valueOf(params.get("specId").toString()) : null;
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        
        String receiverName = (String) params.get("receiverName");
        String receiverPhone = (String) params.get("receiverPhone");
        String receiverAddress = (String) params.get("receiverAddress");
        String remark = (String) params.get("remark");

        Map<String, Object> order = orderService.createOrderDirect(userId, productId, specId, quantity,
                receiverName, receiverPhone, receiverAddress, remark);
        return Result.success(order);
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay")
    public Result<Void> payOrder(@RequestBody Map<String, Object> params) {
        String orderNo = (String) params.get("orderNo");
        Integer payType = Integer.valueOf(params.get("payType").toString());
        
        orderService.payOrder(orderNo, payType);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel")
    public Result<Void> cancelOrder(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String orderNo = params.get("orderNo");
        
        orderService.cancelOrder(orderNo, userId);
        return Result.success();
    }

    /**
     * 申请退款/退货
     */
    @PostMapping("/refund/apply")
    public Result<Void> applyRefund(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String orderNo = params.get("orderNo");
        String reason = params.get("reason");
        
        orderService.applyRefund(orderNo, userId, reason);
        return Result.success();
    }

    /**
     * 确认收货
     */
    @PostMapping("/confirm")
    public Result<Void> confirmOrder(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String orderNo = params.get("orderNo");
        
        orderService.confirmOrder(orderNo, userId);
        return Result.success();
    }

    /**
     * 删除订单
     */
    @PostMapping("/delete")
    public Result<Void> deleteOrder(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String orderNo = params.get("orderNo");
        
        orderService.deleteOrder(orderNo, userId);
        return Result.success();
    }

    /**
     * 获取用户订单列表
     */
    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> getUserOrders(HttpServletRequest request,
                                                            @RequestParam(required = false) Integer status,
                                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        Page<Map<String, Object>> orders = orderService.getUserOrders(userId, status, pageNum, pageSize);
        return Result.success(orders);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/detail/{orderNo}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable String orderNo) {
        Map<String, Object> order = orderService.getOrderDetail(orderNo);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    // ==================== 管理员接口 ====================

    /**
     * 管理员确认配送完成
     */
    @PostMapping("/admin/confirm-delivery")
    public Result<Void> adminConfirmDelivery(@RequestBody Map<String, String> params) {
        String orderNo = params.get("orderNo");
        orderService.adminConfirmDelivery(orderNo);
        return Result.success();
    }

    /**
     * 管理员获取订单详情
     */
    @GetMapping("/admin/detail/{orderNo}")
    public Result<Map<String, Object>> adminGetOrderDetail(@PathVariable String orderNo) {
        Map<String, Object> order = orderService.getOrderDetail(orderNo);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 后台获取待配送订单
     */
    @GetMapping("/admin/pending-delivery")
    public Result<Page<OrderInfo>> getPendingDeliveryOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<OrderInfo> orders = orderService.getPendingDeliveryOrders(pageNum, pageSize);
        return Result.success(orders);
    }

    /**
     * 后台获取所有订单
     */
    @GetMapping("/admin/list")
    public Result<Page<OrderInfo>> getAllOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<OrderInfo> orders = orderService.getAllOrders(pageNum, pageSize);
        return Result.success(orders);
    }
}
