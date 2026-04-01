package com.fruitshop.cart.dto;
//负责“修改数量”的入参
public class CartUpdateQuantityRequest {

    private Long id;       // cart_item 的 id
    private Integer quantity;

    public Long getId() {
        return id;
    }

    public Integer getQuantity() {
        return quantity;
    }
}