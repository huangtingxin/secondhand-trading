package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.secondhand.entity.Cart;
import com.secondhand.entity.Product;
import com.secondhand.entity.ProductSpec;
import com.secondhand.mapper.CartMapper;
import com.secondhand.mapper.ProductMapper;
import com.secondhand.mapper.ProductSpecMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductSpecMapper productSpecMapper;

    public void addToCart(Long userId, Long productId, Long specId, Integer quantity) {
        // 检查是否已存在
        Cart existCart = cartMapper.selectOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, productId)
                .eq(specId != null, Cart::getSpecId, specId));

        if (existCart != null) {
            // 更新数量
            existCart.setQuantity(existCart.getQuantity() + quantity);
            cartMapper.updateById(existCart);
        } else {
            // 新增
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setSpecId(specId);
            cart.setQuantity(quantity);
            cart.setChecked(1);
            cartMapper.insert(cart);
        }
    }

    public void updateCartQuantity(Long cartId, Integer quantity) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart != null) {
            cart.setQuantity(quantity);
            cartMapper.updateById(cart);
        }
    }

    public void updateCartChecked(Long cartId, Integer checked) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart != null) {
            cart.setChecked(checked);
            cartMapper.updateById(cart);
        }
    }

    public void deleteCart(Long cartId) {
        cartMapper.deleteById(cartId);
    }

    public List<Map<String, Object>> getCartList(Long userId) {
        List<Cart> carts = cartMapper.selectList(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Cart cart : carts) {
            Map<String, Object> item = new HashMap<>();
            item.put("cart", cart);

            // 获取商品信息
            Product product = productMapper.selectById(cart.getProductId());
            item.put("product", product);

            // 获取规格信息
            if (cart.getSpecId() != null) {
                ProductSpec spec = productSpecMapper.selectById(cart.getSpecId());
                item.put("spec", spec);
            }

            result.add(item);
        }

        return result;
    }

    public Map<String, Object> getCheckedCartItems(Long userId) {
        List<Cart> checkedCarts = cartMapper.selectList(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getChecked, 1));

        List<Long> cartIds = checkedCarts.stream().map(Cart::getId).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("cartIds", cartIds);
        result.put("carts", checkedCarts);

        return result;
    }

    public void clearCheckedCart(Long userId) {
        List<Cart> checkedCarts = cartMapper.selectList(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getChecked, 1));

        for (Cart cart : checkedCarts) {
            cartMapper.deleteById(cart.getId());
        }
    }
}
