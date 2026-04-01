package com.fruitshop.cart.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fruitshop.cart.dto.CartCheckoutRequest;
import com.fruitshop.cart.dto.CartItemDTO;
import com.fruitshop.cart.entity.CartItem;
import com.fruitshop.cart.repository.CartItemRepository;
import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.common.util.SecurityUtil;
import com.fruitshop.order.entity.Order;
import com.fruitshop.order.entity.OrderItem;
import com.fruitshop.order.repository.OrderItemRepository;
import com.fruitshop.order.repository.OrderRepository;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.entity.ProductSku;
import com.fruitshop.product.repository.ProductRepository;
import com.fruitshop.product.repository.ProductSkuRepository;
import com.fruitshop.user.entity.UserAddress;
import com.fruitshop.user.repository.UserAddressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fruitshop.product.repository.CategoryRepository;
import com.fruitshop.product.entity.Category;
import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserAddressRepository userAddressRepository;
    private final CategoryRepository categoryRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public CartService(CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       ProductSkuRepository productSkuRepository,
                       OrderRepository orderRepository,
                       OrderItemRepository orderItemRepository,
                       UserAddressRepository userAddressRepository,
                       CategoryRepository categoryRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.productSkuRepository = productSkuRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userAddressRepository = userAddressRepository;
        this.categoryRepository = categoryRepository;
    }

    private Long requireCurrentUserId() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        return userId;
    }

    /**
     * 加入购物车（如果已存在则数量累加）
     */
    @Transactional
    public void addToCart(Long productId, Long skuId, Integer quantity) {
        Long userId = requireCurrentUserId();

        if (quantity == null || quantity <= 0) {
            throw new BusinessException("数量必须大于 0");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (Boolean.FALSE.equals(product.getStatus())) {
            throw new BusinessException("商品已下架");
        }

        ProductSku sku = null;
        if (skuId != null) {
            sku = productSkuRepository.findById(skuId)
                    .orElseThrow(() -> new BusinessException("规格不存在"));

            if (Boolean.FALSE.equals(sku.getStatus())) {
                throw new BusinessException("规格已下架");
            }
            if (!sku.getProductId().equals(productId)) {
                throw new BusinessException("规格不属于该商品");
            }
        }

        CartItem item;
        if (sku != null) {
            item = cartItemRepository.findByUserIdAndSkuId(userId, skuId)
                    .orElse(null);
        } else {
            item = cartItemRepository.findByUserIdAndProductId(userId, productId)
                    .orElse(null);
        }

        if (item == null) {
            item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setSkuId(sku != null ? sku.getId() : null);
            item.setQuantity(quantity);
            item.setChecked(true);
        } else {
            item.setQuantity(item.getQuantity() + quantity);
        }

        cartItemRepository.save(item);
    }

    /**
     * 当前用户购物车列表
     */
    public List<CartItemDTO> listMyCart() {
        Long userId = requireCurrentUserId();
        List<CartItem> items = cartItemRepository.findByUserId(userId);

        return items.stream().map(ci -> {
            Product p = productRepository.findById(ci.getProductId())
                    .orElse(null);
            if (p == null) {
                return null;
            }

            ProductSku sku = null;
            if (ci.getSkuId() != null) {
                sku = productSkuRepository.findById(ci.getSkuId()).orElse(null);
            }

            BigDecimal price = (sku != null ? sku.getPrice() : p.getPrice());
            String skuName = (sku != null ? sku.getSkuName() : null);

            // 关键：根据商品分类算出餐别
            String mealType = resolveMealType(p.getCategoryId());

            return new CartItemDTO(
                    ci.getId(),
                    p.getId(),
                    p.getName(),
                    price,
                    ci.getQuantity(),
                    ci.getSkuId(),
                    skuName,
                    ci.getChecked(),
                    mealType
            );
        }).filter(c -> c != null).toList();
    }

    /**
     * 删除购物车项
     */
    @Transactional
    public void removeItem(Long cartItemId) {
        Long userId = requireCurrentUserId();
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new BusinessException("购物车项不存在"));
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("不能删除他人购物车");
        }
        cartItemRepository.delete(item);
    }

    /**
     * 修改购物车数量
     */
    @Transactional
    public void updateQuantity(Long cartItemId, Integer quantity) {
        Long userId = requireCurrentUserId();
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("数量必须大于 0");
        }
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new BusinessException("购物车项不存在"));
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("不能修改他人购物车");
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    /**
     * 更新购物车项勾选状态（批量）
     */
    @Transactional
    public void updateChecked(List<Long> ids, boolean checked) {
        Long userId = requireCurrentUserId();
        if (ids == null || ids.isEmpty()) {
            return;
        }
        List<CartItem> items = cartItemRepository.findAllById(ids);
        for (CartItem item : items) {
            if (!item.getUserId().equals(userId)) {
                continue;
            }
            item.setChecked(checked);
        }
        cartItemRepository.saveAll(items);
    }

    /**
     * 结算：根据当前用户购物车中已勾选的商品生成订单，
     * 使用传入的 addressId（或默认地址）构建地址快照，返回新订单 ID
     */
    @Transactional
    public Long checkout(CartCheckoutRequest req) {
        Long userId = requireCurrentUserId();
        List<CartItem> items = cartItemRepository.findByUserId(userId).stream()
                .filter(CartItem::getChecked)
                .toList();

        if (items.isEmpty()) {
            throw new BusinessException("请先选择要结算的商品");
        }

        if (req == null || req.getAddressId() == null) {
            throw new BusinessException("请选择收货地址");
        }

        // 校验地址属于当前用户
        UserAddress addr = userAddressRepository.findById(req.getAddressId())
                .orElseThrow(() -> new BusinessException("收货地址不存在"));
        if (!addr.getUserId().equals(userId)) {
            throw new BusinessException("不能使用他人的收货地址");
        }

        BigDecimal total = BigDecimal.ZERO;

        // 先计算总金额
        for (CartItem ci : items) {
            Product p = productRepository.findById(ci.getProductId())
                    .orElseThrow(() -> new BusinessException("商品不存在: " + ci.getProductId()));

            ProductSku sku = null;
            if (ci.getSkuId() != null) {
                sku = productSkuRepository.findById(ci.getSkuId())
                        .orElseThrow(() -> new BusinessException("规格不存在: " + ci.getSkuId()));
            }
            BigDecimal price = sku != null ? sku.getPrice() : p.getPrice();
            total = total.add(price.multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        // 创建地址快照 JSON
        String addressJson = buildAddressSnapshotJson(addr);

        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(0); // 待支付
        order.setTotalAmount(total);
        order.setPayAmount(total);
        order.setAddressSnapshotJson(addressJson);

// 新增：保存学生选择的期望送达时间段
        order.setDeliverySlot(req.getDeliverySlot());

        order = orderRepository.save(order);

        // 创建订单明细
        for (CartItem ci : items) {
            Product p = productRepository.findById(ci.getProductId())
                    .orElseThrow(() -> new BusinessException("商品不存在: " + ci.getProductId()));

            ProductSku sku = null;
            if (ci.getSkuId() != null) {
                sku = productSkuRepository.findById(ci.getSkuId())
                        .orElseThrow(() -> new BusinessException("规格不存在: " + ci.getSkuId()));
            }
            BigDecimal price = sku != null ? sku.getPrice() : p.getPrice();

            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setProductId(p.getId());
            oi.setSkuId(ci.getSkuId());
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(price);

            orderItemRepository.save(oi);
        }

        // 删除已结算的购物车项
        cartItemRepository.deleteAll(items);

        return order.getId();
    }

    private String buildAddressSnapshotJson(UserAddress addr) {
        if (addr == null) {
            return null;
        }

        String fullAddress = String.join(" ",
                addr.getProvince() != null ? addr.getProvince() : "",
                addr.getCity() != null ? addr.getCity() : "",
                addr.getDistrict() != null ? addr.getDistrict() : "",
                addr.getDetail() != null ? addr.getDetail() : ""
        ).trim();

        AddressSnapshot snapshot = new AddressSnapshot();
        snapshot.addressId = addr.getId();
        snapshot.receiver = addr.getReceiver();
        snapshot.phone = addr.getPhone();
        snapshot.fullAddress = fullAddress;

        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    /**
     * 根据商品的 category_id 追溯到顶级分类，映射成餐别：
     * - 顶级分类名称为"早餐" => BREAKFAST
     * - 顶级分类名称为"午餐" => LUNCH
     * - 顶级分类名称为"晚餐" => DINNER
     * 其他情况返回 null
     */
    private String resolveMealType(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        Category c = categoryRepository.findById(categoryId).orElse(null);
        if (c == null) {
            return null;
        }
        // 一直向上找顶级分类（parent_id 为 null 的）
        while (c.getParentId() != null) {
            Category parent = categoryRepository.findById(c.getParentId()).orElse(null);
            if (parent == null) {
                break;
            }
            c = parent;
        }
        if (c.getName() == null) {
            return null;
        }
        return switch (c.getName()) {
            case "早餐" -> "BREAKFAST";
            case "午餐" -> "LUNCH";
            case "晚餐" -> "DINNER";
            default -> null;
        };
    }

    // 内部静态类：用于序列化地址 JSON
    private static class AddressSnapshot {
        public Long addressId;
        public String receiver;
        public String phone;
        public String fullAddress;
    }
}