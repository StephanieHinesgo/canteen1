package com.fruitshop.review.service;

import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.repository.ProductRepository;
import com.fruitshop.review.dto.AdminReviewDTO;
import com.fruitshop.review.entity.Review;
import com.fruitshop.review.repository.ReviewRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    public AdminReviewService(ReviewRepository reviewRepository,
                              ProductRepository productRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    /**
     * 分页查询评论，支持按商品ID、用户ID、评分、状态筛选
     */
    public Page<AdminReviewDTO> pageReviews(Integer page,
                                            Integer size,
                                            Long productId,
                                            Long userId,
                                            Integer rating,
                                            Integer status) {
        if (page == null || page < 0) {
            page = 0;
        }
        if (size == null || size <= 0 || size > 100) {
            size = 10;
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<Review> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (productId != null) {
                predicates.add(cb.equal(root.get("productId"), productId));
            }
            if (userId != null) {
                predicates.add(cb.equal(root.get("userId"), userId));
            }
            if (rating != null) {
                predicates.add(cb.equal(root.get("rating"), rating));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Review> pageData = reviewRepository.findAll(spec, pageable);

        // 映射为 DTO（简单起见，这里按条查商品名；如果将来量很大可以优化为批量查询）
        return pageData.map(r -> {
            String productName = null;
            Product p = productRepository.findById(r.getProductId()).orElse(null);
            if (p != null) {
                productName = p.getName();
            }
            return new AdminReviewDTO(
                    r.getId(),
                    r.getProductId(),
                    productName,
                    r.getUserId(),
                    r.getRating(),
                    r.getContent(),
                    r.getStatus(),
                    r.getCreatedAt()
            );
        });
    }

    /**
     * 修改评论状态：0 正常，1 隐藏
     */
    @Transactional
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不合法");
        }
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new BusinessException("评价不存在"));
        review.setStatus(status);
        reviewRepository.save(review);
    }
}