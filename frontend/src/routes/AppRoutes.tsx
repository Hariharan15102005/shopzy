import { lazy, Suspense } from 'react';
import { Route, Routes } from 'react-router-dom';
import { LoadingState } from '../components/common/LoadingState';
import { StoreLayout } from '../components/layout/StoreLayout';
import { HomePage } from '../pages/home/HomePage';
import { SystemStatusHomePage } from '../pages/home/SystemStatusHomePage';
import { NotFoundPage } from '../pages/home/NotFoundPage';
import { CatalogPage } from '../pages/catalog/CatalogPage';
import { CategoryPage } from '../pages/catalog/CategoryPage';
import { ProductDetailsPage } from '../pages/product/ProductDetailsPage';
import { CartPage } from '../pages/cart/CartPage';
import { WishlistPage } from '../pages/cart/WishlistPage';
import { LoginPage } from '../pages/auth/LoginPage';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { ForgotPasswordPage } from '../pages/auth/ForgotPasswordPage';
import { ResetPasswordPage } from '../pages/auth/ResetPasswordPage';
import { InfoTopicPage, RouteScaffoldPage } from '../pages/account/AccountScaffoldPage';
import { AdminRoute, GuestOnlyRoute, ProtectedRoute } from './ProtectedRoute';

const CheckoutPage = lazy(() => import('../pages/checkout/CheckoutPage').then((m) => ({ default: m.CheckoutPage })));
const OrderConfirmationPage = lazy(() => import('../pages/orders/OrderConfirmationPage').then((m) => ({ default: m.OrderConfirmationPage })));
const OrderDetailsPage = lazy(() => import('../pages/orders/OrderDetailsPage').then((m) => ({ default: m.OrderDetailsPage })));
const OrdersPage = lazy(() => import('../pages/orders/OrdersPage').then((m) => ({ default: m.OrdersPage })));
const AccountDashboardPage = lazy(() => import('../pages/account/AccountDashboardPage').then((m) => ({ default: m.AccountDashboardPage })));
const ProfileInfoPage = lazy(() => import('../pages/account/ProfileInfoPage').then((m) => ({ default: m.ProfileInfoPage })));
const AddressManagementPage = lazy(() => import('../pages/account/AddressManagementPage').then((m) => ({ default: m.AddressManagementPage })));
const SecuritySettingsPage = lazy(() => import('../pages/account/SecuritySettingsPage').then((m) => ({ default: m.SecuritySettingsPage })));
const AdminDashboardPage = lazy(() => import('../pages/admin/AdminDashboardPage').then((m) => ({ default: m.AdminDashboardPage })));
const AdminBrandsPage = lazy(() => import('../pages/admin/AdminCatalogPages').then((m) => ({ default: m.AdminBrandsPage })));
const AdminCategoriesPage = lazy(() => import('../pages/admin/AdminCatalogPages').then((m) => ({ default: m.AdminCategoriesPage })));
const AdminProductsPage = lazy(() => import('../pages/admin/AdminCatalogPages').then((m) => ({ default: m.AdminProductsPage })));
const AdminCustomersPage = lazy(() => import('../pages/admin/AdminOperationsPages').then((m) => ({ default: m.AdminCustomersPage })));
const AdminInventoryPage = lazy(() => import('../pages/admin/AdminOperationsPages').then((m) => ({ default: m.AdminInventoryPage })));
const AdminOrdersPage = lazy(() => import('../pages/admin/AdminOperationsPages').then((m) => ({ default: m.AdminOrdersPage })));
const AdminReviewsPage = lazy(() => import('../pages/admin/AdminOperationsPages').then((m) => ({ default: m.AdminReviewsPage })));
const AdminCouponsPage = lazy(() => import('../pages/admin/AdminMarketingPages').then((m) => ({ default: m.AdminCouponsPage })));
const AdminPromotionsPage = lazy(() => import('../pages/admin/AdminMarketingPages').then((m) => ({ default: m.AdminPromotionsPage })));
const AdminRefundsPage = lazy(() => import('../pages/admin/AdminMarketingPages').then((m) => ({ default: m.AdminRefundsPage })));
const AdminReturnsPage = lazy(() => import('../pages/admin/AdminMarketingPages').then((m) => ({ default: m.AdminReturnsPage })));
const AdminAnalyticsPage = lazy(() => import('../pages/admin/AdminInsightsSystemPages').then((m) => ({ default: m.AdminAnalyticsPage })));
const AdminAuditLogsPage = lazy(() => import('../pages/admin/AdminInsightsSystemPages').then((m) => ({ default: m.AdminAuditLogsPage })));
const AdminReportsPage = lazy(() => import('../pages/admin/AdminInsightsSystemPages').then((m) => ({ default: m.AdminReportsPage })));
const AdminSettingsPage = lazy(() => import('../pages/admin/AdminInsightsSystemPages').then((m) => ({ default: m.AdminSettingsPage })));

