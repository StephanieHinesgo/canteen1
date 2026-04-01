import http from './http';

export interface Product {
id: number;
name: string;
description: string;
price: number;
coverUrl: string | null;
}

export interface ApiResponse<T> {
code: number;
message: string;
data: T;
}

export interface PageResponse<T> {
content: T[];
totalElements: number;
totalPages: number;
page: number;
size: number;
}

export interface Category {
id: number;
parentId: number | null;
name: string;
sortOrder: number;
status: boolean;
}

export interface ProductDetail {
id: number;
name: string;
description: string;
price: number;
coverUrl: string | null;
images: string[];
skus: {
id: number;
skuName: string;
price: number;
stock: number;
}[];
}

export function fetchProducts() {
  // 旧接口（不分页），先保留，方便你在其它地方用
  return http.get<ApiResponse<Product[]>>('/api/products');
}

// 新：带分页和筛选
export function searchProducts(params: {
  page?: number;
  size?: number;
  keyword?: string;
  categoryId?: number | null;
}) {
  return http.get<ApiResponse<PageResponse<Product>>>('/api/products/search', {
    params,
  });
}

export function fetchProductDetail(id: number) {
  return http.get<ApiResponse<Product>>(`/api/products/${id}`);
}

export function fetchCategories() {
  return http.get<ApiResponse<Category[]>>('/api/categories');
}

export function fetchProductFullDetail(id: number) {
  return http.get<ApiResponse<ProductDetail>>(`/api/products/${id}/detail`);
}