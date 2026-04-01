package com.fruitshop.review.repository;

import com.fruitshop.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long>, JpaSpecificationExecutor<Review> {

    Optional<Review> findByOrderItemId(Long orderItemId);

    List<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Long productId, Integer status);
}