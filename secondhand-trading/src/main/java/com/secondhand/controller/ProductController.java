package com.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.Result;
import com.secondhand.entity.Product;
import com.secondhand.entity.ProductSpec;
import com.secondhand.entity.User;
import com.secondhand.mapper.ProductMapper;
import com.secondhand.mapper.ProductSpecMapper;
import com.secondhand.mapper.UserMapper;
import com.secondhand.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductSpecMapper productSpecMapper;

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/publish")
    public Result<Void> publishProduct(HttpServletRequest request, @RequestBody Product product) {
        Long userId = (Long) request.getAttribute("userId");

        // 检查用户发布状态（status=1才允许发布，status=0禁止发布）
        User user = userMapper.selectById(userId);
        if (user != null && user.getStatus() != null && user.getStatus() != 1) {
            return Result.error("您已被系统禁止发布商品");
        }

        product.setUserId(userId);
        productService.publishProduct(product);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateProduct(HttpServletRequest request, @RequestBody Product product) {
        Long userId = (Long) request.getAttribute("userId");
        Product existProduct = productService.getProductDetail(product.getId());
        
        if (existProduct == null || !existProduct.getUserId().equals(userId)) {
            return Result.error("无权操作");
        }
        
        productService.updateProduct(product);
        return Result.success();
    }

    @PostMapping("/offline/{productId}")
    public Result<Void> offlineProduct(HttpServletRequest request, @PathVariable Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        productService.offlineProduct(productId, userId);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<Page<Product>> getProductList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type) {
        Page<Product> page = productService.getProductList(pageNum, pageSize, status, type);
        return Result.success(page);
    }

    @GetMapping("/mall/list")
    public Result<Page<Product>> getMallProductList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId) {
        Page<Product> page = productService.getMallProductList(pageNum, pageSize, categoryId);
        return Result.success(page);
    }

    @GetMapping("/detail/{productId}")
    public Result<Product> getProductDetail(@PathVariable Long productId) {
        Product product = productService.getProductDetail(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    @GetMapping("/my")
    public Result<List<Product>> getMyProducts(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Product> products = productService.getUserProducts(userId);
        return Result.success(products);
    }

    @GetMapping("/search")
    public Result<Page<Product>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer type) {
        Page<Product> page = productService.searchProducts(keyword, pageNum, pageSize, type);
        return Result.success(page);
    }

    // 管理员接口
    @PostMapping("/admin/offline/{productId}")
    public Result<Void> adminOfflineProduct(@PathVariable Long productId) {
        productService.adminOfflineProduct(productId);
        return Result.success();
    }

    @PostMapping("/admin/top")
    public Result<Void> adminTopProduct(@RequestBody Product product) {
        productService.adminTopProduct(product.getId(), product.getIsTop());
        return Result.success();
    }

    @GetMapping("/admin/list")
    public Result<Page<Product>> adminGetProducts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer type) {
        Page<Product> page = productService.adminGetProducts(pageNum, pageSize, type);
        return Result.success(page);
    }

    /**
     * 管理员添加商品
     */
    @PostMapping("/admin/add")
    public Result<Long> adminAddProduct(@RequestBody Product product) {
        product.setUserId(0L); // 管理员添加的商品，userId设为0
        product.setStatus(1);
        product.setType(1);
        product.setViewCount(0);
        product.setWantCount(0);
        product.setIsTop(0);
        productMapper.insert(product);
        
        // 保存规格
        saveProductSpecs(product.getId(), product.getSpecList());
        
        return Result.success(product.getId());
    }

    /**
     * 管理员更新商品
     */
    @PostMapping("/admin/update")
    public Result<Void> adminUpdateProduct(@RequestBody Product product) {
        Product p = productMapper.selectById(product.getId());
        if (p != null) {
            p.setName(product.getName());
            p.setDescription(product.getDescription());
            p.setPrice(product.getPrice());
            p.setImages(product.getImages());
            p.setCategoryId(product.getCategoryId());
            p.setStock(product.getStock());
            productMapper.updateById(p);
            
            // 更新规格：先删除旧规格，再保存新规格
            saveProductSpecs(product.getId(), product.getSpecList());
        }
        return Result.success();
    }
    
    /**
     * 保存商品规格
     */
    private void saveProductSpecs(Long productId, List<ProductSpec> specs) {
        if (specs == null || specs.isEmpty()) {
            return;
        }
        // 先删除旧规格
        productSpecMapper.delete(new LambdaQueryWrapper<ProductSpec>().eq(ProductSpec::getProductId, productId));
        // 保存新规格
        for (ProductSpec spec : specs) {
            spec.setProductId(productId);
            productSpecMapper.insert(spec);
        }
    }

    /**
     * 管理员删除商品
     */
    @PostMapping("/admin/delete/{productId}")
    public Result<Void> adminDeleteProduct(@PathVariable Long productId) {
        // 先删除关联的规格
        productSpecMapper.delete(new LambdaQueryWrapper<ProductSpec>().eq(ProductSpec::getProductId, productId));
        productMapper.deleteById(productId);
        return Result.success();
    }

    /**
     * 管理员上架/下架商品
     */
    @PostMapping("/admin/toggle-status")
    public Result<Void> adminToggleStatus(@RequestBody Product product) {
        Product p = productMapper.selectById(product.getId());
        if (p != null) {
            p.setStatus(product.getStatus());
            productMapper.updateById(p);
        }
        return Result.success();
    }
}
