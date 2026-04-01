package com.fruitshop.product.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProductDetailDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price; // 默认展示价格
    private String coverUrl;

    private List<String> images;

    public static class SkuItem {
        private Long id;
        private String skuName;
        private BigDecimal price;
        private Integer stock;

        public SkuItem(Long id, String skuName, BigDecimal price, Integer stock) {
            this.id = id;
            this.skuName = skuName;
            this.price = price;
            this.stock = stock;
        }

        public Long getId() {
            return id;
        }

        public String getSkuName() {
            return skuName;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public Integer getStock() {
            return stock;
        }
    }

    private List<SkuItem> skus;

    public ProductDetailDTO(Long id,
                            String name,
                            String description,
                            BigDecimal price,
                            String coverUrl,
                            List<String> images,
                            List<SkuItem> skus) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.coverUrl = coverUrl;
        this.images = images;
        this.skus = skus;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public List<String> getImages() {
        return images;
    }

    public List<SkuItem> getSkus() {
        return skus;
    }
}