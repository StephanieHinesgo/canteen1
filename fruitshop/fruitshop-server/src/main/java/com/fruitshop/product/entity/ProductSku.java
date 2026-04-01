package com.fruitshop.product.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "product_sku")
public class ProductSku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "sku_name", length = 128)
    private String skuName;

    /**
     * 规格属性的 JSON，暂时先不用，可以留给以后做复杂规格。
     */
    @Column(name = "attributes_json", columnDefinition = "json")
    private String attributesJson;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock;

    /**
     * 状态：1=上架，0=下架
     */
    @Column(nullable = false)
    private Boolean status;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(nullable = false)
    private Integer version;

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getSkuName() {
        return skuName;
    }

    public String getAttributesJson() {
        return attributesJson;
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

    public Integer getVersion() {
        return version;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public void setAttributesJson(String attributesJson) {
        this.attributesJson = attributesJson;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}