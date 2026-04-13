package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.Result;
import com.secondhand.entity.ServiceOrder;
import com.secondhand.service.ServiceOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/service-order")
public class ServiceOrderController {

    @Autowired
    private ServiceOrderService serviceOrderService;

    /**
     * 用户预约工单
     */
    @PostMapping("/book")
    public Result<Map<String, String>> bookService(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long serviceId = Long.valueOf(params.get("serviceId").toString());
        String customerName = (String) params.get("customerName");
        String customerPhone = (String) params.get("customerPhone");
        String customerAddress = (String) params.get("customerAddress");
        String appointmentTime = (String) params.get("appointmentTime");
        String remark = (String) params.get("remark");

        String orderNo = serviceOrderService.createServiceOrder(userId, serviceId, 
                customerName, customerPhone, customerAddress, appointmentTime, remark);

        Map<String, String> result = new HashMap<>();
        result.put("orderNo", orderNo);
        return Result.success(result);
    }

    /**
     * 取消工单
     */
    @PostMapping("/cancel")
    public Result<Void> cancelOrder(HttpServletRequest request, @RequestBody Map<String, String> params) {
        Long userId = (Long) request.getAttribute("userId");
        String orderNo = params.get("orderNo");

        serviceOrderService.cancelOrder(orderNo, userId);
        return Result.success();
    }

    /**
     * 获取用户工单列表
     */
    @GetMapping("/list")
    public Result<Page<ServiceOrder>> getUserOrders(HttpServletRequest request,
                                                     @RequestParam(required = false) Integer status,
                                                     @RequestParam(defaultValue = "1") Integer pageNum,
                                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        Page<ServiceOrder> orders = serviceOrderService.getUserOrders(userId, status, pageNum, pageSize);
        return Result.success(orders);
    }

    /**
     * 获取工单详情
     */
    @GetMapping("/detail/{orderNo}")
    public Result<ServiceOrder> getOrderDetail(@PathVariable String orderNo) {
        ServiceOrder order = serviceOrderService.getOrderDetail(orderNo);
        if (order == null) {
            return Result.error("工单不存在");
        }
        return Result.success(order);
    }

    // ==================== 管理员接口 ====================

    /**
     * 管理员派单
     */
    @PostMapping("/admin/dispatch")
    public Result<Void> dispatchOrder(@RequestBody Map<String, String> params) {
        String orderNo = params.get("orderNo");
        String workerName = params.get("workerName");
        String workerPhone = params.get("workerPhone");
        String serviceTime = params.get("serviceTime");

        serviceOrderService.dispatchOrder(orderNo, workerName, workerPhone, serviceTime);
        return Result.success();
    }

    /**
     * 管理员完成工单
     */
    @PostMapping("/admin/complete")
    public Result<Void> completeOrder(@RequestBody Map<String, String> params) {
        String orderNo = params.get("orderNo");
        serviceOrderService.completeOrder(orderNo);
        return Result.success();
    }

    /**
     * 后台获取待派单工单
     */
    @GetMapping("/admin/pending-dispatch")
    public Result<Page<ServiceOrder>> getPendingDispatchOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ServiceOrder> orders = serviceOrderService.getPendingDispatchOrders(pageNum, pageSize);
        return Result.success(orders);
    }

    /**
     * 后台获取待上门工单
     */
    @GetMapping("/admin/pending-service")
    public Result<Page<ServiceOrder>> getPendingServiceOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ServiceOrder> orders = serviceOrderService.getPendingServiceOrders(pageNum, pageSize);
        return Result.success(orders);
    }

    /**
     * 后台获取所有工单
     */
    @GetMapping("/admin/list")
    public Result<Page<ServiceOrder>> getAllOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ServiceOrder> orders = serviceOrderService.getAllOrders(pageNum, pageSize);
        return Result.success(orders);
    }
}
