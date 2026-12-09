export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface SubCategoryDto {
  id: number;
  name: string;
  slug: string;
  description: string | null;
  productCount: number;
}

export interface CategoryDto {
  id: number;
  name: string;
  slug: string;
  description: string | null;
  imageUrl: string | null;
  iconName: string | null;
  productCount: number;
  subcategories: SubCategoryDto[];
}

export interface BrandDto {
  id: number;
  name: string;
  slug: string;
  tagline: string | null;
  logoUrl: string | null;
  productCount: number;
}

export interface ProductSummaryDto {
  id: number;
  sku: string;
  name: string;
  slug: string;
  brandName: string;
  brandSlug: string;
  categoryName: string;
  categorySlug: string;
  parentCategoryName: string;
  parentCategorySlug: string;
  price: number;
  originalPrice: number;
  discountPercent: number;
  ratingAverage: number;
  reviewCount: number;
  stockQuantity: number;
  inStock: boolean;
  badgeLabel: string | null;
  primaryImageUrl: string;
  dealOfDay: boolean;
  trending: boolean;
  newArrival: boolean;
}

export interface ProductImageDto {
  id: number;
  imageUrl: string;
  altText: string | null;
  sortOrder: number;
  primary: boolean;
}

export interface ProductVariantDto {
  id: number;
  variantSku: string;
  color: string | null;
  size: string | null;
  priceOverride: number | null;
  stockQuantity: number;
}

export interface ProductDetailDto {
  id: number;
  sku: string;
  name: string;
  slug: string;
  brandName: string;
  brandSlug: string;
  categoryName: string;
  categorySlug: string;
  parentCategoryName: string;
  parentCategorySlug: string;
  shortDescription: string;
  description: string;
  specifications: Record<string, string>;
  price: number;
  originalPrice: number;
  discountPercent: number;
  ratingAverage: number;
  reviewCount: number;
  stockQuantity: number;
  inStock: boolean;
  badgeLabel: string | null;
  warrantyInfo: string | null;
  returnPolicy: string | null;
  primaryImageUrl: string;
  images: ProductImageDto[];
  variants: ProductVariantDto[];
}

export interface ProductSuggestionDto {
  id: number;
  name: string;
  slug: string;
  brandName: string;
  categoryName: string;
  price: number;
  primaryImageUrl: string;
}

export interface ProductFilterParams {
  q?: string;
  category?: string;
  brand?: string;
  minPrice?: number;
  maxPrice?: number;
  minRating?: number;
  inStock?: boolean;
  minDiscount?: number;
  deal?: boolean;
  bestSeller?: boolean;
  trending?: boolean;
  newArrival?: boolean;
  featured?: boolean;
  sort?: string;
  page?: number;
  size?: number;
}
