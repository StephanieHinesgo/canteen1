package com.fruitshop.cart.dto;

// 负责“结算时的入参（地址 ID + 期望送达时间段）”
public class CartCheckoutRequest {

    private Long addressId;

    /**
     * 学生期望送达时间段，如 “今天 18:00-18:30”
     */
    private String deliverySlot;

    public Long getAddressId() {
        return addressId;
    }

    public String getDeliverySlot() {
        return deliverySlot;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public void setDeliverySlot(String deliverySlot) {
        this.deliverySlot = deliverySlot;
    }
}