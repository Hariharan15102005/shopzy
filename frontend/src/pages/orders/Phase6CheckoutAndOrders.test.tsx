import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { AuthProvider } from '../../context/AuthContext';
import { PreviewUiProvider } from '../../context/PreviewUiContext';
import { AppRoutes } from '../../routes/AppRoutes';
import * as accountService from '../../services/accountService';
import * as authService from '../../services/authService';
import * as catalogService from '../../services/catalogService';
import * as orderService from '../../services/orderService';
import * as shopService from '../../services/shopService';
import type { Address, AuthResponse } from '../../types/auth';
import type { CheckoutSummaryDto, OrderDetailDto } from '../../types/order';
import type { CartDto } from '../../types/shop';

const session: AuthResponse = {
  accessToken: 'jwt-buyer',
  tokenType: 'Bearer',
  expiresInSeconds: 900,
  user: {
    id: 10,
    fullName: 'Aarav Mehta',
    email: 'aarav@example.com',
    phone: '9876543210',
    emailVerified: false,
    roles: ['ROLE_CUSTOMER'],
    createdAt: '2026-12-08T10:00:00Z',
  },
};

const address: Address = {
  id: 1,
  fullName: 'Aarav Mehta',
  phone: '9876543210',
  addressLine1: 'Flat 402, Lotus Residency',
  addressLine2: 'Indiranagar',
  landmark: null,
  city: 'Bengaluru',
  state: 'Karnataka',
  postalCode: '560038',
  country: 'India',
  addressType: 'HOME',
  isDefault: true,
  updatedAt: '2026-12-08T10:00:00Z',
};

const cart: CartDto = {
  id: 1,
  items: [
    {
      id: 101,
      productId: 10,
      productSlug: 'apple-iphone-15-128gb-black',
      sku: 'ELEC-PHN-001',
      productName: 'Apple iPhone 15 (128GB, Black)',
      brandName: 'Apple',
      categorySlug: 'smartphones',
      primaryImageUrl: 'https://example.com/iphone.jpg',
      variantId: null,
      variantLabel: null,
      unitPrice: 69900,
      originalUnitPrice: 79900,
      lineTotal: 69900,
      quantity: 1,
      availableStock: 20,
      maxAllowedQuantity: 10,
      inStock: true,
      lowStock: false,
      stockStatus: 'IN_STOCK',
    },
  ],
  totalItemsCount: 1,
  mrpTotal: 79900,
  productSavings: 10000,
  subtotal: 69900,
  appliedCouponCode: null,
  appliedCouponTitle: null,
  couponDiscount: 0,
  couponNotice: null,
  shippingEstimate: 0,
  freeShippingThreshold: 499,
  grandTotal: 69900,
};

const summary: CheckoutSummaryDto = {
  readyForCheckout: true,
  stockIssues: [],
  totalItemsCount: 1,
  mrpTotal: 79900,
  productSavings: 10000,
  subtotal: 69900,
  appliedCouponCode: null,
  appliedCouponTitle: null,
  couponDiscount: 0,
  couponNotice: null,
  deliveryOption: 'STANDARD',
  shippingFee: 0,
  taxRatePercent: 18,
  taxAmount: 12582,
  grandTotal: 82482,
  deliveryOptions: [
    {
      code: 'STANDARD',
      label: 'Standard Delivery (3–5 days)',
      estimatedDays: 4,
      fee: 0,
      estimatedArrivalDate: '2026-12-12',
    },
    {
      code: 'EXPRESS',
      label: 'Express Delivery (1–2 days)',
      estimatedDays: 2,
      fee: 99,
      estimatedArrivalDate: '2026-12-10',
    },
  ],
  livePaymentGatewayConfigured: false,
};

