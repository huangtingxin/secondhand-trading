package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.Product;
import com.secondhand.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    public void publishProduct(Product product) {
        product.setStatus(1);
        product.setType(0); // 0-闲置二手(用户发布)
        product.setViewCount(0);
        product.setWantCount(0);
        product.setIsTop(0);
        productMapper.insert(product);
    }

    public void updateProduct(Product product) {
        productMapper.updateById(product);
    }

    public void offlineProduct(Long productId, Long userId) {
        Product product = productMapper.selectById(productId);
        if (product != null && product.getUserId().equals(userId)) {
            product.setStatus(0);
            productMapper.updateById(product);
        }
    }

    public Page<Product> getProductList(Integer pageNum, Integer pageSize, Integer status) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        } else {
            wrapper.eq(Product::getStatus, 1); // 默认只查询上架商品
        }
        
        // 只查询闲置二手商品(type=0)
        wrapper.eq(Product::getType, 0);
        
        // 置顶的排在前面，然后按创建时间倒序
        wrapper.orderByDesc(Product::getIsTop)
               .orderByDesc(Product::getCreateTime);
        
        Page<Product> result = productMapper.selectPage(page, wrapper);
        
        // 处理图片URL
        result.getRecords().forEach(product -> {
            product.setImageUrl(extractFirstImage(product.getImages()));
        });
        
        return result;
    }

    /**
     * 获取商城商品列表(管理员上架)
     */
    public Page<Product> getMallProductList(Integer pageNum, Integer pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getType, 1) // 商城商品
               .eq(Product::getStatus, 1); // 已上架
        wrapper.orderByDesc(Product::getIsTop)
               .orderByDesc(Product::getCreateTime);
        Page<Product> result = productMapper.selectPage(page, wrapper);
        
        // 处理图片URL
        result.getRecords().forEach(product -> {
            product.setImageUrl(extractFirstImage(product.getImages()));
        });
        
        return result;
    }

    public Product getProductDetail(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product != null) {
            // 增加浏览量
            product.setViewCount(product.getViewCount() + 1);
            productMapper.updateById(product);
            // 处理图片URL
            product.setImageUrl(extractFirstImage(product.getImages()));
        }
        return product;
    }

    public List<Product> getUserProducts(Long userId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getUserId, userId)
               .orderByDesc(Product::getCreateTime);
        return productMapper.selectList(wrapper);
    }

    public Page<Product> searchProducts(String keyword, Integer pageNum, Integer pageSize, Integer type) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        
        // 按类型筛选
        if (type != null) {
            wrapper.eq(Product::getType, type);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Product::getName, keyword)
                             .or()
                             .like(Product::getDescription, keyword));
        }
        
        wrapper.orderByDesc(Product::getIsTop)
               .orderByDesc(Product::getCreateTime);
        
        Page<Product> result = productMapper.selectPage(page, wrapper);
        
        // 处理图片URL
        result.getRecords().forEach(product -> {
            product.setImageUrl(extractFirstImage(product.getImages()));
        });
        
        return result;
    }

    public void adminOfflineProduct(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product != null) {
            product.setStatus(0);
            productMapper.updateById(product);
        }
    }

    public void adminTopProduct(Long productId, Integer isTop) {
        Product product = productMapper.selectById(productId);
        if (product != null) {
            product.setIsTop(isTop);
            productMapper.updateById(product);
        }
    }

    public Page<Product> adminGetProducts(Integer pageNum, Integer pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Product::getCreateTime);
        Page<Product> result = productMapper.selectPage(page, wrapper);
        
        // 处理图片URL
        result.getRecords().forEach(product -> {
            product.setImageUrl(extractFirstImage(product.getImages()));
        });
        
        return result;
    }

    /**
     * 提取第一张图片URL
     */
    private String extractFirstImage(String images) {
        if (images == null || images.isEmpty()) {
            return "";
        }
        
        try {
            // 尝试解析JSON数组
            if (images.startsWith("[")) {
                com.alibaba.fastjson2.JSONArray array = com.alibaba.fastjson2.JSON.parseArray(images);
                if (array != null && !array.isEmpty()) {
                    String firstImage = array.getString(0);
                    return firstImage != null ? firstImage : "";
                }
            }
            // 逗号分隔的字符串
            else if (images.contains(",")) {
                String[] parts = images.split(",");
                return parts[0].trim();
            }
            // 单张图片路径
            return images;
        } catch (Exception e) {
            return "";
        }
    }
}
