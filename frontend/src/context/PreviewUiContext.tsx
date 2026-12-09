import { createContext, useContext, useState, type ReactNode } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { DELIVERY_LOCATIONS } from '../data/storefrontConfig';
import { useAuth } from './AuthContext';
import {
  addCartItem,
  addWishlistItem,
  applyCartCoupon,
  clearCart,
  decrementCartItem,
  fetchCart,
  fetchWishlist,
  incrementCartItem,
  moveWishlistItemToCart,
  removeCartCoupon,
  removeCartItem,
  removeWishlistItem,
  updateCartItemQuantity,
} from '../services/shopService';
import type { ProductSummaryDto } from '../types/catalog';
import type { CartDto, WishlistDto } from '../types/shop';
import { parseApiError } from '../utils/error';

export interface PreviewCartItem {
  product: ProductSummaryDto;
  quantity: number;
}

interface PreviewUiContextValue {
  deliveryLocation: { city: string; pincode: string };
  setDeliveryLocation: (loc: { city: string; pincode: string }) => void;
  cartItems: PreviewCartItem[];
  wishlistItems: ProductSummaryDto[];
  wishlistIds: number[];
  totalCartCount: number;
  cartData: CartDto | null;
  wishlistData: WishlistDto | null;
  isCartLoading: boolean;
  isWishlistLoading: boolean;
  isCartMutating: boolean;
  addToPreviewCart: (product: ProductSummaryDto, quantity?: number, variantId?: number | null) => void;
  removeFromPreviewCart: (productId: number) => void;
  updatePreviewCartQty: (productId: number, quantity: number) => void;
  togglePreviewWishlist: (product: ProductSummaryDto) => void;
  incrementServerCartItem: (itemId: number) => Promise<void>;
  decrementServerCartItem: (itemId: number) => Promise<void>;
  updateServerCartItemQty: (itemId: number, quantity: number) => Promise<void>;
  removeServerCartItem: (itemId: number) => Promise<void>;
  clearServerCart: () => Promise<void>;
  applyServerCoupon: (code: string) => Promise<CartDto>;
  removeServerCoupon: () => Promise<void>;
  removeServerWishlistItem: (productId: number) => Promise<void>;
  moveServerWishlistToCart: (productId: number) => Promise<void>;
  toastMessage: string | null;
  showToast: (message: string) => void;
  dismissToast: () => void;
}

const PreviewUiContext = createContext<PreviewUiContextValue | null>(null);

