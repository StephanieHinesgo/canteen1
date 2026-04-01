package com.fruitshop.cart.repository;

import com.fruitshop.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    //表示某个用户的所有购物车条目,“查看购物车”功能
    List<CartItem> findByUserId(Long userId);
    //查 单条购物车记录
    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);

    //按用户 + skuId 查（用于“同一规格累加数量”）
    Optional<CartItem> findByUserIdAndSkuId(Long userId, Long skuId);
}