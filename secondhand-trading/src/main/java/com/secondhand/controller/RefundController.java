package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.Result;
import com.secondhand.entity.Refund;
import com.secondhand.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/refund")
public class RefundController {

    @Autowired
    private RefundService refundService;

    /**
     * 申请退款
     */
    @PostMapping("/apply")
    public Result<Map<String, String>> applyRefund(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        String orderNo = (String) params.get("orderNo");
        BigDecimal refundAmount = new BigDecimal(params.get("refundAmount").toString());
        String refundReason = (String) params.get("refundReason");
        String refundImages = (String) params.get("refundImages");

        String refundNo = refundService.applyRefund(userId, orderNo, refundAmount, refundReason, refundImages);
        
        Map<String, String> result = new HashMap<>();
        result.put("refundNo", refundNo);
        return Result.success(result);
    }

    /**
     * 获取用户退款列表
     */
    @GetMapping("/list")
    public Result<Page<Refund>> getUserRefunds(HttpServletRequest request,
                                                @RequestParam(defaultValue = "1") Integer pageNum,
                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        Page<Refund> refunds = refundService.getUserRefunds(userId, pageNum, pageSize);
        return Result.success(refunds);
    }

    /**
     * 获取退款详情
     */
    @GetMapping("/detail/{refundNo}")
    public Result<Refund> getRefundDetail(@PathVariable String refundNo) {
        Refund refund = refundService.getRefundDetail(refundNo);
        if (refund == null) {
            return Result.error("退款申请不存在");
        }
        return Result.success(refund);
    }

    // ==================== 管理员接口 ====================

    /**
     * 审核退款
     */
    @PostMapping("/admin/audit")
    public Result<Void> auditRefund(@RequestBody Map<String, Object> params) {
        String refundNo = (String) params.get("refundNo");
        Integer status = Integer.valueOf(params.get("status").toString());
        String auditRemark = (String) params.get("auditRemark");

        refundService.auditRefund(refundNo, status, auditRemark);
        return Result.success();
    }

    /**
     * 后台获取待审核退款
     */
    @GetMapping("/admin/pending")
    public Result<Page<Refund>> getPendingRefunds(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Refund> refunds = refundService.getPendingRefunds(pageNum, pageSize);
        return Result.success(refunds);
    }
}
