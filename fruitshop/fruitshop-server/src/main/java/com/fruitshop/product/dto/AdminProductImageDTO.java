package com.fruitshop.product.dto;

public class AdminProductImageDTO {

    private Long id;
    private Long productId;
    private String url;
    private Integer sortOrder;

    public AdminProductImageDTO(Long id, Long productId, String url, Integer sortOrder) {
        this.id = id;
        this.productId = productId;
        this.url = url;
        this.sortOrder = sortOrder;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getUrl() {
        return url;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }
}