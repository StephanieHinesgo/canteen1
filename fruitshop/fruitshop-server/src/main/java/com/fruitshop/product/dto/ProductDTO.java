package com.fruitshop.product.dto;

import java.math.BigDecimal;

public class ProductDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String coverUrl;

    public ProductDTO() {}

    public ProductDTO(Long id, String name, String description, BigDecimal price, String coverUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.coverUrl = coverUrl;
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

    public String getCoverUrl() {
        return coverUrl;
    }
}