import type { ApiResponse } from '../types/api';
import type { PagedResponse } from '../types/catalog';
import type { OrderDetailDto, OrderSummaryDto } from '../types/order';
import type { CouponDto, InventoryDto } from '../types/shop';
import type {
  AdminBrandDto,
  AdminCategoryDto,
  AdminCustomerDto,
  AdminDashboardDto,
  AdminProductDto,
  AdminRefundDto,
  AdminReportSummaryDto,
  AdminReturnDto,
  AdminReviewDto,
  AuditLogDto,
  InventoryTransactionDto,
  PromotionDto,
  SalesAnalyticsDto,
  StoreSettingDto,
} from '../types/admin';
import { apiClient } from './apiClient';

export async function fetchAdminDashboard(): Promise<AdminDashboardDto> {
  const { data } = await apiClient.get<ApiResponse<AdminDashboardDto>>('/admin/dashboard');
  return data.data;
}

export async function fetchAdminAnalytics(): Promise<SalesAnalyticsDto> {
  const { data } = await apiClient.get<ApiResponse<SalesAnalyticsDto>>('/admin/analytics');
  return data.data;
}

export async function fetchAdminReports(): Promise<AdminReportSummaryDto> {
  const { data } = await apiClient.get<ApiResponse<AdminReportSummaryDto>>('/admin/reports');
  return data.data;
}

export async function downloadAdminOrdersCsv(): Promise<Blob> {
  const { data } = await apiClient.get<Blob>('/admin/reports/orders/export', {
    responseType: 'blob',
  });
  return data;
}

// Products
export async function fetchAdminProducts(params: {
  q?: string;
  activeOnly?: boolean;
  page?: number;
  size?: number;
}): Promise<PagedResponse<AdminProductDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<AdminProductDto>>>(
    '/admin/products',
    { params }
  );
  return data.data;
}

export async function createAdminProduct(payload: Record<string, unknown>): Promise<AdminProductDto> {
  const { data } = await apiClient.post<ApiResponse<AdminProductDto>>('/admin/products', payload);
  return data.data;
}

export async function updateAdminProduct(
  id: number,
  payload: Record<string, unknown>
): Promise<AdminProductDto> {
  const { data } = await apiClient.put<ApiResponse<AdminProductDto>>(
    `/admin/products/${id}`,
    payload
  );
  return data.data;
}

export async function toggleAdminProductStatus(
  id: number,
  active: boolean
): Promise<AdminProductDto> {
  const { data } = await apiClient.patch<ApiResponse<AdminProductDto>>(
    `/admin/products/${id}/status`,
    null,
    { params: { active } }
  );
  return data.data;
}

// Categories
export async function fetchAdminCategories(): Promise<AdminCategoryDto[]> {
  const { data } = await apiClient.get<ApiResponse<AdminCategoryDto[]>>('/admin/categories');
  return data.data;
}

export async function createAdminCategory(
  payload: Record<string, unknown>
): Promise<AdminCategoryDto> {
  const { data } = await apiClient.post<ApiResponse<AdminCategoryDto>>('/admin/categories', payload);
  return data.data;
}

export async function updateAdminCategory(
  id: number,
  payload: Record<string, unknown>
): Promise<AdminCategoryDto> {
  const { data } = await apiClient.put<ApiResponse<AdminCategoryDto>>(
    `/admin/categories/${id}`,
    payload
  );
  return data.data;
}

// Brands
export async function fetchAdminBrands(): Promise<AdminBrandDto[]> {
  const { data } = await apiClient.get<ApiResponse<AdminBrandDto[]>>('/admin/brands');
  return data.data;
}

export async function createAdminBrand(payload: Record<string, unknown>): Promise<AdminBrandDto> {
  const { data } = await apiClient.post<ApiResponse<AdminBrandDto>>('/admin/brands', payload);
  return data.data;
}

export async function updateAdminBrand(
  id: number,
  payload: Record<string, unknown>
): Promise<AdminBrandDto> {
  const { data } = await apiClient.put<ApiResponse<AdminBrandDto>>(`/admin/brands/${id}`, payload);
  return data.data;
}

// Inventory
export async function fetchAdminInventory(params: {
  lowStockOnly?: boolean;
  page?: number;
  size?: number;
}): Promise<PagedResponse<InventoryDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<InventoryDto>>>(
    '/admin/inventory',
    { params }
  );
  return data.data;
}

export async function adjustAdminInventory(
  productId: number,
  payload: { delta: number; lowStockThreshold?: number; notes?: string }
): Promise<InventoryDto> {
  const { data } = await apiClient.post<ApiResponse<InventoryDto>>(
    `/admin/inventory/${productId}/adjust`,
    payload
  );
  return data.data;
}

export async function fetchInventoryTransactions(
  productId: number,
  page = 0,
  size = 15
): Promise<PagedResponse<InventoryTransactionDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<InventoryTransactionDto>>>(
    `/admin/inventory/${productId}/transactions`,
    { params: { page, size } }
  );
  return data.data;
}

// Orders
export async function fetchAdminOrders(params: {
  status?: string;
  q?: string;
  page?: number;
  size?: number;
}): Promise<PagedResponse<OrderSummaryDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<OrderSummaryDto>>>(
    '/admin/orders',
    { params }
  );
  return data.data;
}

