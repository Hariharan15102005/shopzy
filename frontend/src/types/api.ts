export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
  correlationId: string | null;
}

export interface ApiErrorResponse {
  success: false;
  status: number;
  error: string;
  message: string;
  path: string;
  timestamp: string;
  correlationId: string | null;
  fieldErrors: Record<string, string> | null;
}

export interface SystemHealth {
  status: 'UP' | 'DEGRADED' | string;
  application: string;
  tagline: string;
  environment: string;
  databaseStatus: 'UP' | 'DOWN' | string;
  databaseProduct: string;
  version: string;
  timestamp: string;
}
