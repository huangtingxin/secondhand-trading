package com.secondhand.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 数据库自动迁移配置
 * 在应用启动时自动执行数据库结构更新
 */
@Slf4j
@Component
public class DatabaseMigration implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) {
        log.info("开始执行数据库迁移...");
        try {
            modifyOpenidFieldToNullable();
            addProductTypeField();
            addUserRoleField();
            addServiceCategoryField();
            createAdminUser();
            log.info("数据库迁移完成");
        } catch (Exception e) {
            log.error("数据库迁移失败", e);
        }
    }

    /**
     * 修改user表的openid字段为可空
     */
    private void modifyOpenidFieldToNullable() {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            // 检查openid字段是否允许NULL
            boolean isOpenidNullable = false;
            try (ResultSet rs = metaData.getColumns(null, null, "user", "openid")) {
                if (rs.next()) {
                    String isNullable = rs.getString("IS_NULLABLE");
                    isOpenidNullable = "YES".equalsIgnoreCase(isNullable);
                }
            }

            if (!isOpenidNullable) {
                log.info("修改user.openid字段为可空...");
                try (Statement stmt = conn.createStatement()) {
                    // 直接修改字段为可空（MySQL会自动处理已有数据）
                    stmt.execute("ALTER TABLE `user` MODIFY COLUMN `openid` VARCHAR(128) DEFAULT NULL COMMENT '微信openid'");
                    log.info("user.openid字段修改成功");
                }
            } else {
                log.info("user.openid字段已为可空，跳过");
            }
        } catch (Exception e) {
            log.error("修改user.openid字段失败", e);
        }
    }

    /**
     * 为product表添加type字段
     */
    private void addProductTypeField() {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            // 检查type字段是否已存在
            boolean typeFieldExists = false;
            try (ResultSet rs = metaData.getColumns(null, null, "product", "type")) {
                if (rs.next()) {
                    typeFieldExists = true;
                }
            }

            if (!typeFieldExists) {
                log.info("添加product.type字段...");
                try (Statement stmt = conn.createStatement()) {
                    // 添加type字段
                    stmt.execute("ALTER TABLE `product` ADD COLUMN `type` TINYINT DEFAULT 0 COMMENT '商品类型 0-闲置二手(用户发布) 1-商城(管理员上架)' AFTER `status`");
                    log.info("product.type字段添加成功");

                    // 更新已有数据
                    stmt.execute("UPDATE `product` SET `type` = 0 WHERE `type` IS NULL");
                    log.info("已有数据更新完成");
                }
            } else {
                log.info("product.type字段已存在，跳过");
            }
        } catch (Exception e) {
            log.error("添加product.type字段失败", e);
        }
    }

    /**
     * 为user表添加role字段
     */
    private void addUserRoleField() {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            // 检查role字段是否已存在
            boolean roleFieldExists = false;
            try (ResultSet rs = metaData.getColumns(null, null, "user", "role")) {
                if (rs.next()) {
                    roleFieldExists = true;
                }
            }

            if (!roleFieldExists) {
                log.info("添加user.role字段...");
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("ALTER TABLE `user` ADD COLUMN `role` TINYINT DEFAULT 0 COMMENT '用户角色 0-普通用户 1-管理员' AFTER `status`");
                    log.info("user.role字段添加成功");
                }
            } else {
                log.info("user.role字段已存在，跳过");
            }
        } catch (Exception e) {
            log.error("添加user.role字段失败", e);
        }
    }

    /**
     * 为service_item表添加category字段
     */
    private void addServiceCategoryField() {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            // 检查category字段是否已存在
            boolean categoryFieldExists = false;
            try (ResultSet rs = metaData.getColumns(null, null, "service_item", "category")) {
                if (rs.next()) {
                    categoryFieldExists = true;
                }
            }

            if (!categoryFieldExists) {
                log.info("添加service_item.category字段...");
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("ALTER TABLE `service_item` ADD COLUMN `category` VARCHAR(50) DEFAULT '便民' COMMENT '服务分类' AFTER `image`");
                    log.info("service_item.category字段添加成功");
                }
            } else {
                log.info("service_item.category字段已存在，跳过");
            }
        } catch (Exception e) {
            log.error("添加service_item.category字段失败", e);
        }
    }

    /**
     * 创建初始管理员用户
     */
    private void createAdminUser() {
        try (Connection conn = dataSource.getConnection()) {
            try (Statement stmt = conn.createStatement()) {
                // 检查是否已有管理员
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM `user` WHERE `role` = 1");
                if (rs.next() && rs.getInt(1) > 0) {
                    log.info("管理员用户已存在，跳过创建");
                } else {
                    // 创建管理员用户
                    stmt.execute("INSERT INTO `user` (`openid`, `phone`, `nickname`, `role`, `status`) " +
                               "VALUES ('admin_openid', '13900000000', '系统管理员', 1, 1)");
                    log.info("初始管理员用户创建成功");
                    log.info("管理员账号：13900000000");
                    log.info("管理员密码：admin123");
                }
            }
        } catch (Exception e) {
            log.error("创建管理员用户失败", e);
        }
    }
}
