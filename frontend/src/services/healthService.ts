import { apiClient } from './apiClient';
import type { ApiResponse, SystemHealth } from '../types/api';

export async function fetchSystemHealth(): Promise<ApiResponse<SystemHealth>> {
  const response = await apiClient.get<ApiResponse<SystemHealth>>('/health');
  return response.data;
}
