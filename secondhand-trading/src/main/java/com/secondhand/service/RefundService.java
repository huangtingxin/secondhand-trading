package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.OrderInfo;
import com.secondhand.entity.Refund;
import com.secondhand.mapper.OrderInfoMapper;
import com.secondhand.mapper.RefundMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
public class RefundService {

    @Autowired
    private RefundMapper refundMapper;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    /**
     * 生成退款单号
     */
    private String generateRefundNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Random random = new Random();
        int randomNum = random.nextInt(9000) + 1000;
        return "REF" + dateStr + randomNum;
    }

    /**
     * 申请退款
     */
    @Transactional
    public String applyRefund(Long userId, String orderNo, BigDecimal refundAmount, 
                              String refundReason, String refundImages) {
        // 查询订单
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getUserId, userId));

        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 2) {
            throw new RuntimeException("只有已完成的订单才能申请退款");
        }

        // 检查是否已经申请过退款
        Refund existRefund = refundMapper.selectOne(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getOrderNo, orderNo)
                .eq(Refund::getStatus, 0));

        if (existRefund != null) {
            throw new RuntimeException("该订单已有待审核的退款申请");
        }

        // 创建退款申请
        Refund refund = new Refund();
        refund.setRefundNo(generateRefundNo());
        refund.setOrderId(order.getId());
        refund.setOrderNo(orderNo);
        refund.setUserId(userId);
        refund.setRefundAmount(refundAmount);
        refund.setRefundReason(refundReason);
        refund.setRefundImages(refundImages);
        refund.setStatus(0); // 待审核

        refundMapper.insert(refund);

        // 更新订单状态为退款中
        order.setStatus(4);
        orderInfoMapper.updateById(order);

        return refund.getRefundNo();
    }

    /**
     * 审核退款（管理员）
     */
    @Transactional
    public void auditRefund(String refundNo, Integer status, String auditRemark) {
        Refund refund = refundMapper.selectOne(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getRefundNo, refundNo));

        if (refund == null) {
            throw new RuntimeException("退款申请不存在");
        }

        if (refund.getStatus() != 0) {
            throw new RuntimeException("退款申请状态不正确");
        }

        refund.setStatus(status);
        refund.setAuditRemark(auditRemark);
        refund.setAuditTime(LocalDateTime.now());

        if (status == 1) {
            // 同意退款
            refund.setRefundTime(LocalDateTime.now());
            
            // 更新订单状态为已退款
            OrderInfo order = orderInfoMapper.selectById(refund.getOrderId());
            if (order != null) {
                order.setStatus(5); // 已退款
                order.setRefundTime(LocalDateTime.now());
                orderInfoMapper.updateById(order);
            }
        } else if (status == 2) {
            // 拒绝退款，恢复订单状态
            OrderInfo order = orderInfoMapper.selectById(refund.getOrderId());
            if (order != null) {
                order.setStatus(2); // 已完成
                orderInfoMapper.updateById(order);
            }
        }

        refundMapper.updateById(refund);
    }

    /**
     * 获取用户退款列表
     */
    public Page<Refund> getUserRefunds(Long userId, Integer pageNum, Integer pageSize) {
        Page<Refund> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Refund::getUserId, userId);
        wrapper.orderByDesc(Refund::getCreateTime);
        return refundMapper.selectPage(page, wrapper);
    }

    /**
     * 后台获取待审核退款
     */
    public Page<Refund> getPendingRefunds(Integer pageNum, Integer pageSize) {
        Page<Refund> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Refund::getStatus, 0); // 待审核
        wrapper.orderByDesc(Refund::getCreateTime);
        return refundMapper.selectPage(page, wrapper);
    }

    /**
     * 获取退款详情
     */
    public Refund getRefundDetail(String refundNo) {
        return refundMapper.selectOne(new LambdaQueryWrapper<Refund>()
                .eq(Refund::getRefundNo, refundNo));
    }
}
