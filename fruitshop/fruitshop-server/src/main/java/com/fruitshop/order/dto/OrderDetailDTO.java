package com.fruitshop.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDetailDTO {

    private Long id;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private Integer status;
    private LocalDateTime createdAt;

    /** 学生期望送达时间段 */
    private String deliverySlot;

    private List<Item> items;

    private String addressReceiver;
    private String addressPhone;
    private String addressFullAddress;

    public static class Item {
        private Long orderItemId;
        private Long productId;
        private String productName;
        private String skuName;
        private Integer quantity;
        private BigDecimal price;

        public Item(Long orderItemId,
                    Long productId,
                    String productName,
                    String skuName,
                    Integer quantity,
                    BigDecimal price) {
            this.orderItemId = orderItemId;
            this.productId = productId;
            this.productName = productName;
            this.skuName = skuName;
            this.quantity = quantity;
            this.price = price;
        }

        public Long getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public String getSkuName() {
            return skuName;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public Long getOrderItemId() {
            return orderItemId;
        }
    }

    public OrderDetailDTO(Long id,
                          BigDecimal totalAmount,
                          BigDecimal payAmount,
                          Integer status,
                          LocalDateTime createdAt,
                          String deliverySlot,
                          List<Item> items,
                          String addressReceiver,
                          String addressPhone,
                          String addressFullAddress) {
        this.id = id;
        this.totalAmount = totalAmount;
        this.payAmount = payAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.deliverySlot = deliverySlot;
        this.items = items;
        this.addressReceiver = addressReceiver;
        this.addressPhone = addressPhone;
        this.addressFullAddress = addressFullAddress;
    }

    public Long getId() {
        return id;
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

    public List<Item> getItems() {
        return items;
    }

    public String getAddressReceiver() {
        return addressReceiver;
    }

    public String getAddressPhone() {
        return addressPhone;
    }

    public String getAddressFullAddress() {
        return addressFullAddress;
    }
}