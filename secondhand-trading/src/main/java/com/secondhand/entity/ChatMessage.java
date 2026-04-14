package com.secondhand.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("chat_message")
public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    private Long senderId;

    private Long receiverId;

    private Integer messageType;

    private String content;

    private Integer isRead;

    // 商品卡片相关字段（用于 messageType = 3）
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal productPrice;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    // 非数据库字段，用于返回发送者信息
    @TableField(exist = false)
    private String senderNickname;

    @TableField(exist = false)
    private String senderAvatar;
}
