package com.fruitshop.product.dto;

public class AdminCategoryRequest {

    private Long parentId;
    private String name;
    private Integer sortOrder;
    private Boolean status;

    public Long getParentId() {
        return parentId;
    }

    public String getName() {
        return name;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public Boolean getStatus() {
        return status;
    }
}