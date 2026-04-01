package com.fruitshop.product.dto;

import java.math.BigDecimal;

public class AdminSkuDTO {

    private Long id;
    private Long productId;
    private String skuName;
    private BigDecimal price;
    private Integer stock;
    private Boolean status;
    private Integer sortOrder;

    public AdminSkuDTO(Long id,
                       Long productId,
                       String skuName,
                       BigDecimal price,
                       Integer stock,
                       Boolean status,
                       Integer sortOrder) {
        this.id = id;
        this.productId = productId;
        this.skuName = skuName;
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.sortOrder = sortOrder;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getSkuName() {
        return skuName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getStock() {
        return stock;
    }

    public Boolean getStatus() {
        return status;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }
}