package com.fruitshop.cart.controller;

import com.fruitshop.cart.dto.CartCheckoutRequest;
import com.fruitshop.cart.dto.CartItemDTO;
import com.fruitshop.cart.dto.CartUpdateQuantityRequest;
import com.fruitshop.cart.service.CartService;
import com.fruitshop.common.api.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * 加入购物车：
     * - 列表页：POST /api/cart/add?productId=1&quantity=1
     * - 详情页：POST /api/cart/add?productId=1&skuId=11&quantity=1
     */
    @PostMapping("/add")
    public ApiResponse<Void> addToCart(
            @RequestParam("productId") Long productId,
            @RequestParam(value = "skuId", required = false) Long skuId,
            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity
    ) {
        cartService.addToCart(productId, skuId, quantity);
        return ApiResponse.success(null);
    }

    /**
     * 查看购物车：GET /api/cart/my
     */
    @GetMapping("/my")
    public ApiResponse<List<CartItemDTO>> myCart() {
        return ApiResponse.success(cartService.listMyCart());
    }

    /**
     * 删除购物车项：DELETE /api/cart/item/{id}
     */
    @DeleteMapping("/item/{id}")
    public ApiResponse<Void> deleteItem(@PathVariable("id") Long id) {
        cartService.removeItem(id);
        return ApiResponse.success(null);
    }

    /**
     * 批量勾选 / 取消勾选：
     * POST /api/cart/checked?checked=true
     * body: [1,2,3]  // cart_item 的 id 列表
     */
    @PostMapping("/checked")
    public ApiResponse<Void> updateChecked(
            @RequestParam("checked") boolean checked,
            @RequestBody List<Long> ids
    ) {
        cartService.updateChecked(ids, checked);
        return ApiResponse.success(null);
    }

    /**
     * 修改购物车数量：POST /api/cart/quantity
     * body: { "id": 1, "quantity": 3 }
     */
    @PostMapping("/quantity")
    public ApiResponse<Void> updateQuantity(@RequestBody CartUpdateQuantityRequest req) {
        cartService.updateQuantity(req.getId(), req.getQuantity());
        return ApiResponse.success(null);
    }

    /**
     * 结算：POST /api/cart/checkout
     * body: { "addressId": 1 }
     * 返回新订单的 ID
     */
    @PostMapping("/checkout")
    public ApiResponse<Long> checkout(@RequestBody CartCheckoutRequest req) {
        return ApiResponse.success(cartService.checkout(req));
    }
}