package com.fruitshop.product.service;

import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.product.dto.AdminCategoryDTO;
import com.fruitshop.product.dto.AdminCategoryRequest;
import com.fruitshop.product.entity.Category;
import com.fruitshop.product.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminCategoryService {

    private final CategoryRepository categoryRepository;

    public AdminCategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * 管理端分类列表：全部分类，按 sortOrder / id 排序
     */
    public List<AdminCategoryDTO> listAll() {
        return categoryRepository.findAllByOrderBySortOrderAscIdAsc()
                .stream()
                .map(c -> new AdminCategoryDTO(
                        c.getId(),
                        c.getParentId(),
                        c.getName(),
                        c.getSortOrder(),
                        c.getStatus(),
                        c.getCreatedAt()
                ))
                .toList();
    }

    /**
     * 新增分类
     */
    @Transactional
    public Category create(AdminCategoryRequest req) {
        if (req.getName() == null || req.getName().isBlank()) {
            throw new BusinessException("分类名称不能为空");
        }

        Category c = new Category();
        c.setName(req.getName().trim());
        c.setParentId(req.getParentId());
        c.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        c.setStatus(req.getStatus() != null ? req.getStatus() : Boolean.TRUE);

        return categoryRepository.save(c);
    }

    /**
     * 编辑分类
     */
    @Transactional
    public Category update(Long id, AdminCategoryRequest req) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在"));

        if (req.getName() != null && !req.getName().isBlank()) {
            c.setName(req.getName().trim());
        }
        if (req.getParentId() != null) {
            // 不能设置自己为自己的父分类
            if (req.getParentId().equals(id)) {
                throw new BusinessException("上级分类不能是自己");
            }
            c.setParentId(req.getParentId());
        }
        if (req.getSortOrder() != null) {
            c.setSortOrder(req.getSortOrder());
        }
        if (req.getStatus() != null) {
            c.setStatus(req.getStatus());
        }

        return categoryRepository.save(c);
    }
}