-- 为product表添加type字段（商品类型：0-闲置二手，1-商城）
ALTER TABLE `product` ADD COLUMN `type` TINYINT DEFAULT 0 COMMENT '商品类型 0-闲置二手(用户发布) 1-商城(管理员上架)' AFTER `status`;

-- 更新已有数据为闲置二手类型
UPDATE `product` SET `type` = 0 WHERE `type` IS NULL;
