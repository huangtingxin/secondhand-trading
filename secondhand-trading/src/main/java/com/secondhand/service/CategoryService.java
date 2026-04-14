package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.secondhand.entity.Category;
import com.secondhand.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 获取所有启用的品类，构建树形结构
     */
    public List<Category> getCategoryTree() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1)
               .orderByAsc(Category::getSortOrder);
        List<Category> allCategories = categoryMapper.selectList(wrapper);
        
        // 按parentId分组
        List<Category> rootCategories = allCategories.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());
        
        // 构建树形结构
        for (Category root : rootCategories) {
            List<Category> children = allCategories.stream()
                    .filter(c -> c.getParentId() != null && c.getParentId().equals(root.getId()))
                    .collect(Collectors.toList());
            root.setChildren(children);
        }
        
        return rootCategories;
    }

    /**
     * 获取所有品类（不分组）
     */
    public List<Category> getAllCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSortOrder);
        return categoryMapper.selectList(wrapper);
    }

    /**
     * 添加品类
     */
    public void addCategory(Category category) {
        categoryMapper.insert(category);
    }

    /**
     * 更新品类
     */
    public void updateCategory(Category category) {
        categoryMapper.updateById(category);
    }

    /**
     * 删除品类
     */
    public void deleteCategory(Long id) {
        // 先删除子类
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getParentId, id);
        categoryMapper.delete(wrapper);
        // 再删除自己
        categoryMapper.deleteById(id);
    }

    /**
     * 切换状态
     */
    public void toggleStatus(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category != null) {
            category.setStatus(category.getStatus() == 1 ? 0 : 1);
            categoryMapper.updateById(category);
        }
    }
}
