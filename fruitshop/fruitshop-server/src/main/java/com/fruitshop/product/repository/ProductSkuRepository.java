package com.fruitshop.product.repository;

import com.fruitshop.product.entity.ProductSku;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductSkuRepository extends JpaRepository<ProductSku, Long> {

    // 前台用：只查 status = true 的
    List<ProductSku> findByProductIdAndStatusTrueOrderBySortOrderAscIdAsc(Long productId);

    // 管理端用：列出该商品所有 SKU（不按 status 过滤）
    List<ProductSku> findByProductIdOrderBySortOrderAscIdAsc(Long productId);
}