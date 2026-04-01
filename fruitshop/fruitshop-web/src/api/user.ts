import http from './http';
import type { ApiResponse } from './auth';

export interface UpdateProfileRequest {
username: string;
}

export interface ChangePasswordRequest {
oldPassword: string;
newPassword: string;
}

export function updateProfile(data: UpdateProfileRequest) {
  return http.put<ApiResponse<null>>('/api/users/me/profile', data);
}

export function changePassword(data: ChangePasswordRequest) {
  return http.put<ApiResponse<null>>('/api/users/me/password', data);
}