import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { AuthProvider } from '../../context/AuthContext';
import { PreviewUiProvider } from '../../context/PreviewUiContext';
import { AppRoutes } from '../../routes/AppRoutes';
import * as authService from '../../services/authService';
import * as catalogService from '../../services/catalogService';
import * as shopService from '../../services/shopService';
import type { AuthResponse } from '../../types/auth';
import type { CartDto, WishlistDto } from '../../types/shop';

const mockSession: AuthResponse = {
  accessToken: 'jwt-shopper',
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

const baseCart: CartDto = {
  id: 1,
  items: [
    {
      id: 501,
      productId: 10,
      productSlug: 'sony-wh-1000xm5-wireless-anc-headphones',
      sku: 'ELEC-AUD-001',
      productName: 'Sony WH-1000XM5 Wireless Noise Cancelling Headphones',
      brandName: 'Sony',
      categorySlug: 'headphones',
      primaryImageUrl: 'https://example.com/xm5.jpg',
      variantId: null,
      variantLabel: null,
      unitPrice: 26990,
      originalUnitPrice: 34990,
      lineTotal: 26990,
      quantity: 1,
      availableStock: 4,
      maxAllowedQuantity: 4,
      inStock: true,
      lowStock: true,
      stockStatus: 'LOW_STOCK',
    },
  ],
  totalItemsCount: 1,
  mrpTotal: 34990,
  productSavings: 8000,
  subtotal: 26990,
  appliedCouponCode: null,
  appliedCouponTitle: null,
  couponDiscount: 0,
  couponNotice: null,
  shippingEstimate: 0,
  freeShippingThreshold: 499,
  grandTotal: 26990,
};

const baseWishlist: WishlistDto = {
  id: 1,
  items: [
    {
      id: 701,
      productId: 10,
      productSlug: 'sony-wh-1000xm5-wireless-anc-headphones',
      sku: 'ELEC-AUD-001',
      name: 'Sony WH-1000XM5 Wireless Noise Cancelling Headphones',
      brandName: 'Sony',
      categoryName: 'Headphones',
      primaryImageUrl: 'https://example.com/xm5.jpg',
      price: 26990,
      originalPrice: 34990,
      discountPercent: 23,
      availableStock: 4,
      inStock: true,
      lowStock: true,
      stockStatus: 'LOW_STOCK',
      addedAt: '2026-12-08T10:00:00Z',
    },
    {
      id: 702,
      productId: 11,
      productSlug: 'out-of-stock-speaker',
      sku: 'ELEC-SPK-009',
      name: 'Sold Out Smart Speaker',
      brandName: 'boAt',
      categoryName: 'Speakers',
      primaryImageUrl: 'https://example.com/spk.jpg',
      price: 2999,
      originalPrice: 4999,
      discountPercent: 40,
      availableStock: 0,
      inStock: false,
      lowStock: false,
      stockStatus: 'OUT_OF_STOCK',
      addedAt: '2026-12-08T10:00:00Z',
    },
  ],
  totalItems: 2,
};

function renderApp(initialEntry: string) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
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

describe('Phase 5 Cart, Wishlist, Coupons & Stock UI', () => {
  beforeEach(() => {
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(mockSession);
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
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('renders persistent cart with stock badge, live header count, quantity controls, and coupon application', async () => {
    const user = userEvent.setup();
    vi.spyOn(shopService, 'fetchCart').mockResolvedValue(baseCart);
    vi.spyOn(shopService, 'fetchWishlist').mockResolvedValue({ id: 1, items: [], totalItems: 0 });
    vi.spyOn(shopService, 'fetchAvailableCoupons').mockResolvedValue([
      {
        id: 1,
        code: 'WELCOME10',
        title: '10% Off Your First Order',
        description: null,
        discountType: 'PERCENTAGE',
        discountValue: 10,
        minPurchaseAmount: 500,
        maxDiscountAmount: 1500,
        expiresAt: null,
        firstOrderOnly: true,
        restrictedCategorySlug: null,
        restrictedCategoryName: null,
        active: true,
      },
    ]);

    const incrementedCart: CartDto = {
      ...baseCart,
      items: [{ ...baseCart.items[0], quantity: 2, lineTotal: 53980 }],
      totalItemsCount: 2,
      mrpTotal: 69980,
      productSavings: 16000,
      subtotal: 53980,
      grandTotal: 53980,
    };
    const couponCart: CartDto = {
      ...incrementedCart,
      appliedCouponCode: 'WELCOME10',
      appliedCouponTitle: '10% Off Your First Order',
      couponDiscount: 1500,
      grandTotal: 52480,
    };

    vi.spyOn(shopService, 'incrementCartItem').mockResolvedValue(incrementedCart);
    vi.spyOn(shopService, 'applyCartCoupon').mockResolvedValue(couponCart);

    renderApp('/cart');

    await waitFor(() => {
      expect(screen.getByText('Sony WH-1000XM5 Wireless Noise Cancelling Headphones')).toBeInTheDocument();
    });

    expect(screen.getByText('Only 4 left')).toBeInTheDocument();
    expect(screen.getByLabelText('Shopping Cart (1 items)')).toBeInTheDocument();

    await user.click(
      screen.getByRole('button', {
        name: /Increase quantity of Sony WH-1000XM5 Wireless Noise Cancelling Headphones/i,
      })
    );

    await waitFor(() => {
      expect(screen.getByLabelText('Shopping Cart (2 items)')).toBeInTheDocument();
    });

    await user.type(screen.getByLabelText('Coupon code'), 'WELCOME10');
    await user.click(screen.getByRole('button', { name: 'Apply' }));

    await waitFor(() => {
      expect(screen.getByText('Coupon Discount (WELCOME10)')).toBeInTheDocument();
      expect(screen.getByText('₹52,480')).toBeInTheDocument();
    });
  });

  it('displays wishlist availability badges and moves in-stock item to cart', async () => {
    const user = userEvent.setup();
    vi.spyOn(shopService, 'fetchCart').mockResolvedValue({ ...baseCart, items: [], totalItemsCount: 0 });
    vi.spyOn(shopService, 'fetchWishlist').mockResolvedValue(baseWishlist);
    vi.spyOn(shopService, 'moveWishlistItemToCart').mockResolvedValue({
      wishlist: { ...baseWishlist, items: [baseWishlist.items[1]], totalItems: 1 },
      cart: baseCart,
    });

    renderApp('/wishlist');

    await waitFor(() => {
      expect(screen.getByText('Sony WH-1000XM5 Wireless Noise Cancelling Headphones')).toBeInTheDocument();
      expect(screen.getByText('Sold Out Smart Speaker')).toBeInTheDocument();
    });

    expect(screen.getByText('Only 4 left')).toBeInTheDocument();
    expect(screen.getByText('Out of Stock')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Unavailable/i })).toBeDisabled();

    await user.click(screen.getByRole('button', { name: /Move to Cart/i }));

    await waitFor(() => {
      expect(shopService.moveWishlistItemToCart).toHaveBeenCalledWith(10);
      expect(screen.getByLabelText('Shopping Cart (1 items)')).toBeInTheDocument();
    });
  });
});
