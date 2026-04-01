import http from './http';
import type { ApiResponse } from './product';

export interface AdminProductImage {
id: number;
productId: number;
url: string;
sortOrder: number;
}

export interface AdminProductImageRequest {
url: string;
sortOrder: number;
}

export function getImagesByProduct(productId: number) {
  return http.get<ApiResponse<AdminProductImage[]>>(`/api/admin/products/${productId}/images`);
}

export function createImage(productId: number, payload: AdminProductImageRequest) {
  return http.post<ApiResponse<AdminProductImage>>(`/api/admin/products/${productId}/images`, payload);
}

export function updateImage(imageId: number, payload: AdminProductImageRequest) {
  return http.put<ApiResponse<AdminProductImage>>(`/api/admin/images/${imageId}`, payload);
}

export function deleteImage(imageId: number) {
  return http.delete<ApiResponse<null>>(`/api/admin/images/${imageId}`);
}

export function setImageAsCover(productId: number, imageId: number) {
  return http.post<ApiResponse<null>>(
    `/api/admin/products/${productId}/images/${imageId}/set-cover`
  );
}