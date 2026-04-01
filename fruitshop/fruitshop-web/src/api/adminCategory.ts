import http from './http';
import type { ApiResponse } from './product';

export interface AdminCategory {
id: number;
parentId: number | null;
name: string;
sortOrder: number;
status: boolean;
createdAt: string;
}

export interface AdminCategoryRequest {
parentId: number | null;
name: string;
sortOrder: number;
status: boolean;
}

export function getAdminCategories() {
  return http.get<ApiResponse<AdminCategory[]>>('/api/admin/categories');
}

export function createCategory(payload: AdminCategoryRequest) {
  return http.post<ApiResponse<AdminCategory>>('/api/admin/categories', payload);
}

export function updateCategory(id: number, payload: AdminCategoryRequest) {
  return http.put<ApiResponse<AdminCategory>>(`/api/admin/categories/${id}`, payload);
}