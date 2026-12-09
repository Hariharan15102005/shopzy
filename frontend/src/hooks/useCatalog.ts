import { keepPreviousData, useQuery } from '@tanstack/react-query';
import {
  fetchBrands,
  fetchCategories,
  fetchCategoryBySlug,
  fetchProductBySlug,
  fetchProducts,
  fetchRelatedProducts,
  fetchSearchSuggestions,
} from '../services/catalogService';
import type { ProductFilterParams } from '../types/catalog';

export function useProducts(params: ProductFilterParams) {
  return useQuery({
    queryKey: ['products', params],
    queryFn: () => fetchProducts(params),
    placeholderData: keepPreviousData,
  });
}

export function useProductBySlug(slug: string | undefined) {
  return useQuery({
    queryKey: ['product', 'slug', slug],
    queryFn: () => fetchProductBySlug(slug!),
    enabled: Boolean(slug),
  });
}

export function useRelatedProducts(productId: number | undefined, limit = 4) {
  return useQuery({
    queryKey: ['product', productId, 'related', limit],
    queryFn: () => fetchRelatedProducts(productId!, limit),
    enabled: typeof productId === 'number' && productId > 0,
  });
}

export function useSearchSuggestions(query: string, category?: string) {
  const trimmed = query.trim();
  return useQuery({
    queryKey: ['product-suggestions', trimmed, category ?? 'all'],
    queryFn: () => fetchSearchSuggestions(trimmed, category),
    enabled: trimmed.length >= 2,
    staleTime: 15_000,
  });
}

export function useCategories() {
  return useQuery({
    queryKey: ['categories'],
    queryFn: fetchCategories,
    staleTime: 5 * 60_000,
  });
}

export function useCategoryBySlug(slug: string | undefined) {
  return useQuery({
    queryKey: ['category', slug],
    queryFn: () => fetchCategoryBySlug(slug!),
    enabled: Boolean(slug),
  });
}

export function useBrands(category?: string) {
  return useQuery({
    queryKey: ['brands', category ?? 'all'],
    queryFn: () => fetchBrands(category),
    staleTime: 5 * 60_000,
  });
}
