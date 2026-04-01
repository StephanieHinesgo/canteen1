package com.fruitshop.product.dto;

import java.math.BigDecimal;

public class AdminProductRequest {

    private Long categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private Boolean status;
    private String coverUrl;

    public Long getCategoryId() {
        return categoryId;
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

    public String getCoverUrl() {
        return coverUrl;
    }
}