package com.fruitshop.order.repository;

import com.fruitshop.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    // 新增：按状态分页查询
    Page<Order> findByStatus(Integer status, Pageable pageable);
}
