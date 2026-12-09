import axios from 'axios';
import type { ApiErrorResponse } from '../types/api';

export interface ParsedApiError {
  message: string;
  status: number | null;
  fieldErrors: Record<string, string> | null;
}

export function parseApiError(error: unknown, fallback = 'Something went wrong. Please try again.'): ParsedApiError {
  if (axios.isAxiosError<ApiErrorResponse>(error)) {
    const data = error.response?.data;
    return {
      message: data?.message || error.message || fallback,
      status: error.response?.status ?? null,
      fieldErrors: data?.fieldErrors ?? null,
    };
  }
  if (error instanceof Error) {
    return { message: error.message || fallback, status: null, fieldErrors: null };
  }
  return { message: fallback, status: null, fieldErrors: null };
}
