package com.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.secondhand.common.Result;
import com.secondhand.entity.ProductSpec;
import com.secondhand.mapper.ProductSpecMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product/spec")
public class ProductSpecController {

    @Autowired
    private ProductSpecMapper productSpecMapper;

    /**
     * 添加商品规格
     */
    @PostMapping("/add")
    public Result<Long> addSpec(@RequestBody ProductSpec spec) {
        productSpecMapper.insert(spec);
        return Result.success(spec.getId());
    }

    /**
     * 更新商品规格
     */
    @PostMapping("/update")
    public Result<Void> updateSpec(@RequestBody ProductSpec spec) {
        productSpecMapper.updateById(spec);
        return Result.success();
    }

    /**
     * 删除商品规格
     */
    @PostMapping("/delete/{specId}")
    public Result<Void> deleteSpec(@PathVariable Long specId) {
        productSpecMapper.deleteById(specId);
        return Result.success();
    }

    /**
     * 根据商品ID获取规格列表
     */
    @GetMapping("/list/{productId}")
    public Result<List<ProductSpec>> getSpecList(@PathVariable Long productId) {
        List<ProductSpec> specs = productSpecMapper.selectList(
            new LambdaQueryWrapper<ProductSpec>()
                .eq(ProductSpec::getProductId, productId)
                .orderByAsc(ProductSpec::getSortOrder)
        );
        return Result.success(specs);
    }
}
