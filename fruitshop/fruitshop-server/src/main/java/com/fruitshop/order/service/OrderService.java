package com.fruitshop.order.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.common.util.SecurityUtil;
import com.fruitshop.order.dto.OrderDetailDTO;
import com.fruitshop.order.dto.OrderSummaryDTO;
import com.fruitshop.order.entity.Order;
import com.fruitshop.order.entity.OrderItem;
import com.fruitshop.order.repository.OrderItemRepository;
import com.fruitshop.order.repository.OrderRepository;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.entity.ProductSku;
import com.fruitshop.product.repository.ProductRepository;
import com.fruitshop.product.repository.ProductSkuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        ProductRepository productRepository,
                        ProductSkuRepository productSkuRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.productSkuRepository = productSkuRepository;
    }

    private Long requireCurrentUserId() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        return userId;
    }

    /**
     * 我的订单列表
     */
    public List<OrderSummaryDTO> listMyOrders() {
        Long userId = requireCurrentUserId();
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return orders.stream()
                .map(o -> new OrderSummaryDTO(
                        o.getId(),
                        o.getTotalAmount(),
                        o.getPayAmount(),
                        o.getStatus(),
                        o.getCreatedAt(),
                        o.getDeliverySlot()      // 新增
                ))
                .toList();
    }

    /**
     * 订单详情（只能看自己的订单）
     */
    public OrderDetailDTO getMyOrderDetail(Long orderId) {
        Long userId = requireCurrentUserId();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("不能查看他人的订单");
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        List<OrderDetailDTO.Item> detailItems = items.stream().map(oi -> {
            Product p = productRepository.findById(oi.getProductId()).orElse(null);
            String productName = (p != null ? p.getName() : "商品已删除");

            String skuName = null;
            if (oi.getSkuId() != null) {
                ProductSku sku = productSkuRepository.findById(oi.getSkuId()).orElse(null);
                if (sku != null) {
                    skuName = sku.getSkuName();
                }
            }

            return new OrderDetailDTO.Item(
                    oi.getId(),          // orderItemId
                    oi.getProductId(),
                    productName,
                    skuName,
                    oi.getQuantity(),
                    oi.getPrice()
            );
        }).toList();

        String receiver = null;
        String phone = null;
        String fullAddress = null;
        if (order.getAddressSnapshotJson() != null) {
            try {
                JsonNode node = objectMapper.readTree(order.getAddressSnapshotJson());
                receiver = node.path("receiver").asText(null);
                phone = node.path("phone").asText(null);
                fullAddress = node.path("fullAddress").asText(null);
            } catch (Exception ignore) {
            }
        }

        // 注意：这里多传了 deliverySlot
        return new OrderDetailDTO(
                order.getId(),
                order.getTotalAmount(),
                order.getPayAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getDeliverySlot(),
                detailItems,
                receiver,
                phone,
                fullAddress
        );
    }

    /**
     * 模拟支付：把订单状态从 0=待支付 改为 1=已支付
     */
    @Transactional
    public void payMyOrder(Long orderId) {
        Long userId = requireCurrentUserId();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("不能支付他人的订单");
        }
        if (order.getStatus() == 1) {
            throw new BusinessException("订单已支付");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("当前状态不可支付");
        }
        order.setStatus(1); // 已支付
        orderRepository.save(order);
    }

    /**
     * 取消订单：只能取消自己的，且状态必须是待支付(0)
     */
    @Transactional
    public void cancelMyOrder(Long orderId) {
        Long userId = requireCurrentUserId();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("不能取消他人的订单");
        }
        if (order.getStatus() == 4) {
            throw new BusinessException("订单已取消");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("当前状态不可取消");
        }
        order.setStatus(4); // 已取消
        orderRepository.save(order);
    }

    /**
     * 发货（现在当成管理员操作：1 -> 2）
     * 后续可加管理员权限校验
     */
    @Transactional
    public void shipOrder(Long orderId) {
        // TODO: 未来这里改成 requireAdmin() 之类，而不是用当前用户
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

        if (order.getStatus() != 1) {
            throw new BusinessException("只有已支付的订单才能发货");
        }

        order.setStatus(2); // 已发货
        orderRepository.save(order);
    }

    /**
     * 用户确认收货：状态 2(已发货) -> 3(已完成)
     */
    @Transactional
    public void confirmReceive(Long orderId) {
        Long userId = requireCurrentUserId();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("不能操作他人的订单");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException("当前状态不可确认收货");
        }
        order.setStatus(3); // 已完成
        orderRepository.save(order);
    }
}