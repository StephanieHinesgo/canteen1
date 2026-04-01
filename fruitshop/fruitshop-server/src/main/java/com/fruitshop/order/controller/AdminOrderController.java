package com.fruitshop.order.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.common.api.PageResponse;
import com.fruitshop.order.dto.AdminOrderDTO;
import com.fruitshop.order.dto.OrderDetailDTO;
import com.fruitshop.order.service.AdminOrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    public AdminOrderController(AdminOrderService adminOrderService) {
        this.adminOrderService = adminOrderService;
    }

    /**
     * 管理员查询订单列表（分页）
     */
    @GetMapping
    public ApiResponse<PageResponse<AdminOrderDTO>> searchOrders(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        PageResponse<AdminOrderDTO> result = adminOrderService.searchOrders(page, size, status, keyword);
        return ApiResponse.success(result);
    }

    /**
     * 管理员发货
     */
    @PostMapping("/{orderId}/ship")
    public ApiResponse<Void> ship(@PathVariable("orderId") Long orderId) {
        adminOrderService.shipOrder(orderId);
        return ApiResponse.success(null);
    }

    /**
     * 管理员查看订单详情
     */
    @GetMapping("/{orderId}")
    public ApiResponse<OrderDetailDTO> detail(@PathVariable("orderId") Long orderId) {
        OrderDetailDTO dto = adminOrderService.getOrderDetail(orderId);
        return ApiResponse.success(dto);
    }
}