package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.secondhand.entity.Collection;
import com.secondhand.entity.Product;
import com.secondhand.mapper.CollectionMapper;
import com.secondhand.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private ProductMapper productMapper;

    public void addCollection(Long userId, Long productId) {
        // 检查是否已收藏
        Collection exist = collectionMapper.selectOne(new LambdaQueryWrapper<Collection>()
                .eq(Collection::getUserId, userId)
                .eq(Collection::getProductId, productId));
        
        if (exist == null) {
            Collection collection = new Collection();
            collection.setUserId(userId);
            collection.setProductId(productId);
            collectionMapper.insert(collection);
        }
    }

    public void cancelCollection(Long userId, Long productId) {
        Collection collection = collectionMapper.selectOne(new LambdaQueryWrapper<Collection>()
                .eq(Collection::getUserId, userId)
                .eq(Collection::getProductId, productId));
        
        if (collection != null) {
            collectionMapper.deleteById(collection.getId());
        }
    }

    public Boolean isCollected(Long userId, Long productId) {
        Collection collection = collectionMapper.selectOne(new LambdaQueryWrapper<Collection>()
                .eq(Collection::getUserId, userId)
                .eq(Collection::getProductId, productId));
        return collection != null;
    }

    public List<Product> getMyCollections(Long userId) {
        // 查询用户的收藏记录
        List<Collection> collections = collectionMapper.selectList(new LambdaQueryWrapper<Collection>()
                .eq(Collection::getUserId, userId)
                .orderByDesc(Collection::getCreateTime));
        
        // 获取商品ID列表
        List<Long> productIds = collections.stream()
                .map(Collection::getProductId)
                .collect(Collectors.toList());
        
        // 查询商品详情
        if (productIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Product> products = productMapper.selectBatchIds(productIds);
        
        // 处理图片URL
        products.forEach(product -> {
            product.setImageUrl(extractFirstImage(product.getImages()));
        });
        
        return products;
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
