package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.Result;
import com.secondhand.entity.MallProduct;
import com.secondhand.service.MallProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/mall-product")
public class MallProductController {

    @Autowired
    private MallProductService mallProductService;

    /**
     * 获取商城商品列表
     */
    @GetMapping("/list")
    public Result<Page<MallProduct>> getProductList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<MallProduct> page = mallProductService.getProductList(pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 获取商城商品详情
     */
    @GetMapping("/detail/{productId}")
    public Result<MallProduct> getProductDetail(@PathVariable Long productId) {
        MallProduct product = mallProductService.getProductDetail(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    /**
     * 搜索商城商品
     */
    @GetMapping("/search")
    public Result<Page<MallProduct>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<MallProduct> page = mallProductService.searchProducts(keyword, pageNum, pageSize);
        return Result.success(page);
    }

    // ==================== 管理员接口 ====================

    /**
     * 管理员获取商城商品列表
     */
    @GetMapping("/admin/list")
    public Result<Page<MallProduct>> adminGetProducts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<MallProduct> page = mallProductService.adminGetProducts(pageNum, pageSize);
        return Result.success(page);
    }

    // ==================== 闲置商品管理员接口 ====================

    @Autowired
    private com.secondhand.mapper.ProductMapper productMapper;

    /**
     * 管理员获取闲置商品列表
     */
    @GetMapping("/admin/idle/list")
    public Result<Page<com.secondhand.entity.Product>> adminGetIdleProducts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.secondhand.entity.Product> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.secondhand.entity.Product> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(com.secondhand.entity.Product::getType, 0); // 只查询闲置商品
        wrapper.orderByDesc(com.secondhand.entity.Product::getCreateTime);
        return Result.success(productMapper.selectPage(page, wrapper));
    }

    /**
     * 管理员上下架闲置商品
     */
    @PostMapping("/admin/idle/toggle-status")
    public Result<Void> adminToggleIdleStatus(@RequestBody com.secondhand.entity.Product product) {
        com.secondhand.entity.Product p = productMapper.selectById(product.getId());
        if (p != null) {
            p.setStatus(product.getStatus());
            productMapper.updateById(p);
        }
        return Result.success();
    }

    /**
     * 管理员删除闲置商品
     */
    @PostMapping("/admin/idle/delete/{productId}")
    public Result<Void> adminDeleteIdleProduct(@PathVariable Long productId) {
        productMapper.deleteById(productId);
        return Result.success();
    }

    /**
     * 管理员添加商城商品
     */
    @PostMapping("/admin/add")
    public Result<Long> adminAddProduct(@RequestBody MallProduct product) {
        mallProductService.addProduct(product);
        return Result.success(product.getId());
    }

    /**
     * 管理员更新商城商品
     */
    @PostMapping("/admin/update")
    public Result<Void> adminUpdateProduct(@RequestBody MallProduct product) {
        mallProductService.updateProduct(product);
        return Result.success();
    }

    /**
     * 管理员删除商城商品
     */
    @PostMapping("/admin/delete/{productId}")
    public Result<Void> adminDeleteProduct(@PathVariable Long productId) {
        mallProductService.deleteProduct(productId);
        return Result.success();
    }

    /**
     * 管理员上下架商城商品
     */
    @PostMapping("/admin/toggle-status")
    public Result<Void> adminToggleStatus(@RequestBody MallProduct product) {
        mallProductService.toggleStatus(product.getId(), product.getStatus());
        return Result.success();
    }

    /**
     * 管理员设置置顶
     */
    @PostMapping("/admin/top")
    public Result<Void> adminTopProduct(@RequestBody MallProduct product) {
        mallProductService.setTop(product.getId(), product.getIsTop());
        return Result.success();
    }
}
