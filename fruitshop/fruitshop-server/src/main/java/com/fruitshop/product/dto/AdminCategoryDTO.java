package com.fruitshop.product.dto;

import java.time.LocalDateTime;

public class AdminCategoryDTO {

    private Long id;
    private Long parentId;
    private String name;
    private Integer sortOrder;
    private Boolean status;
    private LocalDateTime createdAt;

    public AdminCategoryDTO(Long id,
                            Long parentId,
                            String name,
                            Integer sortOrder,
                            Boolean status,
                            LocalDateTime createdAt) {
        this.id = id;
        this.parentId = parentId;
        this.name = name;
        this.sortOrder = sortOrder;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}