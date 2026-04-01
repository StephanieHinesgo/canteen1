import http from './http';
import type { ApiResponse } from './product';

export interface Review {
id: number;
userId: number;
productId: number;
rating: number;
content: string;
createdAt: string;
}

export interface ReviewCreateRequest {
orderId: number;
orderItemId: number;
productId: number;
rating: number;
content: string;
}

// 创建评论
export function createReview(data: ReviewCreateRequest) {
  return http.post<ApiResponse<null>>('/api/reviews', data);
}

// 某商品的评论列表 —— 你原来叫这个名字也没关系
export function fetchReviewsByProduct(productId: number) {
  return http.get<ApiResponse<Review[]>>(`/api/reviews/product/${productId}`);
}

// 给 ProductDetail.vue 用的别名，保持原有调用不改
export function fetchProductReviews(productId: number) {
  return fetchReviewsByProduct(productId);
}