export function AppRoutes() {
  return (
    <StoreLayout>
      <Suspense fallback={<LoadingState message="Loading page..." />}>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/catalog" element={<CatalogPage presetMode="all" />} />
        <Route path="/deals" element={<CatalogPage presetMode="deals" />} />
        <Route path="/best-sellers" element={<CatalogPage presetMode="bestsellers" />} />
        <Route path="/new-arrivals" element={<CatalogPage presetMode="new-arrivals" />} />
        <Route path="/category/:slug" element={<CategoryPage />} />
        <Route path="/product/:slug" element={<ProductDetailsPage />} />

        <Route path="/cart" element={<CartPage />} />
        <Route path="/wishlist" element={<WishlistPage />} />
        <Route
          path="/checkout"
          element={
            <ProtectedRoute>
              <CheckoutPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/login"
          element={
            <GuestOnlyRoute>
              <LoginPage />
            </GuestOnlyRoute>
          }
        />
        <Route
          path="/register"
          element={
            <GuestOnlyRoute>
              <RegisterPage />
            </GuestOnlyRoute>
          }
        />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route path="/reset-password" element={<ResetPasswordPage />} />

        <Route
          path="/account"
          element={
            <ProtectedRoute>
              <AccountDashboardPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/account/profile"
          element={
            <ProtectedRoute>
              <ProfileInfoPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/account/addresses"
          element={
            <ProtectedRoute>
              <AddressManagementPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/account/security"
          element={
            <ProtectedRoute>
              <SecuritySettingsPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/orders"
          element={
            <ProtectedRoute>
              <OrdersPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/orders/:orderReference/confirmation"
          element={
            <ProtectedRoute>
              <OrderConfirmationPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/orders/:orderReference"
          element={
            <ProtectedRoute>
              <OrderDetailsPage />
            </ProtectedRoute>
          }
        />

        <Route path="/admin" element={<AdminRoute><AdminDashboardPage /></AdminRoute>} />
        <Route path="/admin/products" element={<AdminRoute><AdminProductsPage /></AdminRoute>} />
        <Route path="/admin/categories" element={<AdminRoute><AdminCategoriesPage /></AdminRoute>} />
        <Route path="/admin/brands" element={<AdminRoute><AdminBrandsPage /></AdminRoute>} />
        <Route path="/admin/inventory" element={<AdminRoute><AdminInventoryPage /></AdminRoute>} />
        <Route path="/admin/orders" element={<AdminRoute><AdminOrdersPage /></AdminRoute>} />
        <Route path="/admin/customers" element={<AdminRoute><AdminCustomersPage /></AdminRoute>} />
        <Route path="/admin/reviews" element={<AdminRoute><AdminReviewsPage /></AdminRoute>} />
        <Route path="/admin/coupons" element={<AdminRoute><AdminCouponsPage /></AdminRoute>} />
        <Route path="/admin/promotions" element={<AdminRoute><AdminPromotionsPage /></AdminRoute>} />
        <Route path="/admin/returns" element={<AdminRoute><AdminReturnsPage /></AdminRoute>} />
        <Route path="/admin/refunds" element={<AdminRoute><AdminRefundsPage /></AdminRoute>} />
        <Route path="/admin/reports" element={<AdminRoute><AdminReportsPage /></AdminRoute>} />
        <Route path="/admin/analytics" element={<AdminRoute><AdminAnalyticsPage /></AdminRoute>} />
        <Route path="/admin/settings" element={<AdminRoute><AdminSettingsPage /></AdminRoute>} />
        <Route path="/admin/audit-logs" element={<AdminRoute><AdminAuditLogsPage /></AdminRoute>} />

        <Route
          path="/customer-service"
          element={
            <RouteScaffoldPage
              title="SHOPZY Customer Service"
              phaseTarget="Store Help Hub"
              description="Find answers on shipping timelines, 10-day returns, refund processing, and account support."
              highlights={[
                'Free shipping on orders above ₹499',
                '10-day easy replacement & return eligibility',
                'Cash on Delivery, UPI & Card support',
                'Dedicated Order Tracking & Support in Phase 6',
              ]}
            />
          }
        />

        <Route path="/info/:topic" element={<InfoTopicPage />} />
        <Route path="/system-status" element={<SystemStatusHomePage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
      </Suspense>
    </StoreLayout>
  );
}
