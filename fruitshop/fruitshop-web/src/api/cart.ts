import http from './http';
import type { ApiResponse } from './product';

export interface CartItem {
id: number;
productId: number;
productName: string;
price: number;
quantity: number;
skuId?: number | null;
skuName?: string | null;
checked?: boolean | null;
// 餐别：由后端根据分类计算，BREAKFAST / LUNCH / DINNER
mealType?: 'BREAKFAST' | 'LUNCH' | 'DINNER' | null;
}

// 结算请求：地址 + 期望送达时间段
export interface CheckoutRequest {
addressId: number;
deliverySlot?: string;
}

export function addToCart(productId: number, quantity = 1, skuId?: number) {
  return http.post<ApiResponse<null>>('/api/cart/add', null, {
    params: { productId, quantity, skuId },
  });
}

export function fetchMyCart() {
  return http.get<ApiResponse<CartItem[]>>('/api/cart/my');
}

export function deleteCartItem(id: number) {
  return http.delete<ApiResponse<null>>(`/api/cart/item/${id}`);
}

export function updateCartChecked(ids: number[], checked: boolean) {
  return http.post<ApiResponse<null>>('/api/cart/checked', ids, {
    params: { checked },
  });
}

export function updateCartQuantity(id: number, quantity: number) {
  return http.post<ApiResponse<null>>('/api/cart/quantity', { id, quantity });
}

// 现在 checkout 需要传 addressId + 可选的 deliverySlot
export function checkout(data: CheckoutRequest) {
  return http.post<ApiResponse<number>>('/api/cart/checkout', data);
}