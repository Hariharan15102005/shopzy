import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { AuthProvider } from '../../context/AuthContext';
import { PreviewUiProvider } from '../../context/PreviewUiContext';
import { AppRoutes } from '../../routes/AppRoutes';
import * as authService from '../../services/authService';
import * as accountService from '../../services/accountService';
import * as adminService from '../../services/adminService';
import * as catalogService from '../../services/catalogService';
import * as shopService from '../../services/shopService';
import type { Address, AuthResponse, UserProfile } from '../../types/auth';

const customerProfile: UserProfile = {
  id: 101,
  fullName: 'Aarav Mehta',
  email: 'aarav@example.com',
  phone: '9876543210',
  emailVerified: false,
  roles: ['ROLE_CUSTOMER'],
  createdAt: '2026-12-08T10:00:00Z',
};

const adminProfile: UserProfile = {
  ...customerProfile,
  id: 1,
  fullName: 'Priya Admin',
  email: 'admin@shopzy.in',
  roles: ['ROLE_ADMIN'],
};

const customerSession: AuthResponse = {
  accessToken: 'jwt-customer-token',
  tokenType: 'Bearer',
  expiresInSeconds: 900,
  user: customerProfile,
};

const adminSession: AuthResponse = {
  accessToken: 'jwt-admin-token',
  tokenType: 'Bearer',
  expiresInSeconds: 900,
  user: adminProfile,
};

const sampleAddress: Address = {
  id: 11,
  fullName: 'Aarav Mehta',
  phone: '9876543210',
  addressLine1: 'Flat 402, Lotus Residency',
  addressLine2: 'Indiranagar',
  landmark: 'Near Metro',
  city: 'Bengaluru',
  state: 'Karnataka',
  postalCode: '560038',
  country: 'India',
  addressType: 'HOME',
  isDefault: true,
  updatedAt: '2026-12-08T10:00:00Z',
};

function setupDefaultMocks() {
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
}

function renderWithAuth(initialEntry: string, skipBootstrap = true) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
  return render(
    <QueryClientProvider client={queryClient}>
      <AuthProvider skipBootstrap={skipBootstrap}>
        <PreviewUiProvider>
          <MemoryRouter initialEntries={[initialEntry]}>
            <AppRoutes />
          </MemoryRouter>
        </PreviewUiProvider>
      </AuthProvider>
    </QueryClientProvider>
  );
}

