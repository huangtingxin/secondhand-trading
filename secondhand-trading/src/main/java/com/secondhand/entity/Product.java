package com.secondhand.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;

    private String description;

    private BigDecimal price;

    private String images;

    // 第一张图片URL（用于列表展示）
    @TableField(exist = false)
    private String imageUrl;

    private Integer status;

    // 商品类型 0-闲置二手(用户发布) 1-商城(管理员上架)
    private Integer type;

    private Integer isTop;

    private Integer viewCount;

    private Integer wantCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
