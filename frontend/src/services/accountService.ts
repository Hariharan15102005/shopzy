import type { ApiResponse } from '../types/api';
import type {
  Address,
  AddressRequest,
  AdminOverview,
  ChangePasswordRequest,
  UpdateProfileRequest,
  UserProfile,
} from '../types/auth';
import { apiClient } from './apiClient';

export async function fetchMyProfile(): Promise<UserProfile> {
  const { data } = await apiClient.get<ApiResponse<UserProfile>>('/users/me');
  return data.data;
}

export async function updateMyProfile(payload: UpdateProfileRequest): Promise<UserProfile> {
  const { data } = await apiClient.put<ApiResponse<UserProfile>>('/users/me', payload);
  return data.data;
}

export async function changeMyPassword(payload: ChangePasswordRequest): Promise<string> {
  const { data } = await apiClient.put<ApiResponse<null>>('/users/me/password', payload);
  return data.message;
}

export async function fetchMyAddresses(): Promise<Address[]> {
  const { data } = await apiClient.get<ApiResponse<Address[]>>('/addresses');
  return data.data;
}

export async function createAddress(payload: AddressRequest): Promise<Address> {
  const { data } = await apiClient.post<ApiResponse<Address>>('/addresses', payload);
  return data.data;
}

export async function updateAddress(addressId: number, payload: AddressRequest): Promise<Address> {
  const { data } = await apiClient.put<ApiResponse<Address>>(`/addresses/${addressId}`, payload);
  return data.data;
}

export async function setDefaultAddress(addressId: number): Promise<Address> {
  const { data } = await apiClient.patch<ApiResponse<Address>>(`/addresses/${addressId}/default`);
  return data.data;
}

export async function deleteAddress(addressId: number): Promise<void> {
  await apiClient.delete<ApiResponse<null>>(`/addresses/${addressId}`);
}

export async function fetchAdminOverview(): Promise<AdminOverview> {
  const { data } = await apiClient.get<ApiResponse<AdminOverview>>('/admin/overview');
  return data.data;
}
