package com.fruitshop.review.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.review.dto.ReviewCreateRequest;
import com.fruitshop.review.dto.ReviewDTO;
import com.fruitshop.review.service.ReviewService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * 用户提交评价
     */
    @PostMapping
    public ApiResponse<Void> create(@RequestBody ReviewCreateRequest req) {
        reviewService.createReview(req);
        return ApiResponse.success(null);
    }

    /**
     * 某商品的评价列表
     */
    @GetMapping("/product/{productId}")
    public ApiResponse<List<ReviewDTO>> listByProduct(@PathVariable("productId") Long productId) {
        return ApiResponse.success(reviewService.listReviewsByProduct(productId));
    }
}