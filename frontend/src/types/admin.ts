import type { OrderSummaryDto } from './order';
import type { InventoryDto } from './shop';

export interface RevenuePointDto {
  date: string;
  revenue: number;
  orderCount: number;
}

export interface CategoryPerformanceDto {
  categoryId: number;
  categoryName: string;
  categorySlug: string;
  unitsSold: number;
  orderCount: number;
  revenue: number;
}

export interface BestSellerDto {
  id: number;
  sku: string;
  name: string;
  slug: string;
  categoryName: string;
  price: number;
  soldCount: number;
  stockQuantity: number;
  ratingAverage: number;
}

export interface AdminDashboardDto {
  totalRevenue: number;
  totalOrders: number;
  totalCustomers: number;
  totalProducts: number;
  pendingOrders: number;
  lowStockCount: number;
  lowStockProducts: InventoryDto[];
  bestSellingProducts: BestSellerDto[];
  recentOrders: OrderSummaryDto[];
  revenueSeries: RevenuePointDto[];
  categoryPerformance: CategoryPerformanceDto[];
}

export interface SalesAnalyticsDto {
  grossRevenue: number;
  totalTaxCollected: number;
  totalCouponDiscounts: number;
  averageOrderValue: number;
  totalOrders: number;
  ordersByStatus: Record<string, number>;
  ordersByPaymentMethod: Record<string, number>;
  dailyRevenue: RevenuePointDto[];
  categoryPerformance: CategoryPerformanceDto[];
  topProducts: BestSellerDto[];
}

export interface AdminReportSummaryDto {
  generatedAt: string;
  totalRevenue: number;
  totalTax: number;
  totalRefunds: number;
  totalOrders: number;
  completedOrders: number;
  cancelledOrRefundedOrders: number;
  totalInventoryUnits: number;
  inventoryValuation: number;
  lowStockItemsCount: number;
  totalCouponRedemptions: number;
}

export interface AdminProductDto {
  id: number;
  sku: string;
  name: string;
  slug: string;
  brandId: number;
  brandName: string;
  categoryId: number;
  categoryName: string;
  shortDescription: string;
  description: string;
  price: number;
  originalPrice: number;
  discountPercent: number;
  stockQuantity: number;
  soldCount: number;
  ratingAverage: number;
  reviewCount: number;
  featured: boolean;
  dealOfDay: boolean;
  trending: boolean;
  newArrival: boolean;
  badgeLabel: string | null;
  warrantyInfo: string | null;
  returnPolicy: string | null;
  primaryImageUrl: string;
  active: boolean;
  updatedAt: string;
}

export interface AdminCategoryDto {
  id: number;
  parentId: number | null;
  parentName: string | null;
  name: string;
  slug: string;
  description: string | null;
  imageUrl: string | null;
  iconName: string | null;
  displayOrder: number;
  active: boolean;
  productCount: number;
}

export interface AdminBrandDto {
  id: number;
  name: string;
  slug: string;
  tagline: string | null;
  logoUrl: string | null;
  active: boolean;
  productCount: number;
}

export interface AdminCustomerDto {
  id: number;
  fullName: string;
  email: string;
  phone: string;
  enabled: boolean;
  accountLocked: boolean;
  emailVerified: boolean;
  roles: string[];
  orderCount: number;
  lastLoginAt: string | null;
  createdAt: string;
}

export interface AdminReviewDto {
  id: number;
  productId: number;
  productName: string;
  productSlug: string;
  reviewerName: string;
  rating: number;
  title: string;
  comment: string;
  verifiedPurchase: boolean;
  moderationStatus: 'PENDING' | 'APPROVED' | 'REJECTED' | 'HIDDEN';
  moderationNotes: string | null;
  createdAt: string;
}

export interface PromotionDto {
  id: number;
  name: string;
  code: string;
  bannerTitle: string;
  description: string | null;
  discountPercent: number;
  targetCategoryId: number | null;
  targetCategoryName: string | null;
  startsAt: string | null;
  expiresAt: string | null;
  active: boolean;
}

export interface AdminReturnDto {
  id: number;
  returnReference: string;
  orderReference: string;
  customerEmail: string;
  reason: string;
  comments: string | null;
  status: string;
  requestedAt: string;
  resolvedAt: string | null;
}

export interface AdminRefundDto {
  id: number;
  refundReference: string;
  orderReference: string;
  customerEmail: string;
  amount: number;
  status: string;
  reason: string;
  initiatedAt: string;
  processedAt: string | null;
}

export interface StoreSettingDto {
  id: number;
  settingKey: string;
  settingValue: string;
  category: string;
  description: string | null;
  updatedAt: string;
}

export interface AuditLogDto {
  id: number;
  actorUserId: number | null;
  actorEmail: string;
  action: string;
  entityType: string;
  entityId: string;
  details: string | null;
  createdAt: string;
}

export interface InventoryTransactionDto {
  id: number;
  productId: number;
  transactionType: string;
  quantityDelta: number;
  availableBefore: number;
  availableAfter: number;
  reservedBefore: number;
  reservedAfter: number;
  referenceType: string | null;
  referenceId: string | null;
  notes: string | null;
  createdAt: string;
}
