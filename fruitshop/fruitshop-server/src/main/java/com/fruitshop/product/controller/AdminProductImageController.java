package com.fruitshop.product.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.product.dto.AdminProductImageDTO;
import com.fruitshop.product.dto.AdminProductImageRequest;
import com.fruitshop.product.entity.ProductImage;
import com.fruitshop.product.service.AdminProductImageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminProductImageController {

    private final AdminProductImageService adminProductImageService;

    public AdminProductImageController(AdminProductImageService adminProductImageService) {
        this.adminProductImageService = adminProductImageService;
    }

    /**
     * 某商品的所有图片列表
     */
    @GetMapping("/products/{productId}/images")
    public ApiResponse<List<AdminProductImageDTO>> listByProduct(@PathVariable("productId") Long productId) {
        return ApiResponse.success(adminProductImageService.listByProduct(productId));
    }

    /**
     * 新增图片
     */
    @PostMapping("/products/{productId}/images")
    public ApiResponse<ProductImage> create(@PathVariable("productId") Long productId,
                                            @RequestBody AdminProductImageRequest req) {
        ProductImage img = adminProductImageService.create(productId, req);
        return ApiResponse.success(img);
    }

    /**
     * 编辑图片
     */
    @PutMapping("/images/{imageId}")
    public ApiResponse<ProductImage> update(@PathVariable("imageId") Long imageId,
                                            @RequestBody AdminProductImageRequest req) {
        ProductImage img = adminProductImageService.update(imageId, req);
        return ApiResponse.success(img);
    }

    /**
     * 删除图片
     */
    @DeleteMapping("/images/{imageId}")
    public ApiResponse<Void> delete(@PathVariable("imageId") Long imageId) {
        adminProductImageService.delete(imageId);
        return ApiResponse.success(null);
    }

    /**
     * 设置封面图片
     * 最终路径：POST /api/admin/products/{productId}/images/{imageId}/set-cover
     */
    @PostMapping("/products/{productId}/images/{imageId}/set-cover")
    public ApiResponse<Void> setCover(@PathVariable("productId") Long productId,
                                      @PathVariable("imageId") Long imageId) {
        adminProductImageService.setCoverImage(imageId);
        return ApiResponse.success(null);
    }
}