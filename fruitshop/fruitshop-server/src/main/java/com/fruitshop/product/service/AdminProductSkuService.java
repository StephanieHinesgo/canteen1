package com.fruitshop.product.service;

import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.product.dto.AdminSkuDTO;
import com.fruitshop.product.dto.AdminSkuRequest;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.entity.ProductSku;
import com.fruitshop.product.repository.ProductRepository;
import com.fruitshop.product.repository.ProductSkuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminProductSkuService {

    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;

    public AdminProductSkuService(ProductRepository productRepository,
                                  ProductSkuRepository productSkuRepository) {
        this.productRepository = productRepository;
        this.productSkuRepository = productSkuRepository;
    }

    /**
     * 某商品的所有 SKU 列表（包含启用/禁用）
     */
    public List<AdminSkuDTO> listByProduct(Long productId) {
        // 校验商品存在
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        return productSkuRepository.findByProductIdOrderBySortOrderAscIdAsc(productId)
                .stream()
                .map(s -> new AdminSkuDTO(
                        s.getId(),
                        s.getProductId(),
                        s.getSkuName(),
                        s.getPrice(),
                        s.getStock(),
                        s.getStatus(),
                        s.getSortOrder()
                ))
                .toList();
    }

    /**
     * 新增 SKU
     */
    @Transactional
    public ProductSku create(Long productId, AdminSkuRequest req) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (req.getPrice() == null) {
            throw new BusinessException("SKU 价格不能为空");
        }
        if (req.getStock() == null) {
            throw new BusinessException("SKU 库存不能为空");
        }

        ProductSku sku = new ProductSku();
        sku.setProductId(p.getId());
        sku.setSkuName(req.getSkuName());
        sku.setPrice(req.getPrice());
        sku.setStock(req.getStock());
        sku.setStatus(req.getStatus() != null ? req.getStatus() : Boolean.TRUE);
        sku.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        sku.setVersion(0);

        return productSkuRepository.save(sku);
    }

    /**
     * 编辑 SKU
     */
    @Transactional
    public ProductSku update(Long skuId, AdminSkuRequest req) {
        ProductSku sku = productSkuRepository.findById(skuId)
                .orElseThrow(() -> new BusinessException("SKU 不存在"));

        sku.setSkuName(req.getSkuName());
        if (req.getPrice() != null) {
            sku.setPrice(req.getPrice());
        }
        if (req.getStock() != null) {
            sku.setStock(req.getStock());
        }
        if (req.getStatus() != null) {
            sku.setStatus(req.getStatus());
        }
        if (req.getSortOrder() != null) {
            sku.setSortOrder(req.getSortOrder());
        }

        return productSkuRepository.save(sku);
    }
}