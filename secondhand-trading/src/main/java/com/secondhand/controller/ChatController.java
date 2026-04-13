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
}
