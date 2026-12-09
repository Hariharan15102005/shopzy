import { apiClient } from './apiClient';
import type { ApiResponse } from '../types/api';
import type {
  BrandDto,
  CategoryDto,
  PagedResponse,
  ProductDetailDto,
  ProductFilterParams,
  ProductSuggestionDto,
  ProductSummaryDto,
} from '../types/catalog';

export async function fetchProducts(
  params: ProductFilterParams = {}
): Promise<PagedResponse<ProductSummaryDto>> {
  const cleanParams: Record<string, string | number | boolean> = {};
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '' && value !== 'all') {
      cleanParams[key] = value;
    }
  });

  const response = await apiClient.get<ApiResponse<PagedResponse<ProductSummaryDto>>>(
    '/products',
    { params: cleanParams }
  );
  return response.data.data;
}

export async function fetchProductById(id: number): Promise<ProductDetailDto> {
  const response = await apiClient.get<ApiResponse<ProductDetailDto>>(`/products/${id}`);
  return response.data.data;
}

export async function fetchProductBySlug(slug: string): Promise<ProductDetailDto> {
  const response = await apiClient.get<ApiResponse<ProductDetailDto>>(
    `/products/slug/${encodeURIComponent(slug)}`
  );
  return response.data.data;
}

export async function fetchRelatedProducts(
  id: number,
  limit = 4
): Promise<ProductSummaryDto[]> {
  const response = await apiClient.get<ApiResponse<ProductSummaryDto[]>>(
    `/products/${id}/related`,
    { params: { limit } }
  );
  return response.data.data;
}

export async function fetchSearchSuggestions(
  q: string,
  category?: string
): Promise<ProductSuggestionDto[]> {
  if (!q.trim()) {
    return [];
  }
  const response = await apiClient.get<ApiResponse<ProductSuggestionDto[]>>(
    '/products/suggestions',
    {
      params: {
        q: q.trim(),
        category: category && category !== 'all' ? category : undefined,
      },
    }
  );
  return response.data.data;
}

export async function fetchCategories(): Promise<CategoryDto[]> {
  const response = await apiClient.get<ApiResponse<CategoryDto[]>>('/categories');
  return response.data.data;
}

export async function fetchCategoryBySlug(slug: string): Promise<CategoryDto> {
  const response = await apiClient.get<ApiResponse<CategoryDto>>(
    `/categories/${encodeURIComponent(slug)}`
  );
  return response.data.data;
}

export async function fetchBrands(category?: string): Promise<BrandDto[]> {
  const response = await apiClient.get<ApiResponse<BrandDto[]>>('/brands', {
    params: category && category !== 'all' ? { category } : undefined,
  });
  return response.data.data;
}
