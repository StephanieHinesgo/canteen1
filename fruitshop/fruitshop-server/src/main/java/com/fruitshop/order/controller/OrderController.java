package com.fruitshop.order.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.order.dto.OrderDetailDTO;
import com.fruitshop.order.dto.OrderSummaryDTO;
import com.fruitshop.order.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 我的订单列表：GET /api/orders/my
     */
    @GetMapping("/my")
    public ApiResponse<List<OrderSummaryDTO>> myOrders() {
        return ApiResponse.success(orderService.listMyOrders());
    }

    /**
     * 订单详情：GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<OrderDetailDTO> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(orderService.getMyOrderDetail(id));
    }

    /**
     * 支付订单：POST /api/orders/{id}/pay
     */
    @PostMapping("/{id}/pay")
    public ApiResponse<Void> pay(@PathVariable("id") Long id) {
        orderService.payMyOrder(id);
        return ApiResponse.success(null);
    }

    /**
     * 取消订单：POST /api/orders/{id}/cancel
     */
    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable("id") Long id) {
        orderService.cancelMyOrder(id);
        return ApiResponse.success(null);
    }

    /**
     * 发货：POST /api/orders/{id}/ship
     * （目前不做权限校验，后续挪到管理员接口）
     */
    @PostMapping("/{id}/ship")
    public ApiResponse<Void> ship(@PathVariable("id") Long id) {
        orderService.shipOrder(id);
        return ApiResponse.success(null);
    }

    /**
     * 用户确认收货：POST /api/orders/{id}/confirm
     */
    @PostMapping("/{id}/confirm")
    public ApiResponse<Void> confirm(@PathVariable("id") Long id) {
        orderService.confirmReceive(id);
        return ApiResponse.success(null);
    }
}