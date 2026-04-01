package com.fruitshop.product.service;

import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.product.dto.AdminProductImageDTO;
import com.fruitshop.product.dto.AdminProductImageRequest;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.entity.ProductImage;
import com.fruitshop.product.repository.ProductImageRepository;
import com.fruitshop.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminProductImageService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;

    public AdminProductImageService(ProductRepository productRepository,
                                    ProductImageRepository productImageRepository) {
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
    }

    /**
     * 某商品的所有图片列表
     */
    public List<AdminProductImageDTO> listByProduct(Long productId) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        return productImageRepository.findByProductIdOrderBySortOrderAscIdAsc(productId)
                .stream()
                .map(img -> new AdminProductImageDTO(
                        img.getId(),
                        img.getProductId(),
                        img.getUrl(),
                        img.getSortOrder()
                ))
                .toList();
    }

    /**
     * 新增图片
     */
    @Transactional
    public ProductImage create(Long productId, AdminProductImageRequest req) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (req.getUrl() == null || req.getUrl().isBlank()) {
            throw new BusinessException("图片 URL 不能为空");
        }

        ProductImage img = new ProductImage();
        img.setProductId(p.getId());
        img.setUrl(req.getUrl().trim());
        img.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);

        return productImageRepository.save(img);
    }

    /**
     * 编辑图片
     */
    @Transactional
    public ProductImage update(Long imageId, AdminProductImageRequest req) {
        ProductImage img = productImageRepository.findById(imageId)
                .orElseThrow(() -> new BusinessException("图片不存在"));

        if (req.getUrl() != null && !req.getUrl().isBlank()) {
            img.setUrl(req.getUrl().trim());
        }
        if (req.getSortOrder() != null) {
            img.setSortOrder(req.getSortOrder());
        }

        return productImageRepository.save(img);
    }

    /**
     * 删除图片
     */
    @Transactional
    public void delete(Long imageId) {
        ProductImage img = productImageRepository.findById(imageId)
                .orElseThrow(() -> new BusinessException("图片不存在"));
        productImageRepository.delete(img);
    }

    /**
     * 设置封面图片：将指定图片的 URL 写入所属商品的 coverUrl
     */
    @Transactional
    public void setCoverImage(Long imageId) {
        ProductImage img = productImageRepository.findById(imageId)
                .orElseThrow(() -> new BusinessException("图片不存在"));

        Product p = productRepository.findById(img.getProductId())
                .orElseThrow(() -> new BusinessException("商品不存在"));

        p.setCoverUrl(img.getUrl());
        productRepository.save(p);
    }
}