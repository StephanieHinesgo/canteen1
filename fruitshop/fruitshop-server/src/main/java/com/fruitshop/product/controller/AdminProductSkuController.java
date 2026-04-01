package com.fruitshop.product.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.product.dto.AdminSkuDTO;
import com.fruitshop.product.dto.AdminSkuRequest;
import com.fruitshop.product.entity.ProductSku;
import com.fruitshop.product.service.AdminProductSkuService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminProductSkuController {

    private final AdminProductSkuService adminProductSkuService;

    public AdminProductSkuController(AdminProductSkuService adminProductSkuService) {
        this.adminProductSkuService = adminProductSkuService;
    }

    /**
     * 某商品的所有 SKU 列表
     */
    @GetMapping("/products/{productId}/skus")
    public ApiResponse<List<AdminSkuDTO>> listByProduct(@PathVariable("productId") Long productId) {
        return ApiResponse.success(adminProductSkuService.listByProduct(productId));
    }

    /**
     * 新增 SKU
     */
    @PostMapping("/products/{productId}/skus")
    public ApiResponse<ProductSku> create(@PathVariable("productId") Long productId,
                                          @RequestBody AdminSkuRequest req) {
        ProductSku sku = adminProductSkuService.create(productId, req);
        return ApiResponse.success(sku);
    }

    /**
     * 编辑 SKU
     */
    @PutMapping("/skus/{skuId}")
    public ApiResponse<ProductSku> update(@PathVariable("skuId") Long skuId,
                                          @RequestBody AdminSkuRequest req) {
        ProductSku sku = adminProductSkuService.update(skuId, req);
        return ApiResponse.success(sku);
    }
}