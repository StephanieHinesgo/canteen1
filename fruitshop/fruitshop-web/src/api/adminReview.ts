import http from './http';
import type { ApiResponse } from './product';

export interface AdminReview {
id: number;
productId: number;
productName?: string | null;
userId: number;
rating: number;
content: string;
status: number; // 0=正常,1=隐藏
createdAt: string;
}

export interface ReviewPageResponse {
content: AdminReview[];
totalElements: number;
totalPages: number;
page: number;
size: number;
}

export function fetchAdminReviews(params: {
  page?: number;
  size?: number;
  productId?: number;
  userId?: number;
  rating?: number;
  status?: number;
}) {
  return http.get<ApiResponse<ReviewPageResponse>>('/api/admin/reviews', { params });
}

export function updateReviewStatus(id: number, status: number) {
  return http.put<ApiResponse<null>>(`/api/admin/reviews/${id}/status`, null, {
    params: { status },
  });
}