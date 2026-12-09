import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { AuthProvider } from '../../context/AuthContext';
import { PreviewUiProvider } from '../../context/PreviewUiContext';
import { AppRoutes } from '../../routes/AppRoutes';
import * as adminService from '../../services/adminService';
import * as authService from '../../services/authService';
import * as catalogService from '../../services/catalogService';
import * as shopService from '../../services/shopService';
import type { AuthResponse, UserProfile } from '../../types/auth';

const customerProfile: UserProfile = {
  id: 201,
  fullName: 'Neha Customer',
  email: 'neha@shopzy.in',
  phone: '9876543210',
  emailVerified: true,
  roles: ['ROLE_CUSTOMER'],
  createdAt: '2026-12-08T10:00:00Z',
};

const adminProfile: UserProfile = {
  ...customerProfile,
  id: 1,
  fullName: 'Vikram Admin',
  email: 'admin@shopzy.in',
  roles: ['ROLE_ADMIN'],
};

const customerSession: AuthResponse = {
  accessToken: 'jwt-customer',
  tokenType: 'Bearer',
  expiresInSeconds: 900,
  user: customerProfile,
};

const adminSession: AuthResponse = {
  accessToken: 'jwt-admin',
  tokenType: 'Bearer',
  expiresInSeconds: 900,
  user: adminProfile,
};

