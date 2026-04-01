package com.fruitshop.product.service;

import com.fruitshop.common.api.PageResponse;
import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.product.dto.ProductDTO;
import com.fruitshop.product.dto.ProductDetailDTO;
import com.fruitshop.product.entity.Category;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.repository.CategoryRepository;
import com.fruitshop.product.repository.ProductImageRepository;
import com.fruitshop.product.repository.ProductRepository;
import com.fruitshop.product.repository.ProductSkuRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductSkuRepository productSkuRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          ProductImageRepository productImageRepository,
                          ProductSkuRepository productSkuRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.productSkuRepository = productSkuRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * 简单的：返回所有上架商品（不分页）
     * 封面优先使用 product.coverUrl；如果为空，则使用图片表中的第一张图片。
     */
    public List<ProductDTO> listAvailableProducts() {
        return productRepository.findByStatusTrue().stream()
                .map(p -> {
                    String cover = resolveCoverUrl(p);
                    return new ProductDTO(
                            p.getId(),
                            p.getName(),
                            p.getDescription(),
                            p.getPrice(),
                            cover
                    );
                })
                .toList();
    }

    /**
     * 旧版商品详情（不含图片和 SKU）
     */
    public ProductDTO getProductDetail(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        if (Boolean.FALSE.equals(p.getStatus())) {
            throw new BusinessException("商品已下架");
        }
        return new ProductDTO(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getCoverUrl()
        );
    }

    /**
     * 带分页 + 搜索 + 分类筛选的商品列表
     *
     * 支持：
     * 1）rootCategoryId：顶级分类（如早餐），自动包含其“启用”的子分类；
     * 2）categoryId：具体分类（如“粥类”，且分类必须是启用的）；
     * 3）都为空：只按关键字过滤（或不过滤），然后在内存分页。
     */
    public PageResponse<ProductDTO> searchProducts(
            int page,
            int size,
            String keyword,
            Long categoryId,
            Long rootCategoryId
    ) {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;

        String kw = (keyword == null || keyword.isBlank()) ? "" : keyword.trim();
        String kwLower = kw.toLowerCase();

        // 1. 有 rootCategoryId：按“启用”的父类 + 子类筛选
        if (rootCategoryId != null) {
            PageRequest pageable = PageRequest.of(page, size);

            // 只考虑启用状态的分类再构建树，避免把禁用分类算进去
            List<Category> enabledCategories = categoryRepository.findByStatusTrueOrderBySortOrderAscIdAsc();
            Set<Long> categoryIds = collectTreeIdsUnderRoot(enabledCategories, rootCategoryId);

            // 如果这棵树下没有任何启用分类，直接返回空
            if (categoryIds.isEmpty()) {
                return new PageResponse<>(List.of(), 0, 0, page, size);
            }

            Page<Product> pageResult =
                    productRepository
                            .findByStatusTrueAndCategoryIdInAndNameContainingIgnoreCaseOrStatusTrueAndCategoryIdInAndDescriptionContainingIgnoreCase(
                                    categoryIds, kw,
                                    categoryIds, kw,
                                    pageable
                            );

            return mapProductPageToDtoPage(pageResult, page, size);
        }

        // 2. 只有 categoryId：按这个分类精确筛选，前提是该分类“启用”
        if (categoryId != null) {
            Optional<Category> catOpt = categoryRepository.findById(categoryId);
            if (catOpt.isEmpty() || !Boolean.TRUE.equals(catOpt.get().getStatus())) {
                // 分类不存在或被禁用，直接返回空
                return new PageResponse<>(List.of(), 0, 0, page, size);
            }

            PageRequest pageable = PageRequest.of(page, size);

            Page<Product> pageResult =
                    productRepository
                            .findByStatusTrueAndCategoryIdAndNameContainingIgnoreCaseOrStatusTrueAndCategoryIdAndDescriptionContainingIgnoreCase(
                                    categoryId, kw,
                                    categoryId, kw,
                                    pageable
                            );

            return mapProductPageToDtoPage(pageResult, page, size);
        }

        // 3. 都没传：退回原来的“查所有上架商品 + 内存过滤 + 手动分页”
        List<ProductDTO> all = productRepository.findByStatusTrue().stream()
                .filter(prod -> kwLower.isEmpty()
                        || (prod.getName() != null && prod.getName().toLowerCase().contains(kwLower))
                        || (prod.getDescription() != null && prod.getDescription().toLowerCase().contains(kwLower))
                )
                .map(p -> {
                    String cover = resolveCoverUrl(p);
                    return new ProductDTO(
                            p.getId(),
                            p.getName(),
                            p.getDescription(),
                            p.getPrice(),
                            cover
                    );
                })
                .toList();

        int total = all.size();
        int fromIndex = Math.min(page * size, total);
        int toIndex = Math.min(fromIndex + size, total);
        List<ProductDTO> pageContent = all.subList(fromIndex, toIndex);
        int totalPages = (int) Math.ceil((double) total / size);

        return new PageResponse<>(pageContent, total, totalPages, page, size);
    }

    /**
     * 新版商品详情：带图片 + SKU 列表
     */
    public ProductDetailDTO getProductFullDetail(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        if (Boolean.FALSE.equals(p.getStatus())) {
            throw new BusinessException("商品已下架");
        }

        var images = productImageRepository
                .findByProductIdOrderBySortOrderAscIdAsc(id)
                .stream()
                .map(pi -> pi.getUrl())
                .toList();

        var skus = productSkuRepository
                .findByProductIdAndStatusTrueOrderBySortOrderAscIdAsc(id)
                .stream()
                .map(s -> new ProductDetailDTO.SkuItem(
                        s.getId(),
                        s.getSkuName(),
                        s.getPrice(),
                        s.getStock()
                ))
                .toList();

        var displayPrice = skus.isEmpty() ? p.getPrice() : skus.get(0).getPrice();

        return new ProductDetailDTO(
                p.getId(),
                p.getName(),
                p.getDescription(),
                displayPrice,
                p.getCoverUrl(),
                images,
                skus
        );
    }

    /**
     * 封面兜底逻辑
     */
    private String resolveCoverUrl(Product p) {
        String cover = p.getCoverUrl();
        if (cover != null && !cover.isBlank()) {
            return cover;
        }

        var firstImage = productImageRepository
                .findByProductIdOrderBySortOrderAscIdAsc(p.getId())
                .stream()
                .findFirst()
                .orElse(null);

        if (firstImage != null) {
            return firstImage.getUrl();
        }
        return null;
    }

    /**
     * 从 enabledCategories 中，找到 rootId 这棵树下的所有 id（父 + 子 + 孙…）
     * 这里传进来的就是「已启用」分类列表，因此不会包含禁用分类。
     */
    private Set<Long> collectTreeIdsUnderRoot(List<Category> enabledCategories, Long rootId) {
        Set<Long> result = new HashSet<>();
        // 先确认这个 root 本身是启用的，否则直接返回空集
        boolean rootEnabled = enabledCategories.stream()
                .anyMatch(c -> Objects.equals(c.getId(), rootId));
        if (!rootEnabled) {
            return result;
        }

        result.add(rootId);
        Deque<Long> stack = new ArrayDeque<>();
        stack.push(rootId);

        while (!stack.isEmpty()) {
            Long parentId = stack.pop();
            for (Category c : enabledCategories) {
                if (Objects.equals(c.getParentId(), parentId)) {
                    if (result.add(c.getId())) {
                        stack.push(c.getId());
                    }
                }
            }
        }

        return result;
    }

    private PageResponse<ProductDTO> mapProductPageToDtoPage(Page<Product> pageResult,
                                                             int page, int size) {
        List<ProductDTO> content = pageResult.getContent().stream()
                .map(p -> {
                    String cover = resolveCoverUrl(p);
                    return new ProductDTO(
                            p.getId(),
                            p.getName(),
                            p.getDescription(),
                            p.getPrice(),
                            cover
                    );
                })
                .collect(Collectors.toList());

        return new PageResponse<>(
                content,
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                page,
                size
        );
    }
}