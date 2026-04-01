package com.fruitshop.product.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.product.entity.Category;
import com.fruitshop.product.repository.CategoryRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * 前台类别列表：GET /api/categories
     * 只返回「启用状态」的分类，并按 sortOrder + id 排序。
     * 这样被禁用的分类，在前台就不会出现。
     */
    @GetMapping
    public ApiResponse<List<Category>> list() {
        List<Category> list = categoryRepository.findByStatusTrueOrderBySortOrderAscIdAsc();
        return ApiResponse.success(list);
    }
}