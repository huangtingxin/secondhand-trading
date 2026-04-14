-- 品类表（支持两级）
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '品类ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID，0表示顶级',
    `name` VARCHAR(50) NOT NULL COMMENT '品类名称',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品类表';

-- 初始化一些示例数据
INSERT INTO `category` (`id`, `parent_id`, `name`, `sort_order`, `status`) VALUES
(1, 0, '酒水', 1, 1),
(2, 1, '红酒', 1, 1),
(3, 1, '白酒', 2, 1),
(4, 1, '啤酒', 3, 1),
(5, 0, '食品', 2, 1),
(6, 5, '零食', 1, 1),
(7, 5, '饮料', 2, 1),
(8, 0, '数码', 3, 1),
(9, 8, '手机', 1, 1),
(10, 8, '电脑', 2, 1);
