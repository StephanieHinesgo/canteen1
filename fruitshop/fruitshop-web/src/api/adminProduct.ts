import http from './http';
import type { ApiResponse, PageResponse } from './product';

export interface AdminProduct {
id: number;
name: string;
description: string;
price: number;
status: boolean;
categoryId: number;
coverUrl: string | null;
createdAt: string;
updatedAt: string;
}

export function getAdminProducts(params: {
  page?: number;
  size?: number;
  status?: boolean;
  keyword?: string;
}) {
  return http.get<ApiResponse<PageResponse<AdminProduct>>>('/api/admin/products', {
    params,
  });
}

export function enableProduct(id: number) {
  return http.post<ApiResponse<null>>(`/api/admin/products/${id}/enable`);
}

export function disableProduct(id: number) {
  return http.post<ApiResponse<null>>(`/api/admin/products/${id}/disable`);
}

// ====== 新增 / 编辑商品 ======

export interface AdminProductRequest {
  categoryId: number;
  name: string;
  description: string;
  price: number;
  status: boolean;
  coverUrl: string | null;
}

export function createProduct(payload: AdminProductRequest) {
  return http.post<ApiResponse<AdminProduct>>('/api/admin/products', payload);
}

export function updateProduct(id: number, payload: AdminProductRequest) {
  return http.put<ApiResponse<AdminProduct>>(`/api/admin/products/${id}`, payload);
}