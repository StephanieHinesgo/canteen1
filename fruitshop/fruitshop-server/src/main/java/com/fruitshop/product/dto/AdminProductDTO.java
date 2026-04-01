package com.fruitshop.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AdminProductDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Boolean status;       // true=上架, false=下架
    private Long categoryId;
    private String coverUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AdminProductDTO(Long id,
                           String name,
                           String description,
                           BigDecimal price,
                           Boolean status,
                           Long categoryId,
                           String coverUrl,
                           LocalDateTime createdAt,
                           LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.status = status;
        this.categoryId = categoryId;
        this.coverUrl = coverUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Boolean getStatus() {
        return status;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}