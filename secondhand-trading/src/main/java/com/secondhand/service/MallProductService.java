package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.MallProduct;
import com.secondhand.mapper.MallProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MallProductService {

    @Autowired
    private MallProductMapper mallProductMapper;

    public void addProduct(MallProduct product) {
        product.setStatus(1);
        product.setViewCount(0);
        product.setSalesCount(0);
        product.setIsTop(0);
        mallProductMapper.insert(product);
    }

    public void updateProduct(MallProduct product) {
        mallProductMapper.updateById(product);
    }

    public void deleteProduct(Long id) {
        mallProductMapper.deleteById(id);
    }

    public MallProduct getProductDetail(Long id) {
        MallProduct product = mallProductMapper.selectById(id);
        if (product != null) {
            product.setViewCount(product.getViewCount() + 1);
            mallProductMapper.updateById(product);
        }
        return product;
    }

    public Page<MallProduct> getProductList(Integer pageNum, Integer pageSize, Integer status) {
        Page<MallProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MallProduct> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(MallProduct::getStatus, status);
        } else {
            wrapper.eq(MallProduct::getStatus, 1);
        }
        
        wrapper.orderByDesc(MallProduct::getIsTop)
               .orderByDesc(MallProduct::getCreateTime);
        
        return mallProductMapper.selectPage(page, wrapper);
    }

    public Page<MallProduct> adminGetProducts(Integer pageNum, Integer pageSize) {
        Page<MallProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MallProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(MallProduct::getCreateTime);
        return mallProductMapper.selectPage(page, wrapper);
    }

    public void toggleStatus(Long id, Integer status) {
        MallProduct product = mallProductMapper.selectById(id);
        if (product != null) {
            product.setStatus(status);
            mallProductMapper.updateById(product);
        }
    }

    public void setTop(Long id, Integer isTop) {
        MallProduct product = mallProductMapper.selectById(id);
        if (product != null) {
            product.setIsTop(isTop);
            mallProductMapper.updateById(product);
        }
    }

    public Page<MallProduct> searchProducts(String keyword, Integer pageNum, Integer pageSize) {
        Page<MallProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MallProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallProduct::getStatus, 1);
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(MallProduct::getName, keyword)
                             .or()
                             .like(MallProduct::getDescription, keyword));
        }
        
        wrapper.orderByDesc(MallProduct::getIsTop)
               .orderByDesc(MallProduct::getCreateTime);
        
        return mallProductMapper.selectPage(page, wrapper);
    }
}
