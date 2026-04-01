package com.fruitshop.product.repository;

import com.fruitshop.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 查所有上架商品（不分页）
     */
    java.util.List<Product> findByStatusTrue();

    /**
     * 旧的：单分类 + 关键字分页
     * (status = true) AND categoryId = ? AND (name LIKE ? OR description LIKE ?)
     */
    Page<Product> findByStatusTrueAndCategoryIdAndNameContainingIgnoreCaseOrStatusTrueAndCategoryIdAndDescriptionContainingIgnoreCase(
            Long categoryId1, String nameKeyword,
            Long categoryId2, String descKeyword,
            Pageable pageable
    );

    /**
     * 新增：多分类 IN 查询 + 关键字分页
     * (status = true) AND categoryId IN (?) AND (name LIKE ? OR description LIKE ?)
     */
    Page<Product> findByStatusTrueAndCategoryIdInAndNameContainingIgnoreCaseOrStatusTrueAndCategoryIdInAndDescriptionContainingIgnoreCase(
            Collection<Long> categoryIds1, String nameKeyword,
            Collection<Long> categoryIds2, String descKeyword,
            Pageable pageable
    );

    // ====== 管理端分页查询 ======

    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<Product> findByStatusAndNameContainingIgnoreCase(Boolean status, String keyword, Pageable pageable);

}