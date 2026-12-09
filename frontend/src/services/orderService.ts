import type { ApiResponse } from '../types/api';
import type { PagedResponse } from '../types/catalog';
import type {
  CheckoutSummaryDto,
  DeliveryOptionCode,
  InvoiceDto,
  OrderDetailDto,
  OrderSummaryDto,
  PlaceOrderRequest,
} from '../types/order';
import { apiClient } from './apiClient';

export async function fetchCheckoutSummary(payload: {
  addressId?: number | null;
  deliveryOption: DeliveryOptionCode;
  couponCode?: string;
}): Promise<CheckoutSummaryDto> {
  const { data } = await apiClient.post<ApiResponse<CheckoutSummaryDto>>(
    '/checkout/summary',
    payload
  );
  return data.data;
}

export async function placeOrder(payload: PlaceOrderRequest): Promise<OrderDetailDto> {
  const { data } = await apiClient.post<ApiResponse<OrderDetailDto>>('/checkout/orders', payload);
  return data.data;
}

export async function fetchOrders(page = 0, size = 10): Promise<PagedResponse<OrderSummaryDto>> {
  const { data } = await apiClient.get<ApiResponse<PagedResponse<OrderSummaryDto>>>('/orders', {
    params: { page, size },
  });
  return data.data;
}

export async function fetchOrderDetail(orderReference: string): Promise<OrderDetailDto> {
  const { data } = await apiClient.get<ApiResponse<OrderDetailDto>>(`/orders/${orderReference}`);
  return data.data;
}

export async function completePendingOrderPayment(
  orderReference: string,
  payload?: { simulateOutcome?: 'SUCCESS' | 'FAILURE'; sandboxVpa?: string; cardLast4Label?: string }
): Promise<OrderDetailDto> {
  const { data } = await apiClient.post<ApiResponse<OrderDetailDto>>(
    `/orders/${orderReference}/complete-payment`,
    payload ?? { simulateOutcome: 'SUCCESS' }
  );
  return data.data;
}

export async function cancelCustomerOrder(
  orderReference: string,
  reason: string
): Promise<OrderDetailDto> {
  const { data } = await apiClient.post<ApiResponse<OrderDetailDto>>(
    `/orders/${orderReference}/cancel`,
    { reason }
  );
  return data.data;
}

export async function requestOrderReturn(
  orderReference: string,
  payload: { reason: string; comments?: string }
): Promise<OrderDetailDto> {
  const { data } = await apiClient.post<ApiResponse<OrderDetailDto>>(
    `/orders/${orderReference}/return`,
    payload
  );
  return data.data;
}

export async function fetchOrderInvoice(orderReference: string): Promise<InvoiceDto> {
  const { data } = await apiClient.get<ApiResponse<InvoiceDto>>(
    `/orders/${orderReference}/invoice`
  );
  return data.data;
}

export async function downloadOrderInvoiceBlob(orderReference: string): Promise<Blob> {
  const { data } = await apiClient.get<Blob>(`/orders/${orderReference}/invoice/download`, {
    responseType: 'blob',
  });
  return data;
}
