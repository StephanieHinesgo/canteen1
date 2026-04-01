package com.fruitshop.product.dto;

import java.math.BigDecimal;

public class AdminSkuRequest {

    private String skuName;
    private BigDecimal price;
    private Integer stock;
    private Boolean status;
    private Integer sortOrder;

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