package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.Product;
import com.secondhand.entity.ProductSpec;
import com.secondhand.mapper.ProductMapper;
import com.secondhand.mapper.ProductSpecMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductSpecMapper productSpecMapper;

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

    public Page<Product> getProductList(Integer pageNum, Integer pageSize, Integer status, Integer type) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        } else {
            wrapper.eq(Product::getStatus, 1); // 默认只查询上架商品
        }
        
        // 按类型筛选，type=0闲置商品，type=1商城商品
        if (type != null) {
            wrapper.eq(Product::getType, type);
        }
        
        // 置顶的排在前面，然后按创建时间倒序
        wrapper.orderByDesc(Product::getIsTop)
               .orderByDesc(Product::getCreateTime);
        
        return productMapper.selectPage(page, wrapper);
    }

    /**
     * 获取商城商品列表(管理员上架)
     */
    public Page<Product> getMallProductList(Integer pageNum, Integer pageSize, Long categoryId) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getType, 1) // 商城商品
               .eq(Product::getStatus, 1); // 已上架
        
        // 按品类筛选
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        
        wrapper.orderByDesc(Product::getIsTop)
               .orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(page, wrapper);
    }

    public Product getProductDetail(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product != null) {
            // 增加浏览量
            product.setViewCount(product.getViewCount() + 1);
            productMapper.updateById(product);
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
        
        return productMapper.selectPage(page, wrapper);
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

    public Page<Product> adminGetProducts(Integer pageNum, Integer pageSize, Integer type) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        // 按类型筛选，type=0闲置商品，type=1商城商品
        if (type != null) {
            wrapper.eq(Product::getType, type);
        }
        
        wrapper.orderByDesc(Product::getCreateTime);
        Page<Product> result = productMapper.selectPage(page, wrapper);
        
        // 查询每个商品的规格信息
        for (Product product : result.getRecords()) {
            fillSpecInfo(product);
        }
        
        return result;
    }
    
    /**
     * 填充商品规格信息
     */
    private void fillSpecInfo(Product product) {
        LambdaQueryWrapper<ProductSpec> specWrapper = new LambdaQueryWrapper<>();
        specWrapper.eq(ProductSpec::getProductId, product.getId())
                   .orderByAsc(ProductSpec::getSortOrder);
        List<ProductSpec> specs = productSpecMapper.selectList(specWrapper);
        
        if (specs != null && !specs.isEmpty()) {
            product.setHasSpecs(true);
            product.setSpecList(specs);
            // 计算最低规格价格
            BigDecimal minPrice = specs.stream()
                    .map(ProductSpec::getPrice)
                    .min(BigDecimal::compareTo)
                    .orElse(product.getPrice());
            product.setMinSpecPrice(minPrice);
        } else {
            product.setHasSpecs(false);
            product.setSpecList(null);
            product.setMinSpecPrice(null);
        }
    }
}
