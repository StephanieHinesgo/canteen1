package com.fruitshop.review.dto;

import java.time.LocalDateTime;

public class ReviewDTO {

    private Long id;
    private Long userId;
    private Long productId;
    private Integer rating;
    private String content;
    private LocalDateTime createdAt;

    public ReviewDTO(Long id,
                     Long userId,
                     Long productId,
                     Integer rating,
                     String content,
                     LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.rating = rating;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getProductId() {
        return productId;
    }

    public Integer getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}