const createdOrder: OrderDetailDto = {
  id: 500,
  orderReference: 'SHP-20261208-ABC123',
  status: 'CONFIRMED',
  deliveryOption: 'STANDARD',
  paymentMethod: 'CARD_SIMULATED',
  couponCode: null,
  mrpTotal: 79900,
  productSavings: 10000,
  subtotal: 69900,
  couponDiscount: 0,
  shippingFee: 0,
  taxRatePercent: 18,
  taxAmount: 12582,
  grandTotal: 82482,
  shippingAddress: {
    fullName: address.fullName,
    phone: address.phone,
    addressLine1: address.addressLine1,
    addressLine2: address.addressLine2,
    landmark: null,
    city: address.city,
    state: address.state,
    postalCode: address.postalCode,
    country: address.country,
    addressType: address.addressType,
  },
  items: [
    {
      id: 1,
      productId: 10,
      sku: 'ELEC-PHN-001',
      productName: 'Apple iPhone 15 (128GB, Black)',
      productSlug: 'apple-iphone-15-128gb-black',
      brandName: 'Apple',
      variantLabel: null,
      primaryImageUrl: 'https://example.com/iphone.jpg',
      unitPrice: 69900,
      originalUnitPrice: 79900,
      quantity: 1,
      lineTotal: 69900,
    },
  ],
  payment: {
    paymentMethod: 'CARD_SIMULATED',
    providerCode: 'SHOPZY_SANDBOX_CARD',
    gatewayConfigured: false,
    status: 'PAID',
    amount: 82482,
    currency: 'INR',
    transactionReference: 'CARD-SIM-123456',
    maskedInstrument: 'Sandbox Card •••• 4242',
    paidAt: '2026-12-08T12:00:00Z',
  },
  shipment: {
    deliveryOption: 'STANDARD',
    carrierName: 'SHOPZY Surface Express',
    trackingNumber: 'SHPZ-99887766',
    status: 'LABEL_CREATED',
    estimatedDeliveryDate: '2026-12-12',
    shippedAt: null,
    outForDeliveryAt: null,
    deliveredAt: null,
    trackingNotes: 'Order confirmed',
  },
  trackingTimeline: [
    {
      key: 'CONFIRMED',
      label: 'Order Confirmed',
      description: 'Order verified & inventory reserved',
      completed: true,
      current: true,
      timestamp: '2026-12-08T12:00:00Z',
    },
    {
      key: 'DELIVERED',
      label: 'Delivered',
      description: 'Delivered to shipping address',
      completed: false,
      current: false,
      timestamp: null,
    },
  ],
  returnRequest: null,
  refunds: [],
  cancellable: true,
  returnable: false,
  payable: false,
  cancellationReason: null,
  cancelledAt: null,
  deliveredAt: null,
  createdAt: '2026-12-08T12:00:00Z',
};

function renderWithRoute(initialEntry: string) {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <PreviewUiProvider>
          <MemoryRouter initialEntries={[initialEntry]}>
            <AppRoutes />
          </MemoryRouter>
        </PreviewUiProvider>
      </AuthProvider>
    </QueryClientProvider>
  );
}

