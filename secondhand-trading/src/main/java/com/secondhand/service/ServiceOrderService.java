package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.ServiceItem;
import com.secondhand.entity.ServiceOrder;
import com.secondhand.mapper.ServiceItemMapper;
import com.secondhand.mapper.ServiceOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
public class ServiceOrderService {

    @Autowired
    private ServiceOrderMapper serviceOrderMapper;

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    /**
     * 生成工单号
     */
    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Random random = new Random();
        int randomNum = random.nextInt(9000) + 1000;
        return "SVC" + dateStr + randomNum;
    }

    /**
     * 创建预约工单
     */
    @Transactional
    public String createServiceOrder(Long userId, Long serviceId, 
                                      String customerName, String customerPhone,
                                      String customerAddress, String appointmentTime,
                                      String remark) {
        // 查询服务项目
        ServiceItem serviceItem = serviceItemMapper.selectById(serviceId);
        if (serviceItem == null || serviceItem.getStatus() != 1) {
            throw new RuntimeException("服务项目不存在或已下架");
        }

        // 创建工单
        ServiceOrder order = new ServiceOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setServiceId(serviceId);
        order.setServiceName(serviceItem.getName());
        order.setServicePrice(serviceItem.getPrice());
        order.setCustomerName(customerName);
        order.setCustomerPhone(customerPhone);
        order.setCustomerAddress(customerAddress);
        order.setAppointmentTime(appointmentTime);
        order.setStatus(0); // 待派单
        order.setRemark(remark);

        serviceOrderMapper.insert(order);

        return order.getOrderNo();
    }

    /**
     * 取消工单
     */
    @Transactional
    public void cancelOrder(String orderNo, Long userId) {
        ServiceOrder order = serviceOrderMapper.selectOne(new LambdaQueryWrapper<ServiceOrder>()
                .eq(ServiceOrder::getOrderNo, orderNo)
                .eq(ServiceOrder::getUserId, userId));

        if (order == null) {
            throw new RuntimeException("工单不存在");
        }

        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new RuntimeException("当前状态不能取消");
        }

        order.setStatus(3); // 已取消
        order.setCancelTime(LocalDateTime.now());
        serviceOrderMapper.updateById(order);
    }

    /**
     * 管理员派单
     */
    @Transactional
    public void dispatchOrder(String orderNo, String workerName, 
                               String workerPhone, String serviceTime) {
        ServiceOrder order = serviceOrderMapper.selectOne(new LambdaQueryWrapper<ServiceOrder>()
                .eq(ServiceOrder::getOrderNo, orderNo));

        if (order == null) {
            throw new RuntimeException("工单不存在");
        }

        if (order.getStatus() != 0) {
            throw new RuntimeException("工单状态不正确，无法派单");
        }

        order.setStatus(1); // 待上门
        order.setWorkerName(workerName);
        order.setWorkerPhone(workerPhone);
        order.setServiceTime(serviceTime);
        serviceOrderMapper.updateById(order);
    }

    /**
     * 管理员完成工单
     */
    @Transactional
    public void completeOrder(String orderNo) {
        ServiceOrder order = serviceOrderMapper.selectOne(new LambdaQueryWrapper<ServiceOrder>()
                .eq(ServiceOrder::getOrderNo, orderNo));

        if (order == null) {
            throw new RuntimeException("工单不存在");
        }

        if (order.getStatus() != 1) {
            throw new RuntimeException("工单状态不正确，无法完成");
        }

        order.setStatus(2); // 已完成
        order.setCompleteTime(LocalDateTime.now());
        serviceOrderMapper.updateById(order);
    }

    /**
     * 获取用户工单列表
     */
    public Page<ServiceOrder> getUserOrders(Long userId, Integer status, 
                                             Integer pageNum, Integer pageSize) {
        Page<ServiceOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ServiceOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceOrder::getUserId, userId);
        
        if (status != null) {
            wrapper.eq(ServiceOrder::getStatus, status);
        }
        
        wrapper.orderByDesc(ServiceOrder::getCreateTime);
        return serviceOrderMapper.selectPage(page, wrapper);
    }

    /**
     * 获取工单详情
     */
    public ServiceOrder getOrderDetail(String orderNo) {
        return serviceOrderMapper.selectOne(new LambdaQueryWrapper<ServiceOrder>()
                .eq(ServiceOrder::getOrderNo, orderNo));
    }

    /**
     * 后台获取待派单工单
     */
    public Page<ServiceOrder> getPendingDispatchOrders(Integer pageNum, Integer pageSize) {
        Page<ServiceOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ServiceOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceOrder::getStatus, 0); // 待派单
        wrapper.orderByDesc(ServiceOrder::getCreateTime);
        return serviceOrderMapper.selectPage(page, wrapper);
    }

    /**
     * 后台获取待上门工单
     */
    public Page<ServiceOrder> getPendingServiceOrders(Integer pageNum, Integer pageSize) {
        Page<ServiceOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ServiceOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceOrder::getStatus, 1); // 待上门
        wrapper.orderByDesc(ServiceOrder::getCreateTime);
        return serviceOrderMapper.selectPage(page, wrapper);
    }

    /**
     * 后台获取所有工单
     */
    public Page<ServiceOrder> getAllOrders(Integer pageNum, Integer pageSize) {
        Page<ServiceOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ServiceOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ServiceOrder::getCreateTime);
        return serviceOrderMapper.selectPage(page, wrapper);
    }
}
