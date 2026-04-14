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
}
