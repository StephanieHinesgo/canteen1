package com.fruitshop.product.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.common.api.PageResponse;
import com.fruitshop.product.dto.ProductDTO;
import com.fruitshop.product.dto.ProductDetailDTO;
import com.fruitshop.product.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<List<ProductDTO>> list() {
        return ApiResponse.success(productService.listAvailableProducts());
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductDTO> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(productService.getProductDetail(id));
    }

    @GetMapping("/{id}/detail")
    public ApiResponse<ProductDetailDTO> fullDetail(@PathVariable("id") Long id) {
        return ApiResponse.success(productService.getProductFullDetail(id));
    }

    @GetMapping("/search")
    public ApiResponse<PageResponse<ProductDTO>> search(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "rootCategoryId", required = false) Long rootCategoryId
    ) {
        return ApiResponse.success(
                productService.searchProducts(page, size, keyword, categoryId, rootCategoryId)
        );
    }
}