describe('Phase 6 Multi-Step Checkout, Orders & Tracking UI', () => {
  beforeEach(() => {
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(session);
    vi.spyOn(catalogService, 'fetchCategories').mockResolvedValue([]);
    vi.spyOn(catalogService, 'fetchBrands').mockResolvedValue([]);
    vi.spyOn(catalogService, 'fetchProducts').mockResolvedValue({
      content: [],
      page: 0,
      size: 12,
      totalElements: 0,
      totalPages: 0,
      first: true,
      last: true,
    });
    vi.spyOn(shopService, 'fetchWishlist').mockResolvedValue({ id: 1, items: [], totalItems: 0 });
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('completes 4-step checkout and shows order confirmation without collecting card numbers or CVV', async () => {
    const user = userEvent.setup();
    vi.spyOn(shopService, 'fetchCart').mockResolvedValue(cart);
    vi.spyOn(accountService, 'fetchMyAddresses').mockResolvedValue([address]);
    vi.spyOn(orderService, 'fetchCheckoutSummary').mockResolvedValue(summary);
    vi.spyOn(orderService, 'placeOrder').mockResolvedValue(createdOrder);
    vi.spyOn(orderService, 'fetchOrderDetail').mockResolvedValue(createdOrder);

    renderWithRoute('/checkout');

    await waitFor(
      () => {
        expect(screen.getByRole('heading', { name: /1\. Select Delivery Address/i })).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    await user.click(screen.getByRole('button', { name: 'Continue to Delivery Options' }));
    expect(screen.getByRole('heading', { name: /2\. Choose Delivery Speed/i })).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Continue to Payment' }));
    expect(screen.getByRole('heading', { name: /3\. Select Payment Method/i })).toBeInTheDocument();

    // Select simulated Card option
    await user.click(screen.getByText('Card (Sandbox Simulation)'));
    expect(screen.getByText(/no card numbers or CVV collected/i)).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Review Order' }));
    expect(screen.getByRole('heading', { name: /4\. Review & Place Order/i })).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /^Place Order \(/i }));

    await waitFor(() => {
      expect(
        screen.getByRole('heading', { name: /Thank You! Your SHOPZY Order Is Confirmed/i })
      ).toBeInTheDocument();
      expect(screen.getAllByText(/SHP-20261208-ABC123/).length).toBeGreaterThan(0);
    });
  });

  it('renders order history, tracking timeline, and supports order cancellation', async () => {
    const user = userEvent.setup();
    vi.spyOn(shopService, 'fetchCart').mockResolvedValue({ ...cart, items: [], totalItemsCount: 0 });
    vi.spyOn(orderService, 'fetchOrders').mockResolvedValue({
      content: [
        {
          id: 500,
          orderReference: 'SHP-20261208-ABC123',
          status: 'CONFIRMED',
          totalItemsCount: 1,
          grandTotal: 82482,
          paymentMethod: 'CARD_SIMULATED',
          paymentStatus: 'PAID',
          deliveryOption: 'STANDARD',
          estimatedDeliveryDate: '2026-12-12',
          createdAt: '2026-12-08T12:00:00Z',
          items: createdOrder.items,
        },
      ],
      page: 0,
      size: 10,
      totalElements: 1,
      totalPages: 1,
      first: true,
      last: true,
    });
    vi.spyOn(orderService, 'fetchOrderDetail').mockResolvedValue(createdOrder);
    vi.spyOn(orderService, 'cancelCustomerOrder').mockResolvedValue({
      ...createdOrder,
      status: 'REFUNDED',
      cancellable: false,
      refunds: [
        {
          refundReference: 'REF-12345',
          amount: 82482,
          status: 'PROCESSED',
          reason: 'Order cancelled',
          initiatedAt: '2026-12-08T12:10:00Z',
          processedAt: '2026-12-08T12:10:00Z',
        },
      ],
    });

    renderWithRoute('/orders');

    await waitFor(
      () => {
        expect(screen.getByText('SHP-20261208-ABC123')).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    await user.click(screen.getByRole('button', { name: /View Details & Track/i }));

    await waitFor(() => {
      expect(screen.getByRole('heading', { name: 'Tracking Timeline' })).toBeInTheDocument();
      expect(screen.getByText('SHPZ-99887766')).toBeInTheDocument();
    });

    await user.click(screen.getByRole('button', { name: /Cancel Order/i }));
    await user.type(screen.getByLabelText('Reason for Cancellation'), 'Ordered wrong color');
    await user.click(screen.getByRole('button', { name: 'Confirm Cancellation' }));

    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /Order Status: REFUNDED/i })).toBeInTheDocument();
      expect(screen.getByText(/REF-12345/)).toBeInTheDocument();
    });
  });

  it('hides simulated UPI and Card methods when simulatedPaymentsEnabled is false', async () => {
    const user = userEvent.setup();
    vi.spyOn(shopService, 'fetchCart').mockResolvedValue(cart);
    vi.spyOn(accountService, 'fetchMyAddresses').mockResolvedValue([address]);
    vi.spyOn(orderService, 'fetchCheckoutSummary').mockResolvedValue({
      ...summary,
      simulatedPaymentsEnabled: false,
      availablePaymentMethods: ['COD'],
    });

    renderWithRoute('/checkout');

    await waitFor(
      () => {
        expect(screen.getByRole('heading', { name: /1\. Select Delivery Address/i })).toBeInTheDocument();
      },
      { timeout: 5000 }
    );
    await user.click(screen.getByRole('button', { name: 'Continue to Delivery Options' }));
    await user.click(screen.getByRole('button', { name: 'Continue to Payment' }));

    expect(screen.getByText('Cash on Delivery (COD)')).toBeInTheDocument();
    expect(screen.queryByText('UPI (Sandbox Simulation)')).not.toBeInTheDocument();
    expect(screen.queryByText('Card (Sandbox Simulation)')).not.toBeInTheDocument();
  });

  it('displays the order historical GST rate percentage from OrderDetailDto', async () => {
    vi.spyOn(shopService, 'fetchCart').mockResolvedValue({ ...cart, items: [], totalItemsCount: 0 });
    vi.spyOn(orderService, 'fetchOrderDetail').mockResolvedValue({
      ...createdOrder,
      taxRatePercent: 12,
      taxAmount: 8388,
      grandTotal: 78288,
    });

    renderWithRoute('/orders/SHP-20261208-ABC123');

    await waitFor(
      () => {
        expect(screen.getByText('GST (12%)')).toBeInTheDocument();
      },
      { timeout: 5000 }
    );
  });
});
