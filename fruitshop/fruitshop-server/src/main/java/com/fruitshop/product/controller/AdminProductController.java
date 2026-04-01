package com.fruitshop.product.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.common.api.PageResponse;
import com.fruitshop.product.dto.AdminProductDTO;
import com.fruitshop.product.dto.AdminProductRequest;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.service.AdminProductService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final AdminProductService adminProductService;

    public AdminProductController(AdminProductService adminProductService) {
        this.adminProductService = adminProductService;
    }

    @GetMapping
    public ApiResponse<PageResponse<AdminProductDTO>> searchProducts(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) Boolean status,
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        PageResponse<AdminProductDTO> result = adminProductService.searchProducts(page, size, status, keyword);
        return ApiResponse.success(result);
    }

    @PostMapping("/{productId}/enable")
    public ApiResponse<Void> enable(@PathVariable("productId") Long productId) {
        adminProductService.enableProduct(productId);
        return ApiResponse.success(null);
    }

    @PostMapping("/{productId}/disable")
    public ApiResponse<Void> disable(@PathVariable("productId") Long productId) {
        adminProductService.disableProduct(productId);
        return ApiResponse.success(null);
    }

    /**
     * 新增商品
     */
    @PostMapping
    public ApiResponse<Product> create(@RequestBody AdminProductRequest req) {
        Product p = adminProductService.createProduct(req);
        return ApiResponse.success(p);
    }

    /**
     * 编辑商品
     */
    @PutMapping("/{id}")
    public ApiResponse<Product> update(@PathVariable("id") Long id,
                                       @RequestBody AdminProductRequest req) {
        Product p = adminProductService.updateProduct(id, req);
        return ApiResponse.success(p);
    }
}