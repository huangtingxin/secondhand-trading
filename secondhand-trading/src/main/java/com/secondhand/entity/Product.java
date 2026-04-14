package com.secondhand.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
    
    // 分类ID（商城商品必填）
    private Long categoryId;

    private Integer isTop;

    private Integer viewCount;

    private Integer wantCount;
    
    // 库存（商城商品必填）
    private Integer stock;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    // 以下为扩展字段，不映射数据库表
    @TableField(exist = false)
    private Boolean hasSpecs = false;

    @TableField(exist = false)
    private BigDecimal minSpecPrice;

    @TableField(exist = false)
    private List<ProductSpec> specList;
    
    @TableField(exist = false)
    private String categoryName;
}