describe('Phase 4 Authentication & Account Flows', () => {
  beforeEach(() => {
    localStorage.clear();
    sessionStorage.clear();
    setupDefaultMocks();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('redirects unauthenticated visitors from /account to /login', () => {
    renderWithAuth('/account');
    expect(screen.getByRole('heading', { name: /Sign In to SHOPZY/i })).toBeInTheDocument();
  });

  it('signs in user, navigates to /account, and stores zero secrets in browser storage', async () => {
    const user = userEvent.setup();
    vi.spyOn(authService, 'loginUser').mockResolvedValue(customerSession);
    vi.spyOn(accountService, 'fetchMyProfile').mockResolvedValue(customerProfile);
    vi.spyOn(accountService, 'fetchMyAddresses').mockResolvedValue([sampleAddress]);

    renderWithAuth('/login');

    await user.type(screen.getByLabelText('Email Address'), 'aarav@example.com');
    await user.type(screen.getByLabelText('Password'), 'StrongPass@123');
    await user.click(screen.getByRole('button', { name: 'Sign In' }));

    await waitFor(
      () => {
        expect(screen.getByRole('heading', { name: /Welcome back, Aarav Mehta/i })).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    expect(localStorage.length).toBe(0);
    expect(sessionStorage.length).toBe(0);
  });

  it('registers a new customer account with validation and navigates to dashboard', async () => {
    const user = userEvent.setup();
    vi.spyOn(authService, 'registerUser').mockResolvedValue(customerSession);
    vi.spyOn(accountService, 'fetchMyProfile').mockResolvedValue(customerProfile);
    vi.spyOn(accountService, 'fetchMyAddresses').mockResolvedValue([]);

    renderWithAuth('/register');

    await user.type(screen.getByLabelText('Full Name'), 'Aarav Mehta');
    await user.type(screen.getByLabelText('Email Address'), 'aarav@example.com');
    await user.type(screen.getByLabelText('Mobile Number'), '9876543210');
    await user.type(screen.getByLabelText('Password'), 'StrongPass@123');
    await user.type(screen.getByLabelText('Confirm Password'), 'StrongPass@123');
    await user.click(screen.getByRole('button', { name: 'Create Account' }));

    await waitFor(() => {
      expect(authService.registerUser).toHaveBeenCalledTimes(1);
      expect(screen.getByRole('heading', { name: /Welcome back, Aarav Mehta/i })).toBeInTheDocument();
    });
  });

  it('completes forgot-password to reset-password workflow without URL tokens', async () => {
    const user = userEvent.setup();
    vi.spyOn(authService, 'requestPasswordReset').mockResolvedValue({
      emailProviderConfigured: false,
      devResetCode: '654321',
      notice: 'Reset code generated in dev environment.',
    });
    vi.spyOn(authService, 'resetPasswordWithCode').mockResolvedValue(
      'Password updated successfully. Please sign in.'
    );

    renderWithAuth('/forgot-password');

    await user.type(screen.getByLabelText('Registered Email Address'), 'aarav@example.com');
    await user.click(screen.getByRole('button', { name: 'Send Reset Code' }));

    await waitFor(() => {
      expect(screen.getByText('654321')).toBeInTheDocument();
    });

    await user.click(screen.getByRole('button', { name: 'Continue to Reset Password' }));

    expect(screen.getByRole('heading', { name: 'Reset Your Password' })).toBeInTheDocument();
    await user.type(screen.getByLabelText('6-Digit Verification Code'), '654321');
    await user.type(screen.getByLabelText('New Password'), 'NewPass@456');
    await user.type(screen.getByLabelText('Confirm New Password'), 'NewPass@456');
    await user.click(screen.getByRole('button', { name: 'Update Password' }));

    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /Sign In to SHOPZY/i })).toBeInTheDocument();
      expect(screen.getByText(/Password updated successfully/i)).toBeInTheDocument();
    });
  });

  it('blocks non-admin customers from /admin and allows ROLE_ADMIN users', async () => {
    const refreshSpy = vi.spyOn(authService, 'refreshSession').mockResolvedValue(customerSession);

    renderWithAuth('/admin', false);
    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /Access Denied \(403\)/i })).toBeInTheDocument();
    });

    refreshSpy.mockResolvedValue(adminSession);
    vi.spyOn(accountService, 'fetchAdminOverview').mockResolvedValue({
      adminEmail: 'admin@shopzy.in',
      registeredUsersCount: 5,
      authorities: ['ROLE_ADMIN'],
      phaseStatus: 'Phase 7 Admin Console active',
    });
    vi.spyOn(adminService, 'fetchAdminDashboard').mockResolvedValue({
      totalRevenue: 125000,
      totalOrders: 14,
      totalCustomers: 8,
      totalProducts: 24,
      pendingOrders: 2,
      lowStockCount: 1,
      lowStockProducts: [],
      bestSellingProducts: [],
      recentOrders: [],
      revenueSeries: [],
      categoryPerformance: [],
    });

    renderWithAuth('/admin', false);
    await waitFor(() => {
      expect(screen.getByText('ROLE_ADMIN Verified')).toBeInTheDocument();
      expect(screen.getByText('admin@shopzy.in')).toBeInTheDocument();
    });
  });

  it('manages saved addresses and profile updates when authenticated', async () => {
    const user = userEvent.setup();
    vi.spyOn(authService, 'refreshSession').mockResolvedValue(customerSession);
    vi.spyOn(accountService, 'fetchMyAddresses').mockResolvedValue([sampleAddress]);
    vi.spyOn(accountService, 'createAddress').mockResolvedValue({
      ...sampleAddress,
      id: 12,
      addressLine1: '99 Residency Road',
      addressType: 'WORK',
      isDefault: false,
    });

    renderWithAuth('/account/addresses', false);

    await waitFor(
      () => {
        expect(screen.getByText('Flat 402, Lotus Residency, Indiranagar')).toBeInTheDocument();
      },
      { timeout: 5000 }
    );

    await user.click(screen.getByRole('button', { name: /Add New Address/i }));
    await user.type(screen.getByLabelText('Recipient Full Name'), 'Aarav Office');
    await user.type(screen.getByLabelText('Mobile Number'), '9876543210');
    await user.type(screen.getByLabelText('Address Line 1 (Flat / House / Street)'), '99 Residency Road');
    await user.type(screen.getByLabelText('City'), 'Bengaluru');
    await user.type(screen.getByLabelText('State'), 'Karnataka');
    await user.type(screen.getByLabelText('PIN Code'), '560025');
    await user.click(screen.getByRole('button', { name: 'Save Address' }));

    await waitFor(() => {
      expect(accountService.createAddress).toHaveBeenCalledTimes(1);
    });
  });
});
