export type StockStatus = 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK';

export interface CartItemDto {
  id: number;
  productId: number;
  productSlug: string;
  sku: string;
  productName: string;
  brandName: string;
  categorySlug: string;
  primaryImageUrl: string;
  variantId: number | null;
  variantLabel: string | null;
  unitPrice: number;
  originalUnitPrice: number;
  lineTotal: number;
  quantity: number;
  availableStock: number;
  maxAllowedQuantity: number;
  inStock: boolean;
  lowStock: boolean;
  stockStatus: StockStatus;
}

export interface CartDto {
  id: number;
  items: CartItemDto[];
  totalItemsCount: number;
  mrpTotal: number;
  productSavings: number;
  subtotal: number;
  appliedCouponCode: string | null;
  appliedCouponTitle: string | null;
  couponDiscount: number;
  couponNotice: string | null;
  shippingEstimate: number;
  freeShippingThreshold: number;
  grandTotal: number;
}

export interface WishlistItemDto {
  id: number;
  productId: number;
  productSlug: string;
  sku: string;
  name: string;
  brandName: string;
  categoryName: string;
  primaryImageUrl: string;
  price: number;
  originalPrice: number;
  discountPercent: number;
  availableStock: number;
  inStock: boolean;
  lowStock: boolean;
  stockStatus: StockStatus;
  addedAt: string;
}

export interface WishlistDto {
  id: number;
  items: WishlistItemDto[];
  totalItems: number;
}

export interface MoveToCartResponse {
  wishlist: WishlistDto;
  cart: CartDto;
}

export interface CouponDto {
  id: number;
  code: string;
  title: string;
  description: string | null;
  discountType: 'PERCENTAGE' | 'FIXED';
  discountValue: number;
  minPurchaseAmount: number;
  maxDiscountAmount: number | null;
  expiresAt: string | null;
  firstOrderOnly: boolean;
  restrictedCategorySlug: string | null;
  restrictedCategoryName: string | null;
  active: boolean;
}

export interface InventoryDto {
  id: number;
  productId: number;
  productSku: string;
  productName: string;
  availableStock: number;
  reservedStock: number;
  lowStockThreshold: number;
  inStock: boolean;
  lowStock: boolean;
  stockStatus: StockStatus;
  version: number;
  updatedAt: string;
}
