package com.secondhand.controller;

import com.secondhand.common.Result;
import com.secondhand.entity.ChatMessage;
import com.secondhand.entity.ChatSession;
import com.secondhand.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/session")
    public Result<Map<String, Long>> createOrGetSession(HttpServletRequest request, @RequestBody Map<String, Long> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long sellerId = params.get("sellerId");
        Long productId = params.get("productId");
        
        Long sessionId = chatService.createOrGetSession(userId, sellerId, productId);
        
        Map<String, Long> result = new HashMap<>();
        result.put("sessionId", sessionId);
        return Result.success(result);
    }

    @PostMapping("/send")
    public Result<Void> sendMessage(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long sessionId = Long.valueOf(params.get("sessionId").toString());
        Long receiverId = Long.valueOf(params.get("receiverId").toString());
        Integer messageType = Integer.valueOf(params.get("messageType").toString());
        String content = (String) params.get("content");
        
        chatService.sendMessage(sessionId, userId, receiverId, messageType, content);
        return Result.success();
    }

    @GetMapping("/messages")
    public Result<List<ChatMessage>> getMessages(
            @RequestParam Long sessionId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        List<ChatMessage> messages = chatService.getMessages(sessionId, pageNum, pageSize);
        return Result.success(messages);
    }

    @GetMapping("/sessions")
    public Result<List<ChatSession>> getMySessions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<ChatSession> sessions = chatService.getMySessions(userId);
        return Result.success(sessions);
    }

    @PostMapping("/read")
    public Result<Void> markAsRead(HttpServletRequest request, @RequestBody Map<String, Long> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long sessionId = params.get("sessionId");
        chatService.markAsRead(sessionId, userId);
        return Result.success();
    }

    @GetMapping("/unread")
    public Result<Map<String, Integer>> getUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer unreadCount = chatService.getUnreadCount(userId);
        
        Map<String, Integer> result = new HashMap<>();
        result.put("unreadCount", unreadCount);
        return Result.success(result);
    }

    /**
     * 初始化客服会话
     */
    @PostMapping("/customer/init")
    public Result<Map<String, Object>> initCustomerService(HttpServletRequest request, 
            @RequestBody(required = false) Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 获取商品ID（可选）
        Long productId = null;
        if (params != null && params.get("productId") != null) {
            if (params.get("productId") instanceof Number) {
                productId = ((Number) params.get("productId")).longValue();
            }
        }
        
        // 获取或创建客服会话（客服ID固定为 999999）
        Long CUSTOMER_SERVICE_ID = 999999L;
        Long sessionId = chatService.createOrGetSession(userId, CUSTOMER_SERVICE_ID, productId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", sessionId);
        result.put("serviceId", CUSTOMER_SERVICE_ID);
        return Result.success(result);
    }

    /**
     * 获取所有客服会话（管理员用）
     */
    @GetMapping("/customer/sessions")
    public Result<List<Map<String, Object>>> getCustomerSessions() {
        List<Map<String, Object>> sessions = chatService.getCustomerSessions();
        return Result.success(sessions);
    }

    /**
     * 管理员标记会话已读（清零买家未读数）
     */
    @PostMapping("/customer/mark-read")
    public Result<Void> markCustomerSessionRead(@RequestBody Map<String, Long> params) {
        Long sessionId = params.get("sessionId");
        chatService.markCustomerSessionRead(sessionId);
        return Result.success();
    }
}
