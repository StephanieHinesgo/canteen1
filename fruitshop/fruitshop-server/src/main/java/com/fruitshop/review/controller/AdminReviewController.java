package com.fruitshop.review.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.review.dto.AdminReviewDTO;
import com.fruitshop.review.service.AdminReviewService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reviews")
public class AdminReviewController {

    private final AdminReviewService adminReviewService;

    public AdminReviewController(AdminReviewService adminReviewService) {
        this.adminReviewService = adminReviewService;
    }

    /**
     * 评论分页列表
     * 示例：
     * GET /api/admin/reviews?page=0&size=10&productId=3&userId=5&rating=5&status=0
     */
    @GetMapping
    public ApiResponse<Page<AdminReviewDTO>> page(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "productId", required = false) Long productId,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "rating", required = false) Integer rating,
            @RequestParam(value = "status", required = false) Integer status
    ) {
        return ApiResponse.success(
                adminReviewService.pageReviews(page, size, productId, userId, rating, status)
        );
    }

    /**
     * 修改评论状态：0 正常，1 隐藏
     * 示例：
     * PUT /api/admin/reviews/10/status?status=1  -> 隐藏
     * PUT /api/admin/reviews/10/status?status=0  -> 恢复
     */
    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") Integer status
    ) {
        adminReviewService.updateStatus(id, status);
        return ApiResponse.success(null);
    }
}