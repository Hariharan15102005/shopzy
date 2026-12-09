import { useState, type FormEvent } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { Minus, Plus, ShoppingCart, Tag, Trash2, X } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { usePreviewUi } from '../../context/PreviewUiContext';
import { fetchAvailableCoupons } from '../../services/shopService';
import { formatInr } from '../../utils/currency';
import { parseApiError } from '../../utils/error';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { EmptyState } from '../../components/common/EmptyState';
import { LoadingState } from '../../components/common/LoadingState';
import { ProductImage } from '../../components/common/ProductImage';
import { Button } from '../../components/common/Button';
import type { StockStatus } from '../../types/shop';

function StockBadge({ status, availableStock }: { status: StockStatus; availableStock: number }) {
  if (status === 'OUT_OF_STOCK') {
    return (
      <span className="inline-flex rounded-full bg-rose-50 px-2.5 py-0.5 text-[11px] font-bold text-rose-700">
        Out of Stock
      </span>
    );
  }
  if (status === 'LOW_STOCK') {
    return (
      <span className="inline-flex rounded-full bg-amber-50 px-2.5 py-0.5 text-[11px] font-bold text-amber-800">
        Only {availableStock} left
      </span>
    );
  }
  return (
    <span className="inline-flex rounded-full bg-emerald-50 px-2.5 py-0.5 text-[11px] font-bold text-emerald-700">
      In Stock
    </span>
  );
}

