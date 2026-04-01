package com.fruitshop.review.dto;

import java.time.LocalDateTime;

/**
 * 管理端评价列表 DTO
 */
public class AdminReviewDTO {

    private Long id;
    private Long productId;
    private String productName;   // 商品名称（方便后台查看）
    private Long userId;
    private Integer rating;
    private String content;
    private Integer status;       // 0=正常, 1=隐藏
    private LocalDateTime createdAt;

    public AdminReviewDTO(Long id,
                          Long productId,
                          String productName,
                          Long userId,
                          Integer rating,
                          String content,
                          Integer status,
                          LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.userId = userId;
        this.rating = rating;
        this.content = content;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Long getUserId() {
        return userId;
    }

    public Integer getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }

    public Integer getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}