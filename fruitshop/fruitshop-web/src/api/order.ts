import http from './http';
import type { ApiResponse } from './product';

export interface OrderSummary {
id: number;
totalAmount: number;
payAmount: number;
status: number;
createdAt: string;
deliverySlot?: string | null; // 新增：期望送达时间段
}

export interface OrderItem {
orderItemId: number;
productId: number;
productName: string;
skuName: string | null;
quantity: number;
price: number;
}

export interface OrderDetail {
id: number;
totalAmount: number;
payAmount: number;
status: number;
createdAt: string;
deliverySlot?: string | null; // 新增
items: OrderItem[];
addressReceiver?: string | null;
addressPhone?: string | null;
addressFullAddress?: string | null;
}

export function fetchMyOrders() {
  return http.get<ApiResponse<OrderSummary[]>>('/api/orders/my');
}

export function fetchOrderDetail(id: number) {
  return http.get<ApiResponse<OrderDetail>>(`/api/orders/${id}`);
}

export function payOrder(id: number) {
  return http.post<ApiResponse<null>>(`/api/orders/${id}/pay`);
}

export function cancelOrder(id: number) {
  return http.post<ApiResponse<null>>(`/api/orders/${id}/cancel`);
}

// 用户确认收货
export function confirmOrder(id: number) {
  return http.post<ApiResponse<null>>(`/api/orders/${id}/confirm`);
}