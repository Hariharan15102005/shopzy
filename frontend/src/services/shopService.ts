import type { ApiResponse } from '../types/api';
import type {
  CartDto,
  CouponDto,
  InventoryDto,
  MoveToCartResponse,
  WishlistDto,
} from '../types/shop';
import { apiClient } from './apiClient';

export async function fetchCart(): Promise<CartDto> {
  const { data } = await apiClient.get<ApiResponse<CartDto>>('/cart');
  return data.data;
}

export async function addCartItem(payload: {
  productId: number;
  variantId?: number | null;
  quantity: number;
}): Promise<CartDto> {
  const { data } = await apiClient.post<ApiResponse<CartDto>>('/cart/items', payload);
  return data.data;
}

export async function updateCartItemQuantity(itemId: number, quantity: number): Promise<CartDto> {
  const { data } = await apiClient.put<ApiResponse<CartDto>>(`/cart/items/${itemId}`, { quantity });
  return data.data;
}

export async function incrementCartItem(itemId: number): Promise<CartDto> {
  const { data } = await apiClient.patch<ApiResponse<CartDto>>(`/cart/items/${itemId}/increment`);
  return data.data;
}

export async function decrementCartItem(itemId: number): Promise<CartDto> {
  const { data } = await apiClient.patch<ApiResponse<CartDto>>(`/cart/items/${itemId}/decrement`);
  return data.data;
}

export async function removeCartItem(itemId: number): Promise<CartDto> {
  const { data } = await apiClient.delete<ApiResponse<CartDto>>(`/cart/items/${itemId}`);
  return data.data;
}

export async function clearCart(): Promise<CartDto> {
  const { data } = await apiClient.delete<ApiResponse<CartDto>>('/cart');
  return data.data;
}

export async function applyCartCoupon(code: string): Promise<CartDto> {
  const { data } = await apiClient.post<ApiResponse<CartDto>>('/cart/coupon', { code });
  return data.data;
}

export async function removeCartCoupon(): Promise<CartDto> {
  const { data } = await apiClient.delete<ApiResponse<CartDto>>('/cart/coupon');
  return data.data;
}

export async function fetchWishlist(): Promise<WishlistDto> {
  const { data } = await apiClient.get<ApiResponse<WishlistDto>>('/wishlist');
  return data.data;
}

export async function addWishlistItem(productId: number): Promise<WishlistDto> {
  const { data } = await apiClient.post<ApiResponse<WishlistDto>>('/wishlist/items', { productId });
  return data.data;
}

export async function removeWishlistItem(productId: number): Promise<WishlistDto> {
  const { data } = await apiClient.delete<ApiResponse<WishlistDto>>(`/wishlist/items/${productId}`);
  return data.data;
}

export async function moveWishlistItemToCart(productId: number): Promise<MoveToCartResponse> {
  const { data } = await apiClient.post<ApiResponse<MoveToCartResponse>>(
    `/wishlist/items/${productId}/move-to-cart`
  );
  return data.data;
}

export async function fetchAvailableCoupons(): Promise<CouponDto[]> {
  const { data } = await apiClient.get<ApiResponse<CouponDto[]>>('/coupons/available');
  return data.data;
}

export async function fetchProductInventory(productId: number): Promise<InventoryDto> {
  const { data } = await apiClient.get<ApiResponse<InventoryDto>>(`/inventory/product/${productId}`);
  return data.data;
}
