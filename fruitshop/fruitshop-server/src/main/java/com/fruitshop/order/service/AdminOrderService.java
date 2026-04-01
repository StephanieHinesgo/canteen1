package com.fruitshop.order.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fruitshop.common.api.PageResponse;
import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.order.dto.AdminOrderDTO;
import com.fruitshop.order.dto.OrderDetailDTO;
import com.fruitshop.order.entity.Order;
import com.fruitshop.order.entity.OrderItem;
import com.fruitshop.order.repository.OrderItemRepository;
import com.fruitshop.order.repository.OrderRepository;
import com.fruitshop.product.entity.Product;
import com.fruitshop.product.entity.ProductSku;
import com.fruitshop.product.repository.ProductRepository;
import com.fruitshop.product.repository.ProductSkuRepository;
import com.fruitshop.user.entity.AppUser;
import com.fruitshop.user.repository.AppUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminOrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    private final AppUserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public AdminOrderService(OrderRepository orderRepository,
                             OrderItemRepository orderItemRepository,
                             ProductRepository productRepository,
                             ProductSkuRepository productSkuRepository,
                             AppUserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.productSkuRepository = productSkuRepository;
        this.userRepository = userRepository;
    }

    /**
     * 管理员查询订单列表（分页 + 状态过滤 + 按订单ID搜索）
     */
    public PageResponse<AdminOrderDTO> searchOrders(int page, int size, String status, String keyword) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Order> orderPage;

        // 如果 keyword 是纯数字，优先当作订单ID查询
        if (keyword != null && !keyword.isBlank() && keyword.matches("\\d+")) {
            Long orderId = Long.valueOf(keyword);
            Order order = orderRepository.findById(orderId).orElse(null);
            if (order == null) {
                orderPage = Page.empty(pageRequest);
            } else {
                orderPage = new PageImpl<>(
                        List.of(order),
                        pageRequest,
                        1
                );
            }
        } else {
            // 否则按状态筛选
            if (status != null && !status.isBlank()) {
                Integer statusCode = mapStatusStringToCode(status);
                orderPage = orderRepository.findByStatus(statusCode, pageRequest);
            } else {
                orderPage = orderRepository.findAll(pageRequest);
            }
        }

        // Order -> AdminOrderDTO，并查出用户名
        List<AdminOrderDTO> dtoList = orderPage
                .map(order -> {
                    Long userId = order.getUserId();
                    AppUser user = userRepository.findById(userId).orElse(null);
                    String username = (user != null ? user.getUsername() : ("用户(" + userId + ")"));

                    return new AdminOrderDTO(
                            order.getId(),
                            userId,
                            username,
                            order.getTotalAmount(),
                            order.getPayAmount(),
                            order.getStatus(),
                            order.getCreatedAt(),
                            order.getDeliverySlot()   // 新增
                    );
                })
                .getContent();

        return new PageResponse<>(
                dtoList,
                orderPage.getTotalElements(),
                orderPage.getTotalPages(),
                orderPage.getNumber(),
                orderPage.getSize()
        );
    }

    /**
     * 前端传的是字符串状态，这里转成数据库里的整数状态码：
     * 订单状态：0=待支付，1=已支付，2=已发货，3=已完成，4=已取消
     */
    private Integer mapStatusStringToCode(String status) {
        return switch (status) {
            case "PENDING_PAYMENT" -> 0;
            case "PAID" -> 1;
            case "SHIPPED" -> 2;
            case "COMPLETED" -> 3;
            case "CANCELLED" -> 4;
            default -> throw new BusinessException("不支持的订单状态：" + status);
        };
    }

    /**
     * 管理员发货：1(已支付) -> 2(已发货)
     */
    @Transactional
    public void shipOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

        if (order.getStatus() != 1) { // 1 = 已支付
            throw new BusinessException("只有已支付的订单才能发货");
        }

        order.setStatus(2); // 2 = 已发货
        orderRepository.save(order);
    }

    /**
     * 管理员查看订单详情（不限制订单归属）
     * 复用用户端的 DTO 结构
     */
    public OrderDetailDTO getOrderDetail(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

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

        // 解析地址快照 JSON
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

        return new OrderDetailDTO(
                order.getId(),
                order.getTotalAmount(),
                order.getPayAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getDeliverySlot(),      // 新增
                detailItems,
                receiver,
                phone,
                fullAddress
        );
    }
}