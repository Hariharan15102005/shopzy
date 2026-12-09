import type { ApiResponse } from '../types/api';
import type {
  AuthResponse,
  ForgotPasswordRequest,
  ForgotPasswordResponse,
  LoginRequest,
  RegisterRequest,
  ResetPasswordRequest,
} from '../types/auth';
import { apiClient, performSingleFlightRefresh } from './apiClient';

export async function registerUser(payload: RegisterRequest): Promise<AuthResponse> {
  const { data } = await apiClient.post<ApiResponse<AuthResponse>>('/auth/register', payload);
  return data.data;
}

export async function loginUser(payload: LoginRequest): Promise<AuthResponse> {
  const { data } = await apiClient.post<ApiResponse<AuthResponse>>('/auth/login', payload);
  return data.data;
}

export async function refreshSession(): Promise<AuthResponse> {
  return performSingleFlightRefresh();
}

export async function logoutUser(): Promise<void> {
  await apiClient.post<ApiResponse<null>>('/auth/logout');
}

export async function logoutAllDevices(): Promise<void> {
  await apiClient.post<ApiResponse<null>>('/auth/logout-all');
}

export async function requestPasswordReset(
  payload: ForgotPasswordRequest
): Promise<ForgotPasswordResponse> {
  const { data } = await apiClient.post<ApiResponse<ForgotPasswordResponse>>(
    '/auth/forgot-password',
    payload
  );
  return data.data;
}

export async function resetPasswordWithCode(payload: ResetPasswordRequest): Promise<string> {
  const { data } = await apiClient.post<ApiResponse<null>>('/auth/reset-password', payload);
  return data.message;
}
