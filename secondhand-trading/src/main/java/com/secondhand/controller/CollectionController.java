package com.secondhand.controller;

import com.secondhand.common.Result;
import com.secondhand.entity.Product;
import com.secondhand.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collection")
public class CollectionController {

    @Autowired
    private CollectionService collectionService;

    @PostMapping("/add")
    public Result<Void> addCollection(HttpServletRequest request, @RequestBody Map<String, Long> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = params.get("productId");
        collectionService.addCollection(userId, productId);
        return Result.success();
    }

    @PostMapping("/cancel")
    public Result<Void> cancelCollection(HttpServletRequest request, @RequestBody Map<String, Long> params) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = params.get("productId");
        collectionService.cancelCollection(userId, productId);
        return Result.success();
    }

    @GetMapping("/check")
    public Result<Map<String, Boolean>> checkCollection(HttpServletRequest request, @RequestParam Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        Boolean isCollected = collectionService.isCollected(userId, productId);
        
        Map<String, Boolean> result = new HashMap<>();
        result.put("isCollected", isCollected);
        return Result.success(result);
    }

    @GetMapping("/my")
    public Result<List<Product>> getMyCollections(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Product> products = collectionService.getMyCollections(userId);
        return Result.success(products);
    }
}
