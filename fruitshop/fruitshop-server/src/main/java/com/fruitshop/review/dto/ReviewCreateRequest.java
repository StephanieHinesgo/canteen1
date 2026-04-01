package com.fruitshop.review.dto;

public class ReviewCreateRequest {

    private Long orderId;
    private Long orderItemId;
    private Long productId;
    private Integer rating;
    private String content;

    public Long getOrderId() {
        return orderId;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public Long getProductId() {
        return productId;
    }

    public Integer getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }
}