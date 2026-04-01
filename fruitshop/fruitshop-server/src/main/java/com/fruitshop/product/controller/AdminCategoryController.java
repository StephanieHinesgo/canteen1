package com.fruitshop.product.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.product.dto.AdminCategoryDTO;
import com.fruitshop.product.dto.AdminCategoryRequest;
import com.fruitshop.product.entity.Category;
import com.fruitshop.product.service.AdminCategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final AdminCategoryService adminCategoryService;

    public AdminCategoryController(AdminCategoryService adminCategoryService) {
        this.adminCategoryService = adminCategoryService;
    }

    /**
     * 管理端分类列表
     */
    @GetMapping
    public ApiResponse<List<AdminCategoryDTO>> list() {
        return ApiResponse.success(adminCategoryService.listAll());
    }

    /**
     * 新增分类
     */
    @PostMapping
    public ApiResponse<Category> create(@RequestBody AdminCategoryRequest req) {
        Category c = adminCategoryService.create(req);
        return ApiResponse.success(c);
    }

    /**
     * 编辑分类
     */
    @PutMapping("/{id}")
    public ApiResponse<Category> update(@PathVariable("id") Long id,
                                        @RequestBody AdminCategoryRequest req) {
        Category c = adminCategoryService.update(id, req);
        return ApiResponse.success(c);
    }

    // 暂不开放删除接口，避免误删分类导致商品异常
}