package com.fruitshop.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AdminOrderDTO {

    private Long id;
    private Long userId;
    private String username;     // 管理端用来显示用户名
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private Integer status;
    private LocalDateTime createdAt;

    /** 学生期望送达时间段 */
    private String deliverySlot;

    public AdminOrderDTO(Long id,
                         Long userId,
                         String username,
                         BigDecimal totalAmount,
                         BigDecimal payAmount,
                         Integer status,
                         LocalDateTime createdAt,
                         String deliverySlot) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.totalAmount = totalAmount;
        this.payAmount = payAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.deliverySlot = deliverySlot;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public Integer getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getDeliverySlot() {
        return deliverySlot;
    }
}