import http from './http';
import type { ApiResponse } from './auth';
import type { PageResponse } from './product';

export interface AdminOrder {
id: number;
userId: number;
username: string;
totalAmount: number;
status: number; // 改成 number，后端返回的是 0~4
createdAt: string;
}

export function getAdminOrders(params: {
  page?: number;
  size?: number;
  status?: string;
  keyword?: string;
}) {
  return http.get<ApiResponse<PageResponse<AdminOrder>>>('/api/admin/orders', {
    params,
  });
}

export function shipOrder(orderId: number) {
  return http.post<ApiResponse<null>>(`/api/admin/orders/${orderId}/ship`);
}

// ====== 管理端订单详情 ======

export interface AdminOrderDetailItem {
  orderItemId: number;
  productId: number;
  productName: string;
  skuName: string | null;
  quantity: number;
  price: number;
}

export interface AdminOrderDetail {
  id: number;
  totalAmount: number;
  payAmount: number;
  status: number;
  createdAt: string;
  items: AdminOrderDetailItem[];
  addressReceiver: string | null;
  addressPhone: string | null;
  addressFullAddress: string | null;
}

export function getAdminOrderDetail(orderId: number) {
  return http.get<ApiResponse<AdminOrderDetail>>(`/api/admin/orders/${orderId}`);
}