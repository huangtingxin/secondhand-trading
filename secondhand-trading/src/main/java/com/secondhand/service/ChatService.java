package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.secondhand.entity.ChatMessage;
import com.secondhand.entity.ChatSession;
import com.secondhand.entity.User;
import com.secondhand.mapper.ChatMessageMapper;
import com.secondhand.mapper.ChatSessionMapper;
import com.secondhand.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private UserMapper userMapper;

    public Long createOrGetSession(Long buyerId, Long sellerId, Long productId) {
        // 查找是否已存在会话
        ChatSession session = chatSessionMapper.selectOne(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getBuyerId, buyerId)
                .eq(ChatSession::getSellerId, sellerId)
                .eq(ChatSession::getProductId, productId));

        if (session != null) {
            return session.getId();
        }

        // 创建新会话
        session = new ChatSession();
        session.setBuyerId(buyerId);
        session.setSellerId(sellerId);
        session.setProductId(productId);
        session.setBuyerUnread(0);
        session.setSellerUnread(0);
        chatSessionMapper.insert(session);

        return session.getId();
    }

    public void sendMessage(Long sessionId, Long senderId, Long receiverId, 
                           Integer messageType, String content) {
        // 保存消息
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setMessageType(messageType);
        message.setContent(content);
        message.setIsRead(0);

        // 处理商品卡片消息（messageType = 3）
        if (messageType == 3 && content != null) {
            try {
                // content 是 JSON 格式的商品信息
                com.alibaba.fastjson2.JSONObject productInfo = 
                    com.alibaba.fastjson2.JSON.parseObject(content);
                if (productInfo != null) {
                    if (productInfo.get("id") != null) {
                        message.setProductId(productInfo.getLong("id"));
                    }
                    message.setProductName(productInfo.getString("name"));
                    message.setProductImage(productInfo.getString("image"));
                    if (productInfo.get("price") != null) {
                        message.setProductPrice(new java.math.BigDecimal(productInfo.get("price").toString()));
                    }
                }
            } catch (Exception e) {
                // 解析失败，忽略
            }
        }

        chatMessageMapper.insert(message);

        // 更新会话的最后消息和未读数
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session != null) {
            session.setLastMessage(content);
            session.setLastMessageTime(LocalDateTime.now());
            
            // 增加接收方的未读数
            if (receiverId.equals(session.getBuyerId())) {
                session.setBuyerUnread(session.getBuyerUnread() + 1);
            } else {
                session.setSellerUnread(session.getSellerUnread() + 1);
            }
            
            chatSessionMapper.updateById(session);
        }
    }

    public List<ChatMessage> getMessages(Long sessionId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
               .orderByDesc(ChatMessage::getCreateTime)
               .last("LIMIT " + offset + ", " + pageSize);
        
        List<ChatMessage> messages = chatMessageMapper.selectList(wrapper);
        // 反转列表，使最早的消息在前面
        java.util.Collections.reverse(messages);
        
        // 查询每个发送者的用户信息
        for (ChatMessage message : messages) {
            User sender = userMapper.selectById(message.getSenderId());
            if (sender != null) {
                message.setSenderNickname(sender.getNickname());
                message.setSenderAvatar(sender.getAvatar());
            }
        }
        
        return messages;
    }

    public List<ChatSession> getMySessions(Long userId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(ChatSession::getBuyerId, userId)
                         .or()
                         .eq(ChatSession::getSellerId, userId))
               .orderByDesc(ChatSession::getLastMessageTime);
        
        return chatSessionMapper.selectList(wrapper);
    }

    public void markAsRead(Long sessionId, Long userId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session != null) {
            if (userId.equals(session.getBuyerId())) {
                session.setBuyerUnread(0);
            } else {
                session.setSellerUnread(0);
            }
            chatSessionMapper.updateById(session);

            // 标记该会话中该用户的所有消息为已读
            LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ChatMessage::getSessionId, sessionId)
                   .eq(ChatMessage::getReceiverId, userId)
                   .eq(ChatMessage::getIsRead, 0);
            
            List<ChatMessage> messages = chatMessageMapper.selectList(wrapper);
            for (ChatMessage message : messages) {
                message.setIsRead(1);
                chatMessageMapper.updateById(message);
            }
        }
    }

    public Integer getUnreadCount(Long userId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(ChatSession::getBuyerId, userId)
                         .or()
                         .eq(ChatSession::getSellerId, userId));
        
        List<ChatSession> sessions = chatSessionMapper.selectList(wrapper);
        
        int totalUnread = 0;
        for (ChatSession session : sessions) {
            if (userId.equals(session.getBuyerId())) {
                totalUnread += session.getBuyerUnread();
            } else {
                totalUnread += session.getSellerUnread();
            }
        }
        
        return totalUnread;
    }

    /**
     * 获取所有客服会话（管理员用）
     */
    public List<Map<String, Object>> getCustomerSessions() {
        Long CUSTOMER_SERVICE_ID = 999999L;
        
        // 查询所有与客服的会话
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getSellerId, CUSTOMER_SERVICE_ID)
               .orderByDesc(ChatSession::getLastMessageTime);
        
        List<ChatSession> sessions = chatSessionMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (ChatSession session : sessions) {
            Map<String, Object> item = new java.util.HashMap<>();
            item.put("id", session.getId());
            item.put("userId", session.getBuyerId());
            item.put("unreadCount", session.getBuyerUnread());
            item.put("lastMessage", session.getLastMessage());
            item.put("lastMessageTime", session.getLastMessageTime());
            
            // 获取用户信息
            User user = userMapper.selectById(session.getBuyerId());
            if (user != null) {
                item.put("userNickname", user.getNickname());
                item.put("userAvatar", user.getAvatar());
            }
            
            result.add(item);
        }
        
        return result;
    }

    /**
     * 管理员标记会话已读（清零买家未读数）
     */
    public void markCustomerSessionRead(Long sessionId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session != null) {
            session.setBuyerUnread(0);
            chatSessionMapper.updateById(session);
        }
    }
}
