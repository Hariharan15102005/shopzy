import { Heart, ShoppingCart, Trash2 } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { usePreviewUi } from '../../context/PreviewUiContext';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { EmptyState } from '../../components/common/EmptyState';
import { LoadingState } from '../../components/common/LoadingState';
import { ProductImage } from '../../components/common/ProductImage';
import { PriceDisplay } from '../../components/common/PriceDisplay';
import { Button } from '../../components/common/Button';

export function WishlistPage() {
  const { isAuthenticated } = useAuth();
  const {
    wishlistItems: guestWishlistItems,
    togglePreviewWishlist,
    addToPreviewCart,
    wishlistData,
    isWishlistLoading,
    removeServerWishlistItem,
    moveServerWishlistToCart,
  } = usePreviewUi();

  if (isAuthenticated) {
    if (isWishlistLoading) {
      return <LoadingState message="Loading your saved wishlist..." />;
    }

    const items = wishlistData?.items ?? [];

    return (
      <div className="space-y-6">
        <Breadcrumbs items={[{ label: 'Wishlist' }]} />

        {items.length === 0 ? (
          <EmptyState
            title="Your wishlist is empty"
            description="Click the heart icon on any product card to save items for later."
            actionLabel="Explore Products"
            actionTo="/catalog"
            icon={<Heart className="h-6 w-6" aria-hidden="true" />}
          />
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {items.map((item) => (
              <div
                key={item.id}
                className="flex flex-col justify-between rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card"
              >
                <div>
                  <div className="relative">
                    <ProductImage
                      src={item.primaryImageUrl}
                      alt={item.name}
                      className="aspect-[4/3] w-full rounded-xl"
                    />
                    <span
                      className={`absolute left-2.5 top-2.5 rounded-full px-2.5 py-0.5 text-[10px] font-bold shadow-sm ${
                        !item.inStock
                          ? 'bg-rose-600 text-white'
                          : item.lowStock
                          ? 'bg-amber-500 text-white'
                          : 'bg-emerald-600 text-white'
                      }`}
                    >
                      {!item.inStock
                        ? 'Out of Stock'
                        : item.lowStock
                        ? `Only ${item.availableStock} left`
                        : 'In Stock'}
                    </span>
                  </div>
                  <p className="mt-3 text-xs font-bold uppercase text-shopzy-purple">
                    {item.brandName}
                  </p>
                  <Link
                    to={`/product/${item.productSlug}`}
                    className="mt-1 block text-sm font-bold text-shopzy-ink hover:text-shopzy-purple line-clamp-2"
                  >
                    {item.name}
                  </Link>
                  <div className="mt-2">
                    <PriceDisplay
                      price={Number(item.price)}
                      originalPrice={Number(item.originalPrice)}
                      size="sm"
                    />
                  </div>
                </div>

                <div className="mt-4 flex gap-2">
                  <Button
                    size="sm"
                    fullWidth
                    disabled={!item.inStock}
                    onClick={() => moveServerWishlistToCart(item.productId)}
                  >
                    <ShoppingCart className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>{item.inStock ? 'Move to Cart' : 'Unavailable'}</span>
                  </Button>
                  <Button
                    size="sm"
                    variant="outline"
                    aria-label={`Remove ${item.name} from wishlist`}
                    onClick={() => removeServerWishlistItem(item.productId)}
                  >
                    <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
                  </Button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: 'Wishlist' }]} />

      <div className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-shopzy-lilac bg-shopzy-lavender/50 px-4 py-3 text-xs text-shopzy-ink">
        <p>
          <strong>Guest Wishlist Preview:</strong> Sign in to sync your saved items across devices and
          see live stock updates.
        </p>
        <Link
          to="/login"
          className="rounded-xl bg-shopzy-purple px-3.5 py-1.5 font-bold text-white transition hover:bg-shopzy-lilac"
        >
          Sign In
        </Link>
      </div>

      {guestWishlistItems.length === 0 ? (
        <EmptyState
          title="Your wishlist is empty"
          description="Click the heart icon on any product card to save items here."
          actionLabel="Explore Products"
          actionTo="/catalog"
          icon={<Heart className="h-6 w-6" aria-hidden="true" />}
        />
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {guestWishlistItems.map((product) => (
            <div
              key={product.id}
              className="flex flex-col justify-between rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card"
            >
              <div>
                <ProductImage
                  src={product.primaryImageUrl}
                  alt={product.name}
                  className="aspect-[4/3] w-full rounded-xl"
                />
                <p className="mt-3 text-xs font-bold uppercase text-shopzy-purple">
                  {product.brandName}
                </p>
                <Link
                  to={`/product/${product.slug}`}
                  className="mt-1 block text-sm font-bold text-shopzy-ink hover:text-shopzy-purple line-clamp-2"
                >
                  {product.name}
                </Link>
                <div className="mt-2">
                  <PriceDisplay
                    price={Number(product.price)}
                    originalPrice={Number(product.originalPrice)}
                    size="sm"
                  />
                </div>
              </div>

              <div className="mt-4 flex gap-2">
                <Button size="sm" fullWidth onClick={() => addToPreviewCart(product)}>
                  <ShoppingCart className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Move to Cart</span>
                </Button>
                <Button
                  size="sm"
                  variant="outline"
                  aria-label={`Remove ${product.name} from wishlist`}
                  onClick={() => togglePreviewWishlist(product)}
                >
                  <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
                </Button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
