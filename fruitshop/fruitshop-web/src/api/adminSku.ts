import http from './http';
import type { ApiResponse } from './product';

export interface AdminSku {
id: number;
productId: number;
skuName: string | null;
price: number;
stock: number;
status: boolean;
sortOrder: number;
}

export interface AdminSkuRequest {
skuName: string;
price: number;
stock: number;
status: boolean;
sortOrder: number;
}

export function getSkusByProduct(productId: number) {
  return http.get<ApiResponse<AdminSku[]>>(`/api/admin/products/${productId}/skus`);
}

export function createSku(productId: number, payload: AdminSkuRequest) {
  return http.post<ApiResponse<AdminSku>>(`/api/admin/products/${productId}/skus`, payload);
}

export function updateSku(skuId: number, payload: AdminSkuRequest) {
  return http.put<ApiResponse<AdminSku>>(`/api/admin/skus/${skuId}`, payload);
}