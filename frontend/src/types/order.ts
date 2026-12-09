export type DeliveryOptionCode = 'STANDARD' | 'EXPRESS' | 'SAME_DAY';
export type PaymentMethodCode = 'COD' | 'UPI_SIMULATED' | 'CARD_SIMULATED';
export type SimulateOutcome = 'SUCCESS' | 'PENDING' | 'FAILURE';

export interface DeliveryOptionDto {
  code: DeliveryOptionCode;
  label: string;
  estimatedDays: number;
  fee: number;
  estimatedArrivalDate: string;
}

export interface CheckoutSummaryDto {
  readyForCheckout: boolean;
  stockIssues: string[];
  totalItemsCount: number;
  mrpTotal: number;
  productSavings: number;
  subtotal: number;
  appliedCouponCode: string | null;
  appliedCouponTitle: string | null;
  couponDiscount: number;
  couponNotice: string | null;
  deliveryOption: DeliveryOptionCode;
  shippingFee: number;
  taxRatePercent: number;
  taxAmount: number;
  grandTotal: number;
  deliveryOptions: DeliveryOptionDto[];
  livePaymentGatewayConfigured: boolean;
  simulatedPaymentsEnabled?: boolean;
  availablePaymentMethods?: PaymentMethodCode[];
}

export interface PlaceOrderRequest {
  addressId: number;
  deliveryOption: DeliveryOptionCode;
  paymentMethod: PaymentMethodCode;
  idempotencyKey: string;
  couponCode?: string;
  simulateOutcome?: SimulateOutcome;
  sandboxVpa?: string;
  cardLast4Label?: string;
}

export interface OrderItemDto {
  id: number;
  productId: number;
  sku: string;
  productName: string;
  productSlug: string;
  brandName: string;
  variantLabel: string | null;
  primaryImageUrl: string;
  unitPrice: number;
  originalUnitPrice: number;
  quantity: number;
  lineTotal: number;
}

export interface ShippingAddressSnapshotDto {
  fullName: string;
  phone: string;
  addressLine1: string;
  addressLine2: string | null;
  landmark: string | null;
  city: string;
  state: string;
  postalCode: string;
  country: string;
  addressType: string;
}

export interface OrderSummaryDto {
  id: number;
  orderReference: string;
  status: string;
  totalItemsCount: number;
  grandTotal: number;
  paymentMethod: string;
  paymentStatus: string;
  deliveryOption: DeliveryOptionCode;
  estimatedDeliveryDate: string | null;
  createdAt: string;
  items: OrderItemDto[];
}

export interface TrackingStepDto {
  key: string;
  label: string;
  description: string;
  completed: boolean;
  current: boolean;
  timestamp: string | null;
}

export interface OrderDetailDto {
  id: number;
  orderReference: string;
  status: string;
  deliveryOption: DeliveryOptionCode;
  paymentMethod: string;
  couponCode: string | null;
  mrpTotal: number;
  productSavings: number;
  subtotal: number;
  couponDiscount: number;
  shippingFee: number;
  taxRatePercent?: number;
  taxAmount: number;
  grandTotal: number;
  shippingAddress: ShippingAddressSnapshotDto;
  items: OrderItemDto[];
  payment: {
    paymentMethod: string;
    providerCode: string;
    gatewayConfigured: boolean;
    status: string;
    amount: number;
    currency: string;
    transactionReference: string;
    maskedInstrument: string | null;
    paidAt: string | null;
  } | null;
  shipment: {
    deliveryOption: string;
    carrierName: string;
    trackingNumber: string;
    status: string;
    estimatedDeliveryDate: string;
    shippedAt: string | null;
    outForDeliveryAt: string | null;
    deliveredAt: string | null;
    trackingNotes: string | null;
  } | null;
  trackingTimeline: TrackingStepDto[];
  returnRequest: {
    returnReference: string;
    reason: string;
    comments: string | null;
    status: string;
    requestedAt: string;
    resolvedAt: string | null;
  } | null;
  refunds: {
    refundReference: string;
    amount: number;
    status: string;
    reason: string;
    initiatedAt: string;
    processedAt: string | null;
  }[];
  cancellable: boolean;
  returnable: boolean;
  payable: boolean;
  cancellationReason: string | null;
  cancelledAt: string | null;
  deliveredAt: string | null;
  createdAt: string;
}

export interface InvoiceDto {
  invoiceNumber: string;
  orderReference: string;
  issuedAt: string;
  customerName: string;
  customerEmail: string;
  shippingAddress: ShippingAddressSnapshotDto;
  paymentMethod: string;
  paymentStatus: string;
  transactionReference: string | null;
  items: OrderItemDto[];
  subtotal: number;
  couponDiscount: number;
  shippingFee: number;
  taxRatePercent: number;
  taxAmount: number;
  grandTotal: number;
}
