package com.fruitshop.cart.dto;

import java.math.BigDecimal;

public class CartItemDTO {

    private Long id;
    private Long productId;
    private String productName;
    private BigDecimal price;
    private Integer quantity;

    private Long skuId;
    private String skuName;

    private Boolean checked;

    /**
     * 餐别：BREAKFAST / LUNCH / DINNER，对应顶级分类 早餐/午餐/晚餐
     */
    private String mealType;

    public CartItemDTO() {
    }

    public CartItemDTO(Long id,
                       Long productId,
                       String productName,
                       BigDecimal price,
                       Integer quantity,
                       Long skuId,
                       String skuName,
                       Boolean checked,
                       String mealType) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.skuId = skuId;
        this.skuName = skuName;
        this.checked = checked;
        this.mealType = mealType;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Long getSkuId() {
        return skuId;
    }

    public String getSkuName() {
        return skuName;
    }

    public Boolean getChecked() {
        return checked;
    }

    public String getMealType() {
        return mealType;
    }
}