export async function updateAdminOrderStatus(
  orderReference: string,
  nextStatus: string,
  trackingNotes?: string
): Promise<OrderDetailDto> {
  const { data } = await apiClient.patch<ApiResponse<OrderDetailDto>>(
    `/admin/orders/${orderReference}/status`,
    { nextStatus, trackingNotes }
  );
  return data.data;
}

// Customers
export async function fetchAdminCustomers(params: {
  q?: string;
  page?: number;
  size?: number;
}): Promise<PagedResponse<AdminCustomerDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<AdminCustomerDto>>>(
    '/admin/customers',
    { params }
  );
  return data.data;
}

export async function updateAdminCustomerStatus(
  id: number,
  payload: { enabled: boolean; accountLocked: boolean }
): Promise<AdminCustomerDto> {
  const { data } = await apiClient.patch<ApiResponse<AdminCustomerDto>>(
    `/admin/customers/${id}/status`,
    payload
  );
  return data.data;
}

export async function updateAdminCustomerRoles(
  id: number,
  roles: string[]
): Promise<AdminCustomerDto> {
  const { data } = await apiClient.patch<ApiResponse<AdminCustomerDto>>(
    `/admin/customers/${id}/roles`,
    { roles }
  );
  return data.data;
}

// Reviews
export async function fetchAdminReviews(params: {
  status?: string;
  q?: string;
  page?: number;
  size?: number;
}): Promise<PagedResponse<AdminReviewDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<AdminReviewDto>>>(
    '/admin/reviews',
    { params }
  );
  return data.data;
}

export async function moderateAdminReview(
  id: number,
  status: string,
  moderationNotes?: string
): Promise<AdminReviewDto> {
  const { data } = await apiClient.patch<ApiResponse<AdminReviewDto>>(
    `/admin/reviews/${id}/moderate`,
    { status, moderationNotes }
  );
  return data.data;
}

// Coupons
export async function fetchAdminCoupons(): Promise<CouponDto[]> {
  const { data } = await apiClient.get<ApiResponse<CouponDto[]>>('/admin/coupons');
  return data.data;
}

export async function createAdminCoupon(payload: Record<string, unknown>): Promise<CouponDto> {
  const { data } = await apiClient.post<ApiResponse<CouponDto>>('/admin/coupons', payload);
  return data.data;
}

export async function toggleAdminCoupon(id: number): Promise<CouponDto> {
  const { data } = await apiClient.patch<ApiResponse<CouponDto>>(`/admin/coupons/${id}/toggle`);
  return data.data;
}

// Promotions
export async function fetchAdminPromotions(): Promise<PromotionDto[]> {
  const { data } = await apiClient.get<ApiResponse<PromotionDto[]>>('/admin/promotions');
  return data.data;
}

export async function createAdminPromotion(
  payload: Record<string, unknown>
): Promise<PromotionDto> {
  const { data } = await apiClient.post<ApiResponse<PromotionDto>>('/admin/promotions', payload);
  return data.data;
}

export async function toggleAdminPromotion(id: number): Promise<PromotionDto> {
  const { data } = await apiClient.patch<ApiResponse<PromotionDto>>(
    `/admin/promotions/${id}/toggle`
  );
  return data.data;
}

// Returns & Refunds
export async function fetchAdminReturns(params: {
  status?: string;
  page?: number;
  size?: number;
}): Promise<PagedResponse<AdminReturnDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<AdminReturnDto>>>(
    '/admin/returns',
    { params }
  );
  return data.data;
}

export async function processAdminReturn(
  returnReference: string,
  status: string,
  notes?: string
): Promise<AdminReturnDto> {
  const { data } = await apiClient.patch<ApiResponse<AdminReturnDto>>(
    `/admin/returns/${returnReference}/process`,
    { status, notes }
  );
  return data.data;
}

export async function fetchAdminRefunds(page = 0, size = 12): Promise<PagedResponse<AdminRefundDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<AdminRefundDto>>>(
    '/admin/refunds',
    { params: { page, size } }
  );
  return data.data;
}

export async function issueAdminRefund(orderReference: string, notes?: string): Promise<void> {
  await apiClient.post(`/admin/refunds/${orderReference}/issue`, null, { params: { notes } });
}

// Settings & Audit Logs
export async function fetchAdminSettings(): Promise<StoreSettingDto[]> {
  const { data } = await apiClient.get<ApiResponse<StoreSettingDto[]>>('/admin/settings');
  return data.data;
}

export async function updateAdminSettings(
  settings: { settingKey: string; settingValue: string }[]
): Promise<StoreSettingDto[]> {
  const { data } = await apiClient.put<ApiResponse<StoreSettingDto[]>>('/admin/settings', {
    settings,
  });
  return data.data;
}

export async function fetchAdminAuditLogs(params: {
  entityType?: string;
  q?: string;
  page?: number;
  size?: number;
}): Promise<PagedResponse<AuditLogDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<AuditLogDto>>>(
    '/admin/audit-logs',
    { params }
  );
  return data.data;
}
