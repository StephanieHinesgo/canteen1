package com.fruitshop.product.service;

import com.fruitshop.common.api.PageResponse;
import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.product.dto.AdminProductDTO;
import com.fruitshop.product.dto.AdminProductRequest;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.repository.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminProductService {

    private final ProductRepository productRepository;

    public AdminProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public PageResponse<AdminProductDTO> searchProducts(int page, int size, Boolean status, String keyword) {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;

        String kw = (keyword == null ? "" : keyword.trim());
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Product> productPage;
        if (status == null) {
            if (kw.isEmpty()) {
                productPage = productRepository.findAll(pageRequest);
            } else {
                productPage = productRepository.findByNameContainingIgnoreCase(kw, pageRequest);
            }
        } else {
            productPage = productRepository.findByStatusAndNameContainingIgnoreCase(status, kw, pageRequest);
        }

        List<AdminProductDTO> dtoList = productPage
                .map(p -> new AdminProductDTO(
                        p.getId(),
                        p.getName(),
                        p.getDescription(),
                        p.getPrice(),
                        p.getStatus(),
                        p.getCategoryId(),
                        p.getCoverUrl(),
                        p.getCreatedAt(),
                        p.getUpdatedAt()
                ))
                .getContent();

        return new PageResponse<>(
                dtoList,
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.getNumber(),
                productPage.getSize()
        );
    }

    @Transactional
    public void enableProduct(Long productId) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        if (Boolean.TRUE.equals(p.getStatus())) {
            throw new BusinessException("商品已是上架状态");
        }
        p.setStatus(true);
        productRepository.save(p);
    }

    @Transactional
    public void disableProduct(Long productId) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        if (Boolean.FALSE.equals(p.getStatus())) {
            throw new BusinessException("商品已是下架状态");
        }
        p.setStatus(false);
        productRepository.save(p);
    }

    /**
     * 新增商品
     */
    @Transactional
    public Product createProduct(AdminProductRequest req) {
        if (req.getCategoryId() == null) {
            throw new BusinessException("分类不能为空");
        }
        if (req.getName() == null || req.getName().isBlank()) {
            throw new BusinessException("商品名称不能为空");
        }
        if (req.getPrice() == null) {
            throw new BusinessException("价格不能为空");
        }

        Product p = new Product();
        p.setCategoryId(req.getCategoryId());
        p.setName(req.getName().trim());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        // null 则默认上架 true，也可以改成默认下架 false
        p.setStatus(req.getStatus() != null ? req.getStatus() : Boolean.TRUE);
        p.setCoverUrl(req.getCoverUrl());

        return productRepository.save(p);
    }

    /**
     * 编辑商品
     */
    @Transactional
    public Product updateProduct(Long id, AdminProductRequest req) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (req.getCategoryId() != null) {
            p.setCategoryId(req.getCategoryId());
        }
        if (req.getName() != null && !req.getName().isBlank()) {
            p.setName(req.getName().trim());
        }
        p.setDescription(req.getDescription());
        if (req.getPrice() != null) {
            p.setPrice(req.getPrice());
        }
        if (req.getStatus() != null) {
            p.setStatus(req.getStatus());
        }
        p.setCoverUrl(req.getCoverUrl());

        return productRepository.save(p);
    }
}