import http from './http';
import type { ApiResponse } from './auth';
import type { PageResponse } from './product';

export interface AdminUser {
id: number;
username: string;
role: string;
status: boolean;
createdAt: string;
}

export function getAdminUsers(params: {
  page?: number;
  size?: number;
  status?: boolean;
  role?: string;
}) {
  return http.get<ApiResponse<PageResponse<AdminUser>>>('/api/admin/users', {
    params,
  });
}

export function enableUser(userId: number) {
  return http.post<ApiResponse<null>>(`/api/admin/users/${userId}/enable`);
}

export function disableUser(userId: number) {
  return http.post<ApiResponse<null>>(`/api/admin/users/${userId}/disable`);
}