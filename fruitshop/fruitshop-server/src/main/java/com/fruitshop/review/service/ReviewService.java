package com.fruitshop.review.service;

import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.common.util.SecurityUtil;
import com.fruitshop.order.entity.Order;
import com.fruitshop.order.entity.OrderItem;
import com.fruitshop.order.repository.OrderItemRepository;
import com.fruitshop.order.repository.OrderRepository;
import com.fruitshop.review.dto.ReviewCreateRequest;
import com.fruitshop.review.dto.ReviewDTO;
import com.fruitshop.review.entity.Review;
import com.fruitshop.review.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         OrderRepository orderRepository,
                         OrderItemRepository orderItemRepository) {
        this.reviewRepository = reviewRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    private Long requireCurrentUserId() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        return userId;
    }

    /**
     * 用户提交评价
     */
    @Transactional
    public void createReview(ReviewCreateRequest req) {
        Long userId = requireCurrentUserId();

        if (req.getRating() == null || req.getRating() < 1 || req.getRating() > 5) {
            throw new BusinessException("评分必须是 1~5 星");
        }
        if (req.getOrderId() == null || req.getOrderItemId() == null || req.getProductId() == null) {
            throw new BusinessException("参数不完整");
        }

        Order order = orderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("不能评价他人的订单");
        }
        if (order.getStatus() != 3) { // 已完成
            throw new BusinessException("订单未完成，暂不能评价");
        }

        OrderItem orderItem = orderItemRepository.findById(req.getOrderItemId())
                .orElseThrow(() -> new BusinessException("订单明细不存在"));
        if (!orderItem.getOrderId().equals(order.getId())) {
            throw new BusinessException("订单明细不属于该订单");
        }
        if (!orderItem.getProductId().equals(req.getProductId())) {
            throw new BusinessException("商品信息不匹配");
        }

        // 检查是否已评价
        reviewRepository.findByOrderItemId(req.getOrderItemId())
                .ifPresent(r -> {
                    throw new BusinessException("该商品已评价");
                });

        Review review = new Review();
        review.setUserId(userId);
        review.setOrderItemId(orderItem.getId());
        review.setProductId(orderItem.getProductId());
        review.setRating(req.getRating());
        review.setContent(req.getContent());
        review.setImagesJson(null);  // 暂不处理图片
        review.setStatus(0);         // 0=正常

        reviewRepository.save(review);
    }

    /**
     * 查询某商品的评价列表（只返回正常的）
     */
    public List<ReviewDTO> listReviewsByProduct(Long productId) {
        List<Review> list = reviewRepository.findByProductIdAndStatusOrderByCreatedAtDesc(productId, 0);
        return list.stream()
                .map(r -> new ReviewDTO(
                        r.getId(),
                        r.getUserId(),
                        r.getProductId(),
                        r.getRating(),
                        r.getContent(),
                        r.getCreatedAt()
                ))
                .toList();
    }
}