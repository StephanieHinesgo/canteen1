import http from './http';

export interface LoginRequest {
username: string;
password: string;
}

export interface LoginResponse {
token: string | null;
userId: number;
username: string;
role: string;
}

export interface ApiResponse<T> {
code: number;
message: string;
data: T;
}

export function login(data: LoginRequest) {
  return http.post<ApiResponse<LoginResponse>>('/api/auth/login', data);
}

export function register(data: LoginRequest) {
  return http.post<ApiResponse<null>>('/api/auth/register', data);
}

export function getCurrentUser() {
  return http.get<ApiResponse<LoginResponse>>('/api/auth/me');
}