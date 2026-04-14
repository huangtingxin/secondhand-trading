-- 商城商品表
CREATE TABLE IF NOT EXISTS `mall_product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `description` TEXT COMMENT '商品描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    `images` VARCHAR(2000) COMMENT '商品图片，多个用逗号分隔',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-下架 1-上架',
    `stock` INT DEFAULT 0 COMMENT '库存数量',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶 0-否 1-是',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `sales_count` INT DEFAULT 0 COMMENT '销量',
    `category_id` BIGINT COMMENT '分类ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商城商品表';

-- 插入测试数据
INSERT INTO `mall_product` (`name`, `description`, `price`, `images`, `status`, `stock`, `view_count`, `sales_count`) VALUES
('iPhone 15 Pro', '全新未拆封 iPhone 15 Pro 256GB 钛金属色', 7999.00, '/uploads/iphone15.jpg', 1, 50, 100, 10),
('小米手环8', '全新小米手环8 NFC版 黑色', 299.00, '/uploads/miband8.jpg', 1, 200, 50, 25),
('AirPods Pro 2', 'Apple AirPods Pro 第二代 带充电盒', 1799.00, '/uploads/airpods.jpg', 1, 80, 80, 15);
