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
import type { ProductDetailDto } from '../../types/catalog';

const buyerSession: AuthResponse = {
  accessToken: 'jwt-buyer',
  tokenType: 'Bearer',
  expiresInSeconds: 900,
  user: {
    id: 12,
    fullName: 'Riya Verma',
    email: 'riya@shopzy.in',
    phone: '9876543210',
    emailVerified: true,
    roles: ['ROLE_CUSTOMER'],
    createdAt: '2026-12-08T10:00:00Z',
  },
};

const sampleDetail: ProductDetailDto = {
  id: 10,
  sku: 'SNY-XM5-BLK',
  name: 'Sony WH-1000XM5 Wireless Headphones',
  slug: 'sony-wh-1000xm5-wireless-anc-headphones',
  brandName: 'Sony',
  brandSlug: 'sony',
  categoryName: 'Audio & Headphones',
  categorySlug: 'audio-headphones',
  parentCategoryName: 'Electronics',
  parentCategorySlug: 'electronics',
  shortDescription: 'Industry-leading noise cancellation with 30-hour battery.',
  description: 'Dual processors control 8 microphones for crisp ANC calls.',
  specifications: { Driver: '30mm', Battery: '30 Hours', Bluetooth: '5.2' },
  price: 29990,
  originalPrice: 34990,
  discountPercent: 14,
  ratingAverage: 4.8,
  reviewCount: 412,
  stockQuantity: 12,
  inStock: true,
  badgeLabel: 'Bestseller',
  warrantyInfo: '1 Year Sony India Warranty',
  returnPolicy: '10-day Easy Replacement',
  primaryImageUrl: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600',
  images: [
    {
      id: 1,
      imageUrl: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600',
      altText: 'Sony XM5 Black',
      sortOrder: 0,
      primary: true,
    },
  ],
  variants: [
    {
      id: 101,
      variantSku: 'SNY-XM5-BLK',
      color: 'Midnight Black',
      size: null,
      priceOverride: 29990,
      stockQuantity: 12,
    },
    {
      id: 102,
      variantSku: 'SNY-XM5-SLV',
      color: 'Platinum Silver',
      size: null,
      priceOverride: 30990,
      stockQuantity: 3,
    },
  ],
};

function renderProductPage(slug = 'sony-wh-1000xm5-wireless-anc-headphones') {
  const client = new QueryClient({
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
  return render(
    <QueryClientProvider client={client}>
      <MemoryRouter initialEntries={[`/product/${slug}`]}>
        <AuthProvider>
          <PreviewUiProvider>
            <AppRoutes />
          </PreviewUiProvider>
        </AuthProvider>
      </MemoryRouter>
    </QueryClientProvider>
  );
}

describe('Phase 8 Product Details Page Verification', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    vi.spyOn(catalogService, 'fetchCategories').mockResolvedValue([]);
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(buyerSession);
    vi.spyOn(shopService, 'fetchCart').mockResolvedValue({
      id: 1,
      items: [],
      totalItemsCount: 0,
      mrpTotal: 0,
      productSavings: 0,
      subtotal: 0,
      appliedCouponCode: null,
      appliedCouponTitle: null,
      couponDiscount: 0,
      couponNotice: null,
      shippingEstimate: 0,
      freeShippingThreshold: 499,
      grandTotal: 0,
    });
    vi.spyOn(shopService, 'fetchWishlist').mockResolvedValue({
      id: 1,
      items: [],
      totalItems: 0,
    });
  });

  it('displays product details, specifications, variant pricing, stock status, and handles cart and wishlist actions', async () => {
    const user = userEvent.setup();
    vi.spyOn(catalogService, 'fetchProductBySlug').mockResolvedValue(sampleDetail);
    vi.spyOn(catalogService, 'fetchRelatedProducts').mockResolvedValue([]);
    const addToCartSpy = vi.spyOn(shopService, 'addCartItem').mockResolvedValue({
      id: 1,
      items: [],
      totalItemsCount: 2,
      mrpTotal: 69980,
      productSavings: 8000,
      subtotal: 61980,
      appliedCouponCode: null,
      appliedCouponTitle: null,
      couponDiscount: 0,
      couponNotice: null,
      shippingEstimate: 0,
      freeShippingThreshold: 499,
      grandTotal: 61980,
    });
    const addWishlistSpy = vi.spyOn(shopService, 'addWishlistItem').mockResolvedValue({
      id: 1,
      items: [],
      totalItems: 1,
    });

    renderProductPage();

    await waitFor(() => {
      expect(
        screen.getByRole('heading', { name: /Sony WH-1000XM5 Wireless Headphones/i })
      ).toBeInTheDocument();
    });

    expect(screen.getByText('1 Year Sony India Warranty')).toBeInTheDocument();
    expect(screen.getByText('10-day Easy Replacement')).toBeInTheDocument();
    expect(screen.getByText('30mm')).toBeInTheDocument();
    expect(screen.getByText(/In Stock \(12 available\)/i)).toBeInTheDocument();

    // Switch to Platinum Silver low-stock variant and increase quantity
    await user.click(screen.getByRole('button', { name: 'Platinum Silver' }));
    expect(screen.getByText(/Low Stock \(Only 3 left\)/i)).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Increase quantity' }));
    await user.click(screen.getByRole('button', { name: /Add to Cart/i }));

    await waitFor(() => {
      expect(addToCartSpy).toHaveBeenCalledWith({ productId: 10, variantId: 102, quantity: 2 });
    });

    await user.click(screen.getByRole('button', { name: /Wishlist/i }));
    await waitFor(() => {
      expect(addWishlistSpy).toHaveBeenCalledWith(10);
    });
  });

  it('renders an ErrorState when product lookup fails', async () => {
    vi.spyOn(catalogService, 'fetchProductBySlug').mockRejectedValue(new Error('404 Not Found'));

    renderProductPage('nonexistent-sku');

    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /Product not found/i })).toBeInTheDocument();
    });
  });
});
