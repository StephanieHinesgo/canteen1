import http from './http';
import type { ApiResponse } from './product';

export interface Address {
id: number;
receiver: string;
phone: string;
province: string | null;
city: string | null;
district: string | null;
detail: string;
isDefault: boolean;
}

export interface AddressSaveRequest {
receiver: string;
phone: string;
province?: string | null;
city?: string | null;
district?: string | null;
detail: string;
isDefault?: boolean;
}

export function fetchMyAddresses() {
  return http.get<ApiResponse<Address[]>>('/api/address/my');
}

export function createAddress(data: AddressSaveRequest) {
  return http.post<ApiResponse<null>>('/api/address', data);
}

export function updateAddress(id: number, data: AddressSaveRequest) {
  return http.put<ApiResponse<null>>(`/api/address/${id}`, data);
}

export function deleteAddress(id: number) {
  return http.delete<ApiResponse<null>>(`/api/address/${id}`);
}

export function setDefaultAddress(id: number) {
  return http.post<ApiResponse<null>>(`/api/address/${id}/default`);
}