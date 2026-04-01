package com.fruitshop.product.repository;

import com.fruitshop.product.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByStatusTrueOrderBySortOrderAscIdAsc();
    // ====== 新增：管理端需要的方法 ======

    List<Category> findAllByOrderBySortOrderAscIdAsc();

    boolean existsByParentId(Long parentId);
}
