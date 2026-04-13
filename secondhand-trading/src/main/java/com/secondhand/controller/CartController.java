package com.secondhand.controller;

import com.secondhand.common.Result;
import com.secondhand.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public Result<Void> addToCart(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(params.get("productId").toString());
        Long specId = params.get("specId") != null ? Long.valueOf(params.get("specId").toString()) : null;
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        
        cartService.addToCart(userId, productId, specId, quantity);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateCart(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long cartId = Long.valueOf(params.get("cartId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        
        cartService.updateCartQuantity(cartId, quantity);
        return Result.success();
    }

    @PostMapping("/check")
    public Result<Void> updateChecked(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long cartId = Long.valueOf(params.get("cartId").toString());
        Integer checked = Integer.valueOf(params.get("checked").toString());
        
        cartService.updateCartChecked(cartId, checked);
        return Result.success();
    }

    @PostMapping("/delete/{cartId}")
    public Result<Void> deleteCart(@PathVariable Long cartId) {
        cartService.deleteCart(cartId);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getCartList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Map<String, Object>> cartList = cartService.getCartList(userId);
        return Result.success(cartList);
    }

    @GetMapping("/checked")
    public Result<Map<String, Object>> getCheckedItems(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> checkedItems = cartService.getCheckedCartItems(userId);
        return Result.success(checkedItems);
    }
}
