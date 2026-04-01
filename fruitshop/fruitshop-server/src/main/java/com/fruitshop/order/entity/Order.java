package com.fruitshop.order.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 订单状态：0=待支付，1=已支付，2=已发货，3=已完成，4=已取消
     * 在校园外送场景下也可以解释为：0=待支付，1=待配送，2=配送中，3=已送达，4=已取消
     */
    @Column(nullable = false)
    private Integer status;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "pay_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal payAmount;

    /**
     * 收货地址快照 JSON（收货人、手机号、宿舍楼/教学楼地址等）
     */
    @Column(name = "address_snapshot_json", columnDefinition = "json")
    private String addressSnapshotJson;

    /**
     * 学生下单时选择的期望送达时间段，如 “今天 18:00-18:30”
     */
    @Column(name = "delivery_slot", length = 64)
    private String deliverySlot;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (status == null) {
            status = 0;
        }
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }
        if (payAmount == null) {
            payAmount = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Integer getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public String getAddressSnapshotJson() {
        return addressSnapshotJson;
    }

    public String getDeliverySlot() {
        return deliverySlot;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setPayAmount(BigDecimal payAmount) {
        this.payAmount = payAmount;
    }

    public void setAddressSnapshotJson(String addressSnapshotJson) {
        this.addressSnapshotJson = addressSnapshotJson;
    }

    public void setDeliverySlot(String deliverySlot) {
        this.deliverySlot = deliverySlot;
    }
}