export function CartPage() {
  const { isAuthenticated } = useAuth();
  const {
    cartItems: guestCartItems,
    updatePreviewCartQty,
    removeFromPreviewCart,
    cartData,
    isCartLoading,
    isCartMutating,
    incrementServerCartItem,
    decrementServerCartItem,
    removeServerCartItem,
    clearServerCart,
    applyServerCoupon,
    removeServerCoupon,
  } = usePreviewUi();

  const [couponInput, setCouponInput] = useState('');
  const [couponError, setCouponError] = useState<string | null>(null);
  const [couponBusy, setCouponBusy] = useState(false);

  const availableCouponsQuery = useQuery({
    queryKey: ['shop', 'coupons', 'available'],
    queryFn: fetchAvailableCoupons,
    enabled: isAuthenticated,
    staleTime: 60_000,
  });

  const handleApplyCoupon = async (codeToApply: string) => {
    const trimmed = codeToApply.trim().toUpperCase();
    if (!trimmed) {
      setCouponError('Please enter a coupon code.');
      return;
    }
    setCouponError(null);
    setCouponBusy(true);
    try {
      await applyServerCoupon(trimmed);
      setCouponInput('');
    } catch (err) {
      setCouponError(parseApiError(err, 'Coupon could not be applied.').message);
    } finally {
      setCouponBusy(false);
    }
  };

  const onCouponSubmit = (e: FormEvent) => {
    e.preventDefault();
    handleApplyCoupon(couponInput);
  };

  if (isAuthenticated) {
    if (isCartLoading) {
      return <LoadingState message="Loading your shopping cart..." />;
    }

    const items = cartData?.items ?? [];
    const freeThreshold = Number(cartData?.freeShippingThreshold ?? 499);
    const subtotal = Number(cartData?.subtotal ?? 0);
    const couponDiscount = Number(cartData?.couponDiscount ?? 0);
    const discountedSubtotal = Math.max(0, subtotal - couponDiscount);
    const remainingForFreeShipping = Math.max(0, freeThreshold - discountedSubtotal);

    return (
      <div className="space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <Breadcrumbs items={[{ label: 'Shopping Cart' }]} />
          {items.length > 0 && (
            <Button
              type="button"
              size="sm"
              variant="ghost"
              disabled={isCartMutating}
              onClick={() => clearServerCart()}
              className="text-rose-600 hover:bg-rose-50"
            >
              <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
              <span>Clear Cart</span>
            </Button>
          )}
        </div>

        {cartData?.couponNotice && (
          <div
            role="status"
            className="rounded-2xl border border-amber-200 bg-amber-50 px-4 py-3 text-xs font-medium text-amber-900"
          >
            {cartData.couponNotice}
          </div>
        )}

        {items.length === 0 ? (
          <EmptyState
            title="Your SHOPZY cart is empty"
            description="Browse Today's Deals or categories to add products to your shopping bag."
            actionLabel="Start Shopping"
            actionTo="/catalog"
            icon={<ShoppingCart className="h-6 w-6" aria-hidden="true" />}
          />
        ) : (
          <div className="grid gap-6 lg:grid-cols-12">
            <div className="space-y-3 lg:col-span-8">
              {items.map((item) => {
                const atMax = item.quantity >= item.maxAllowedQuantity;
                return (
                  <div
                    key={item.id}
                    className="flex flex-col gap-4 rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card sm:flex-row sm:items-center sm:justify-between"
                  >
                    <div className="flex items-start gap-4">
                      <ProductImage
                        src={item.primaryImageUrl}
                        alt={item.productName}
                        className="h-20 w-20 shrink-0 rounded-xl"
                      />
                      <div className="space-y-1">
                        <div className="flex flex-wrap items-center gap-2">
                          <span className="text-xs font-bold uppercase text-shopzy-purple">
                            {item.brandName}
                          </span>
                          <StockBadge status={item.stockStatus} availableStock={item.availableStock} />
                        </div>
                        <Link
                          to={`/product/${item.productSlug}`}
                          className="block text-sm font-bold text-shopzy-ink hover:text-shopzy-purple"
                        >
                          {item.productName}
                        </Link>
                        {item.variantLabel && (
                          <p className="text-xs font-medium text-shopzy-muted">
                            Option: {item.variantLabel}
                          </p>
                        )}
                        <div className="flex items-baseline gap-2">
                          <span className="text-sm font-extrabold text-shopzy-ink">
                            {formatInr(Number(item.unitPrice))}
                          </span>
                          {Number(item.originalUnitPrice) > Number(item.unitPrice) && (
                            <span className="text-xs text-shopzy-muted line-through">
                              {formatInr(Number(item.originalUnitPrice))}
                            </span>
                          )}
                          <span className="text-xs text-shopzy-muted">
                            · Line: <strong className="text-shopzy-ink">{formatInr(Number(item.lineTotal))}</strong>
                          </span>
                        </div>
                      </div>
                    </div>

                    <div className="flex flex-col items-end gap-1.5">
                      <div className="flex items-center gap-3">
                        <div className="inline-flex items-center rounded-xl border border-shopzy-border bg-shopzy-bg">
                          <button
                            type="button"
                            disabled={isCartMutating}
                            aria-label={`Decrease quantity of ${item.productName}`}
                            onClick={() => decrementServerCartItem(item.id)}
                            className="p-2 text-shopzy-ink hover:text-shopzy-purple disabled:opacity-40"
                          >
                            <Minus className="h-3.5 w-3.5" aria-hidden="true" />
                          </button>
                          <span className="px-3 text-sm font-bold" data-testid={`qty-${item.id}`}>
                            {item.quantity}
                          </span>
                          <button
                            type="button"
                            disabled={isCartMutating || atMax || !item.inStock}
                            aria-label={`Increase quantity of ${item.productName}`}
                            onClick={() => incrementServerCartItem(item.id)}
                            className="p-2 text-shopzy-ink hover:text-shopzy-purple disabled:opacity-40"
                          >
                            <Plus className="h-3.5 w-3.5" aria-hidden="true" />
                          </button>
                        </div>

                        <button
                          type="button"
                          disabled={isCartMutating}
                          aria-label={`Remove ${item.productName}`}
                          onClick={() => removeServerCartItem(item.id)}
                          className="rounded-lg p-2 text-shopzy-muted transition hover:bg-rose-50 hover:text-rose-600"
                        >
                          <Trash2 className="h-4 w-4" aria-hidden="true" />
                        </button>
                      </div>
                      {atMax && item.inStock && (
                        <span className="text-[11px] font-medium text-shopzy-muted">
                          Max {item.maxAllowedQuantity} allowed
                        </span>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>

            <aside className="h-fit space-y-5 rounded-2xl border border-shopzy-border bg-shopzy-white p-5 shadow-card lg:col-span-4">
              {/* Coupon Box */}
              <div className="space-y-3 border-b border-shopzy-border pb-4">
                <div className="flex items-center gap-2 text-sm font-extrabold text-shopzy-ink">
                  <Tag className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
                  <span>Promo Coupon</span>
                </div>

                {cartData?.appliedCouponCode ? (
                  <div className="flex items-center justify-between gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-3 py-2 text-xs">
                    <div>
                      <p className="font-extrabold text-emerald-800">{cartData.appliedCouponCode}</p>
                      <p className="text-[11px] text-emerald-700">{cartData.appliedCouponTitle}</p>
                    </div>
                    <button
                      type="button"
                      disabled={couponBusy}
                      aria-label="Remove applied coupon"
                      onClick={() => removeServerCoupon()}
                      className="rounded-lg p-1 text-emerald-800 hover:bg-emerald-100"
                    >
                      <X className="h-4 w-4" aria-hidden="true" />
                    </button>
                  </div>
                ) : (
                  <form onSubmit={onCouponSubmit} className="flex gap-2">
                    <input
                      type="text"
                      aria-label="Coupon code"
                      placeholder="Enter code (e.g. WELCOME10)"
                      value={couponInput}
                      onChange={(e) => setCouponInput(e.target.value)}
                      className="min-w-0 flex-1 rounded-xl border border-shopzy-border bg-shopzy-bg px-3 py-2 text-xs font-semibold uppercase text-shopzy-ink placeholder:normal-case focus:border-shopzy-purple focus:outline-none"
                    />
                    <Button type="submit" size="sm" disabled={couponBusy}>
                      {couponBusy ? 'Applying...' : 'Apply'}
                    </Button>
                  </form>
                )}

                {couponError && (
                  <p role="alert" className="text-xs font-medium text-rose-600">
                    {couponError}
                  </p>
                )}

                {!cartData?.appliedCouponCode &&
                  availableCouponsQuery.data &&
                  availableCouponsQuery.data.length > 0 && (
                    <div className="space-y-1.5 pt-1">
                      <p className="text-[11px] font-bold uppercase tracking-wider text-shopzy-muted">
                        Available Coupons
                      </p>
                      <div className="flex flex-wrap gap-1.5">
                        {availableCouponsQuery.data.map((c) => (
                          <button
                            key={c.id}
                            type="button"
                            disabled={couponBusy}
                            onClick={() => handleApplyCoupon(c.code)}
                            title={c.description || c.title}
                            className="rounded-lg border border-shopzy-lilac bg-shopzy-lavender/60 px-2.5 py-1 text-[11px] font-bold text-shopzy-purple transition hover:bg-shopzy-lavender"
                          >
                            {c.code}
                          </button>
                        ))}
                      </div>
                    </div>
                  )}
              </div>

              {/* Order Summary */}
              <div className="space-y-3">
                <h2 className="text-lg font-extrabold text-shopzy-ink">Cart Summary</h2>

                <div className="space-y-2 border-y border-shopzy-border py-3 text-sm">
                  <div className="flex justify-between text-shopzy-muted">
                    <span>MRP Total ({cartData?.totalItemsCount} items)</span>
                    <span className="font-semibold text-shopzy-ink">
                      {formatInr(Number(cartData?.mrpTotal ?? 0))}
                    </span>
                  </div>
                  {Number(cartData?.productSavings ?? 0) > 0 && (
                    <div className="flex justify-between text-emerald-700">
                      <span>Product Savings</span>
                      <span className="font-semibold">
                        −{formatInr(Number(cartData?.productSavings ?? 0))}
                      </span>
                    </div>
                  )}
                  <div className="flex justify-between text-shopzy-muted">
                    <span>Subtotal</span>
                    <span className="font-semibold text-shopzy-ink">{formatInr(subtotal)}</span>
                  </div>
                  {couponDiscount > 0 && (
                    <div className="flex justify-between text-emerald-700">
                      <span>Coupon Discount ({cartData?.appliedCouponCode})</span>
                      <span className="font-semibold">−{formatInr(couponDiscount)}</span>
                    </div>
                  )}
                  <div className="flex justify-between text-shopzy-muted">
                    <span>Estimated Shipping</span>
                    <span
                      className={`font-semibold ${
                        Number(cartData?.shippingEstimate ?? 0) === 0
                          ? 'text-emerald-700'
                          : 'text-shopzy-ink'
                      }`}
                    >
                      {Number(cartData?.shippingEstimate ?? 0) === 0
                        ? 'Free'
                        : formatInr(Number(cartData?.shippingEstimate ?? 0))}
                    </span>
                  </div>
                </div>

                {remainingForFreeShipping > 0 && (
                  <p className="rounded-xl bg-shopzy-bg px-3 py-2 text-xs font-medium text-shopzy-muted">
                    Add <strong className="text-shopzy-purple">{formatInr(remainingForFreeShipping)}</strong> more to qualify for free shipping.
                  </p>
                )}

                <div className="flex justify-between text-base font-extrabold text-shopzy-ink">
                  <span>Grand Total</span>
                  <span>{formatInr(Number(cartData?.grandTotal ?? 0))}</span>
                </div>

                <Link to="/checkout" className="block">
                  <Button fullWidth>Proceed to Checkout</Button>
                </Link>
              </div>
            </aside>
          </div>
        )}
      </div>
    );
  }

  // Guest visitor fallback view
  const guestSubtotal = guestCartItems.reduce(
    (sum, item) => sum + Number(item.product.price) * item.quantity,
    0
  );

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: 'Shopping Cart' }]} />

      <div className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-shopzy-lilac bg-shopzy-lavender/50 px-4 py-3 text-xs text-shopzy-ink">
        <p>
          <strong>Guest Preview Cart:</strong> Sign in to save your cart to your SHOPZY account, apply
          promo coupons, and reserve live inventory.
        </p>
        <Link
          to="/login"
          className="rounded-xl bg-shopzy-purple px-3.5 py-1.5 font-bold text-white transition hover:bg-shopzy-lilac"
        >
          Sign In
        </Link>
      </div>

      {guestCartItems.length === 0 ? (
        <EmptyState
          title="Your SHOPZY cart is empty"
          description="Browse Today's Deals or Sign In to view your saved shopping bag."
          actionLabel="Start Shopping"
          actionTo="/catalog"
          icon={<ShoppingCart className="h-6 w-6" aria-hidden="true" />}
        />
      ) : (
        <div className="grid gap-6 lg:grid-cols-12">
          <div className="space-y-3 lg:col-span-8">
            {guestCartItems.map(({ product, quantity }) => (
              <div
                key={product.id}
                className="flex flex-col gap-4 rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card sm:flex-row sm:items-center sm:justify-between"
              >
                <div className="flex items-center gap-4">
                  <ProductImage
                    src={product.primaryImageUrl}
                    alt={product.name}
                    className="h-20 w-20 shrink-0 rounded-xl"
                  />
                  <div>
                    <p className="text-xs font-bold uppercase text-shopzy-purple">
                      {product.brandName}
                    </p>
                    <Link
                      to={`/product/${product.slug}`}
                      className="text-sm font-bold text-shopzy-ink hover:text-shopzy-purple"
                    >
                      {product.name}
                    </Link>
                    <p className="mt-1 text-sm font-extrabold text-shopzy-ink">
                      {formatInr(Number(product.price))}
                    </p>
                  </div>
                </div>

                <div className="flex items-center justify-between gap-4 sm:justify-end">
                  <div className="inline-flex items-center rounded-xl border border-shopzy-border bg-shopzy-bg">
                    <button
                      type="button"
                      aria-label={`Decrease quantity of ${product.name}`}
                      onClick={() => updatePreviewCartQty(product.id, quantity - 1)}
                      className="p-2 text-shopzy-ink hover:text-shopzy-purple"
                    >
                      <Minus className="h-3.5 w-3.5" aria-hidden="true" />
                    </button>
                    <span className="px-3 text-sm font-bold">{quantity}</span>
                    <button
                      type="button"
                      aria-label={`Increase quantity of ${product.name}`}
                      onClick={() => updatePreviewCartQty(product.id, quantity + 1)}
                      className="p-2 text-shopzy-ink hover:text-shopzy-purple"
                    >
                      <Plus className="h-3.5 w-3.5" aria-hidden="true" />
                    </button>
                  </div>

                  <button
                    type="button"
                    aria-label={`Remove ${product.name}`}
                    onClick={() => removeFromPreviewCart(product.id)}
                    className="rounded-lg p-2 text-shopzy-muted transition hover:bg-rose-50 hover:text-rose-600"
                  >
                    <Trash2 className="h-4 w-4" aria-hidden="true" />
                  </button>
                </div>
              </div>
            ))}
          </div>

          <aside className="h-fit space-y-4 rounded-2xl border border-shopzy-border bg-shopzy-white p-5 shadow-card lg:col-span-4">
            <h2 className="text-lg font-extrabold text-shopzy-ink">Cart Summary (Preview)</h2>
            <div className="space-y-2 border-y border-shopzy-border py-3 text-sm">
              <div className="flex justify-between text-shopzy-muted">
                <span>Subtotal</span>
                <span className="font-semibold text-shopzy-ink">{formatInr(guestSubtotal)}</span>
              </div>
              <div className="flex justify-between text-shopzy-muted">
                <span>Estimated Shipping</span>
                <span className="font-semibold text-emerald-700">
                  {guestSubtotal >= 499 ? 'Free' : formatInr(49)}
                </span>
              </div>
            </div>
            <div className="flex justify-between text-base font-extrabold text-shopzy-ink">
              <span>Estimated Total</span>
              <span>{formatInr(guestSubtotal >= 499 ? guestSubtotal : guestSubtotal + 49)}</span>
            </div>
            <Link to="/login" className="block">
              <Button fullWidth>Sign In to Apply Coupons &amp; Checkout</Button>
            </Link>
          </aside>
        </div>
      )}
    </div>
  );
}
