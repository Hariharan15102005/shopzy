import axios, { type InternalAxiosRequestConfig } from 'axios';
import type { ApiResponse } from '../types/api';
import type { AuthResponse } from '../types/auth';

const baseURL =
  import.meta.env.VITE_API_BASE_URL && import.meta.env.VITE_API_BASE_URL.trim().length > 0
    ? import.meta.env.VITE_API_BASE_URL.trim()
    : '/api/v1';

// In-memory access token storage only (never persisted to localStorage/sessionStorage or URLs)
let inMemoryAccessToken: string | null = null;
let refreshInFlight: Promise<AuthResponse> | null = null;

type SessionCallbacks = {
  onRefreshed?: (session: AuthResponse) => void;
  onExpired?: () => void;
};

let sessionCallbacks: SessionCallbacks = {};

export function setAccessToken(token: string | null): void {
  inMemoryAccessToken = token;
}

export function getAccessToken(): string | null {
  return inMemoryAccessToken;
}

export function registerSessionCallbacks(callbacks: SessionCallbacks): void {
  sessionCallbacks = callbacks;
}

export const apiClient = axios.create({
  baseURL,
  timeout: 10000,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
  },
});

const AUTH_NO_REFRESH_PATHS = [
  '/auth/login',
  '/auth/register',
  '/auth/refresh',
  '/auth/logout',
  '/auth/forgot-password',
  '/auth/reset-password',
];

function shouldSkipRefresh(url?: string): boolean {
  if (!url) return false;
  return AUTH_NO_REFRESH_PATHS.some((path) => url.includes(path));
}

export async function performSingleFlightRefresh(): Promise<AuthResponse> {
  if (!refreshInFlight) {
    refreshInFlight = apiClient
      .post<ApiResponse<AuthResponse>>('/auth/refresh')
      .then((res) => {
        const session = res.data.data;
        setAccessToken(session.accessToken);
        sessionCallbacks.onRefreshed?.(session);
        return session;
      })
      .catch((err) => {
        setAccessToken(null);
        sessionCallbacks.onExpired?.();
        throw err;
      })
      .finally(() => {
        refreshInFlight = null;
      });
  }
  return refreshInFlight;
}

apiClient.interceptors.request.use((config) => {
  if (!config.headers['X-Correlation-ID'] && typeof crypto !== 'undefined' && crypto.randomUUID) {
    config.headers['X-Correlation-ID'] = crypto.randomUUID();
  }
  if (inMemoryAccessToken && !config.headers.Authorization) {
    config.headers.Authorization = `Bearer ${inMemoryAccessToken}`;
  }
  return config;
});

interface RetryableRequestConfig extends InternalAxiosRequestConfig {
  _retry?: boolean;
}

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config as RetryableRequestConfig | undefined;
    if (
      error.response?.status === 401 &&
      originalRequest &&
      !originalRequest._retry &&
      !shouldSkipRefresh(originalRequest.url)
    ) {
      originalRequest._retry = true;
      try {
        const refreshed = await performSingleFlightRefresh();
        originalRequest.headers.Authorization = `Bearer ${refreshed.accessToken}`;
        return apiClient(originalRequest);
      } catch (refreshErr) {
        return Promise.reject(refreshErr);
      }
    }
    return Promise.reject(error);
  }
);