function renderAdminRoute(initialPath: string) {
  const client = new QueryClient({
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
  return render(
    <QueryClientProvider client={client}>
      <MemoryRouter initialEntries={[initialPath]}>
        <AuthProvider>
          <PreviewUiProvider>
            <AppRoutes />
          </PreviewUiProvider>
        </AuthProvider>
      </MemoryRouter>
    </QueryClientProvider>
  );
}

describe('Phase 7 Admin Dashboard & Console', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    vi.spyOn(catalogService, 'fetchCategories').mockResolvedValue([]);
    vi.spyOn(shopService, 'fetchWishlist').mockResolvedValue({
      id: 1,
      items: [],
      totalItems: 0,
    });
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
  });

  it('blocks non-admin customer routes such as /admin and /admin/orders with 403', async () => {
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(customerSession);

    renderAdminRoute('/admin/orders');
    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /Access Denied \(403\)/i })).toBeInTheDocument();
    });
  });

  it('renders admin dashboard KPIs, charts, and all 16 navigation links for ROLE_ADMIN', async () => {
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(adminSession);
    vi.spyOn(adminService, 'fetchAdminDashboard').mockResolvedValue({
      totalRevenue: 245000,
      totalOrders: 38,
      totalCustomers: 21,
      totalProducts: 24,
      pendingOrders: 4,
      lowStockCount: 2,
      lowStockProducts: [
        {
          id: 9,
          productId: 9,
          productSku: 'SKU-LOW-9',
          productName: 'Sony WH-1000XM5',
          availableStock: 3,
          reservedStock: 1,
          lowStockThreshold: 10,
          inStock: true,
          lowStock: true,
          stockStatus: 'LOW_STOCK',
          version: 1,
          updatedAt: '2026-12-08T10:00:00Z',
        },
      ],
      bestSellingProducts: [
        {
          id: 1,
          sku: 'IPH15-BLK',
          name: 'Apple iPhone 15',
          slug: 'apple-iphone-15-128gb-black',
          categoryName: 'Electronics',
          price: 72999,
          soldCount: 19,
          stockQuantity: 14,
          ratingAverage: 4.8,
        },
      ],
      recentOrders: [],
      revenueSeries: [{ date: '2026-12-08', revenue: 95000, orderCount: 7 }],
      categoryPerformance: [
        {
          categoryId: 1,
          categoryName: 'Electronics',
          categorySlug: 'electronics',
          unitsSold: 25,
          orderCount: 18,
          revenue: 180000,
        },
      ],
    });

    renderAdminRoute('/admin');

    await waitFor(
      () => {
        expect(screen.getByText('Total Revenue')).toBeInTheDocument();
        expect(screen.getByText('ROLE_ADMIN Verified')).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    expect(screen.getByLabelText('Revenue chart')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: /Category Performance/i })).toBeInTheDocument();
    expect(screen.getByText('Apple iPhone 15')).toBeInTheDocument();
    expect(screen.getByText('Sony WH-1000XM5')).toBeInTheDocument();

    const expectedNavLabels = [
      'Dashboard',
      'Products',
      'Categories',
      'Brands',
      'Inventory',
      'Orders',
      'Customers',
      'Reviews',
      'Coupons',
      'Promotions',
      'Returns',
      'Refunds',
      'Reports',
      'Sales Analytics',
      'Settings',
      'Audit Logs',
    ];
    const adminNav = screen.getByRole('navigation', { name: 'Admin sections' });
    for (const label of expectedNavLabels) {
      expect(within(adminNav).getByRole('link', { name: label })).toBeInTheDocument();
    }
  });

  it('allows creating a product in AdminProductsPage', async () => {
    const user = userEvent.setup();
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(adminSession);
    vi.spyOn(adminService, 'fetchAdminProducts').mockResolvedValue({
      content: [],
      page: 0,
      size: 10,
      totalElements: 0,
      totalPages: 0,
      first: true,
      last: true,
    });
    vi.spyOn(adminService, 'fetchAdminCategories').mockResolvedValue([
      {
        id: 1,
        parentId: null,
        parentName: null,
        name: 'Electronics',
        slug: 'electronics',
        description: null,
        imageUrl: null,
        iconName: null,
        displayOrder: 1,
        active: true,
        productCount: 10,
      },
    ]);
    vi.spyOn(adminService, 'fetchAdminBrands').mockResolvedValue([
      {
        id: 2,
        name: 'Sony',
        slug: 'sony',
        tagline: null,
        logoUrl: null,
        active: true,
        productCount: 4,
      },
    ]);
    const createSpy = vi.spyOn(adminService, 'createAdminProduct').mockResolvedValue({
      id: 99,
      sku: 'SNY-ANC-99',
      name: 'Sony LinkBuds S',
      slug: 'sony-linkbuds-s',
      brandId: 2,
      brandName: 'Sony',
      categoryId: 1,
      categoryName: 'Electronics',
      shortDescription: 'Ultra-light ANC buds',
      description: 'Compact wireless noise cancelling earbuds.',
      price: 12990,
      originalPrice: 16990,
      discountPercent: 24,
      stockQuantity: 20,
      soldCount: 0,
      ratingAverage: 4.5,
      reviewCount: 0,
      featured: false,
      dealOfDay: false,
      trending: false,
      newArrival: true,
      badgeLabel: null,
      warrantyInfo: null,
      returnPolicy: null,
      primaryImageUrl: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600',
      active: true,
      updatedAt: '2026-12-08T10:00:00Z',
    });

    renderAdminRoute('/admin/products');

    await waitFor(
      () => {
        expect(screen.getByRole('button', { name: /Add Product/i })).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    await user.click(screen.getByRole('button', { name: /Add Product/i }));
    await user.type(screen.getByLabelText(/^SKU$/i), 'SNY-ANC-99');
    await user.type(screen.getByLabelText(/Product Name/i), 'Sony LinkBuds S');
    await user.type(screen.getByLabelText(/^Slug$/i), 'sony-linkbuds-s');
    await user.type(screen.getByLabelText(/Price \(₹\)/i), '12990');
    await user.type(screen.getByLabelText(/MRP \(₹\)/i), '16990');
    await user.type(screen.getByLabelText(/Short Description/i), 'Ultra-light ANC buds');
    await user.type(screen.getByLabelText(/Full Description/i), 'Compact wireless noise cancelling earbuds.');
    await user.click(screen.getByRole('button', { name: /Create Product/i }));

    await waitFor(() => {
      expect(createSpy).toHaveBeenCalledWith(
        expect.objectContaining({
          sku: 'SNY-ANC-99',
          name: 'Sony LinkBuds S',
          slug: 'sony-linkbuds-s',
          price: 12990,
        })
      );
    });
  });

  it('transitions order fulfillment status from AdminOrdersPage', async () => {
    const user = userEvent.setup();
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(adminSession);
    vi.spyOn(adminService, 'fetchAdminOrders').mockResolvedValue({
      content: [
        {
          id: 51,
          orderReference: 'ORD-2026-0051',
          status: 'CONFIRMED',
          paymentMethod: 'UPI_SIMULATED',
          paymentStatus: 'PAID',
          deliveryOption: 'STANDARD',
          estimatedDeliveryDate: '2026-12-12',
          grandTotal: 4999,
          totalItemsCount: 1,
          createdAt: '2026-12-08T10:00:00Z',
          items: [],
        },
      ],
      page: 0,
      size: 12,
      totalElements: 1,
      totalPages: 1,
      first: true,
      last: true,
    });
    const transitionSpy = vi.spyOn(adminService, 'updateAdminOrderStatus').mockResolvedValue({
      id: 51,
      orderReference: 'ORD-2026-0051',
      status: 'PROCESSING',
    } as never);

    renderAdminRoute('/admin/orders');

    await waitFor(
      () => {
        expect(screen.getByText('ORD-2026-0051')).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    await user.click(screen.getByRole('button', { name: 'PROCESSING' }));

    await waitFor(() => {
      expect(transitionSpy).toHaveBeenCalledWith('ORD-2026-0051', 'PROCESSING');
    });
  });

  it('loads and saves store settings in AdminSettingsPage', async () => {
    const user = userEvent.setup();
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(adminSession);
    vi.spyOn(adminService, 'fetchAdminSettings').mockResolvedValue([
      {
        id: 1,
        settingKey: 'store.tagline',
        settingValue: 'Everything You Need.',
        category: 'GENERAL',
        description: 'Storefront tagline',
        updatedAt: '2026-12-08T10:00:00Z',
      },
    ]);
    const updateSpy = vi.spyOn(adminService, 'updateAdminSettings').mockResolvedValue([]);

    renderAdminRoute('/admin/settings');

    await waitFor(
      () => {
        expect(screen.getByDisplayValue('Everything You Need.')).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    const input = screen.getByDisplayValue('Everything You Need.');
    await user.clear(input);
    await user.type(input, 'Smart Commerce Delivered.');
    await user.click(screen.getByRole('button', { name: /Save Settings/i }));

    await waitFor(() => {
      expect(updateSpy).toHaveBeenCalledWith([
        { settingKey: 'store.tagline', settingValue: 'Smart Commerce Delivered.' },
      ]);
    });
  });

  it('navigates across admin sidebar sections (Dashboard to Coupons)', async () => {
    const user = userEvent.setup();
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(adminSession);
    vi.spyOn(adminService, 'fetchAdminDashboard').mockResolvedValue({
      totalRevenue: 12000,
      totalOrders: 5,
      totalCustomers: 4,
      totalProducts: 10,
      pendingOrders: 1,
      lowStockCount: 0,
      lowStockProducts: [],
      bestSellingProducts: [],
      recentOrders: [],
      revenueSeries: [],
      categoryPerformance: [],
    });
    vi.spyOn(adminService, 'fetchAdminCoupons').mockResolvedValue([
      {
        id: 1,
        code: 'SHOPZY10',
        title: 'Flat 10% Storewide',
        description: 'Min order 500',
        discountType: 'PERCENTAGE',
        discountValue: 10,
        minPurchaseAmount: 500,
        maxDiscountAmount: 1000,
        expiresAt: null,
        firstOrderOnly: false,
        restrictedCategorySlug: null,
        restrictedCategoryName: null,
        active: true,
      },
    ]);
    vi.spyOn(adminService, 'fetchAdminCategories').mockResolvedValue([]);

    renderAdminRoute('/admin');

    await waitFor(
      () => {
        expect(screen.getByRole('navigation', { name: 'Admin sections' })).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    const adminNav = screen.getByRole('navigation', { name: 'Admin sections' });
    await user.click(within(adminNav).getByRole('link', { name: 'Coupons' }));

    await waitFor(
      () => {
        expect(screen.getByRole('heading', { name: 'Coupons' })).toBeInTheDocument();
        expect(screen.getByText('SHOPZY10')).toBeInTheDocument();
      },
      { timeout: 5000 }
    );
  });
});