export function PreviewUiProvider({ children }: { children: ReactNode }) {
  const { isAuthenticated } = useAuth();
  const queryClient = useQueryClient();

  const [deliveryLocation, setDeliveryLocation] = useState(DELIVERY_LOCATIONS[0]);
  const [guestCartItems, setGuestCartItems] = useState<PreviewCartItem[]>([]);
  const [guestWishlistItems, setGuestWishlistItems] = useState<ProductSummaryDto[]>([]);
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  const showToast = (message: string) => {
    setToastMessage(message);
  };

  const dismissToast = () => setToastMessage(null);

  const cartQuery = useQuery({
    queryKey: ['shop', 'cart'],
    queryFn: fetchCart,
    enabled: isAuthenticated,
    staleTime: 15_000,
  });

  const wishlistQuery = useQuery({
    queryKey: ['shop', 'wishlist'],
    queryFn: fetchWishlist,
    enabled: isAuthenticated,
    staleTime: 15_000,
  });

  const setCartCache = (cart: CartDto) => {
    queryClient.setQueryData(['shop', 'cart'], cart);
  };

  const setWishlistCache = (wishlist: WishlistDto) => {
    queryClient.setQueryData(['shop', 'wishlist'], wishlist);
  };

  const addCartMutation = useMutation({
    mutationFn: (payload: { productId: number; variantId?: number | null; quantity: number }) =>
      addCartItem(payload),
    onSuccess: (updatedCart) => {
      setCartCache(updatedCart);
    },
    onError: (err) => {
      showToast(parseApiError(err, 'Could not add item to cart.').message);
    },
  });

  const updateCartMutation = useMutation({
    mutationFn: ({ itemId, quantity }: { itemId: number; quantity: number }) =>
      updateCartItemQuantity(itemId, quantity),
    onSuccess: setCartCache,
    onError: (err) => showToast(parseApiError(err, 'Could not update cart quantity.').message),
  });

  const incrementMutation = useMutation({
    mutationFn: (itemId: number) => incrementCartItem(itemId),
    onSuccess: setCartCache,
    onError: (err) => showToast(parseApiError(err, 'Maximum available stock reached.').message),
  });

  const decrementMutation = useMutation({
    mutationFn: (itemId: number) => decrementCartItem(itemId),
    onSuccess: setCartCache,
    onError: (err) => showToast(parseApiError(err, 'Could not decrease quantity.').message),
  });

  const removeCartMutation = useMutation({
    mutationFn: (itemId: number) => removeCartItem(itemId),
    onSuccess: (updated) => {
      setCartCache(updated);
      showToast('Item removed from your cart.');
    },
    onError: (err) => showToast(parseApiError(err, 'Could not remove item.').message),
  });

  const clearCartMutation = useMutation({
    mutationFn: () => clearCart(),
    onSuccess: (updated) => {
      setCartCache(updated);
      showToast('Shopping cart cleared.');
    },
    onError: (err) => showToast(parseApiError(err, 'Could not clear cart.').message),
  });

  const addWishlistMutation = useMutation({
    mutationFn: (productId: number) => addWishlistItem(productId),
    onSuccess: setWishlistCache,
    onError: (err) => showToast(parseApiError(err, 'Could not save to wishlist.').message),
  });

  const removeWishlistMutation = useMutation({
    mutationFn: (productId: number) => removeWishlistItem(productId),
    onSuccess: setWishlistCache,
    onError: (err) => showToast(parseApiError(err, 'Could not remove from wishlist.').message),
  });

  const moveWishlistMutation = useMutation({
    mutationFn: (productId: number) => moveWishlistItemToCart(productId),
    onSuccess: ({ wishlist, cart }) => {
      setWishlistCache(wishlist);
      setCartCache(cart);
      showToast('Moved item to your shopping cart.');
    },
    onError: (err) => showToast(parseApiError(err, 'Could not move item to cart.').message),
  });

  const addToPreviewCart = (
    product: ProductSummaryDto,
    quantity = 1,
    variantId: number | null = null
  ) => {
    if (isAuthenticated) {
      addCartMutation.mutate(
        { productId: product.id, variantId, quantity },
        {
          onSuccess: () => {
            showToast(`Added "${product.name}" to your cart.`);
          },
        }
      );
      return;
    }

    setGuestCartItems((prev) => {
      const existing = prev.find((item) => item.product.id === product.id);
      if (existing) {
        return prev.map((item) =>
          item.product.id === product.id
            ? {
                ...item,
                quantity: Math.min(10, Math.min(product.stockQuantity, item.quantity + quantity)),
              }
            : item
        );
      }
      return [
        ...prev,
        { product, quantity: Math.min(10, Math.min(product.stockQuantity, quantity)) },
      ];
    });
    showToast(
      `UI Preview: Added "${product.name}" to preview cart (Sign in to save to your account cart).`
    );
  };

  const removeFromPreviewCart = (productId: number) => {
    setGuestCartItems((prev) => prev.filter((item) => item.product.id !== productId));
  };

  const updatePreviewCartQty = (productId: number, quantity: number) => {
    if (quantity <= 0) {
      removeFromPreviewCart(productId);
      return;
    }
    setGuestCartItems((prev) =>
      prev.map((item) =>
        item.product.id === productId
          ? { ...item, quantity: Math.min(10, Math.min(item.product.stockQuantity, quantity)) }
          : item
      )
    );
  };

  const togglePreviewWishlist = (product: ProductSummaryDto) => {
    if (isAuthenticated) {
      const currentIds = (wishlistQuery.data?.items ?? []).map((i) => i.productId);
      if (currentIds.includes(product.id)) {
        removeWishlistMutation.mutate(product.id, {
          onSuccess: () => showToast(`Removed "${product.name}" from your wishlist.`),
        });
      } else {
        addWishlistMutation.mutate(product.id, {
          onSuccess: () => showToast(`Saved "${product.name}" to your wishlist.`),
        });
      }
      return;
    }

    setGuestWishlistItems((prev) => {
      const exists = prev.some((p) => p.id === product.id);
      const next = exists ? prev.filter((p) => p.id !== product.id) : [...prev, product];
      showToast(
        exists
          ? `UI Preview: Removed "${product.name}" from wishlist.`
          : `UI Preview: Saved "${product.name}" to wishlist (Sign in to sync across devices).`
      );
      return next;
    });
  };

  const applyServerCoupon = async (code: string): Promise<CartDto> => {
    const updated = await applyCartCoupon(code);
    setCartCache(updated);
    showToast(`Coupon ${updated.appliedCouponCode || code.toUpperCase()} applied.`);
    return updated;
  };

  const removeServerCoupon = async (): Promise<void> => {
    const updated = await removeCartCoupon();
    setCartCache(updated);
    showToast('Coupon removed from cart.');
  };

  const guestCartCount = guestCartItems.reduce((sum, item) => sum + item.quantity, 0);
  const totalCartCount = isAuthenticated ? cartQuery.data?.totalItemsCount ?? 0 : guestCartCount;
  const wishlistIds = isAuthenticated
    ? (wishlistQuery.data?.items ?? []).map((item) => item.productId)
    : guestWishlistItems.map((p) => p.id);

  const isCartMutating =
    addCartMutation.isPending ||
    updateCartMutation.isPending ||
    incrementMutation.isPending ||
    decrementMutation.isPending ||
    removeCartMutation.isPending ||
    clearCartMutation.isPending;

  return (
    <PreviewUiContext.Provider
      value={{
        deliveryLocation,
        setDeliveryLocation,
        cartItems: guestCartItems,
        wishlistItems: guestWishlistItems,
        wishlistIds,
        totalCartCount,
        cartData: isAuthenticated ? cartQuery.data ?? null : null,
        wishlistData: isAuthenticated ? wishlistQuery.data ?? null : null,
        isCartLoading: isAuthenticated ? cartQuery.isLoading : false,
        isWishlistLoading: isAuthenticated ? wishlistQuery.isLoading : false,
        isCartMutating,
        addToPreviewCart,
        removeFromPreviewCart,
        updatePreviewCartQty,
        togglePreviewWishlist,
        incrementServerCartItem: async (itemId) => {
          await incrementMutation.mutateAsync(itemId);
        },
        decrementServerCartItem: async (itemId) => {
          await decrementMutation.mutateAsync(itemId);
        },
        updateServerCartItemQty: async (itemId, quantity) => {
          await updateCartMutation.mutateAsync({ itemId, quantity });
        },
        removeServerCartItem: async (itemId) => {
          await removeCartMutation.mutateAsync(itemId);
        },
        clearServerCart: async () => {
          await clearCartMutation.mutateAsync();
        },
        applyServerCoupon,
        removeServerCoupon,
        removeServerWishlistItem: async (productId) => {
          await removeWishlistMutation.mutateAsync(productId);
          showToast('Removed item from wishlist.');
        },
        moveServerWishlistToCart: async (productId) => {
          await moveWishlistMutation.mutateAsync(productId);
        },
        toastMessage,
        showToast,
        dismissToast,
      }}
    >
      {children}
    </PreviewUiContext.Provider>
  );
}

export function usePreviewUi() {
  const ctx = useContext(PreviewUiContext);
  if (!ctx) {
    throw new Error('usePreviewUi must be used within PreviewUiProvider');
  }
  return ctx;
}
