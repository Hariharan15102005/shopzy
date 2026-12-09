import { Link } from 'react-router-dom';
import { Heart, ShoppingCart } from 'lucide-react';
import type { ProductSummaryDto } from '../../types/catalog';
import { usePreviewUi } from '../../context/PreviewUiContext';
import { ProductImage } from '../common/ProductImage';
import { RatingStars } from '../common/RatingStars';
import { PriceDisplay } from '../common/PriceDisplay';
import { Button } from '../common/Button';

interface ProductCardProps {
  product: ProductSummaryDto;
}

export function ProductCard({ product }: ProductCardProps) {
  const { addToPreviewCart, togglePreviewWishlist, wishlistIds } = usePreviewUi();
  const isWishlisted = wishlistIds.includes(product.id);
  const inStock = product.inStock && product.stockQuantity > 0;

  return (
    <article className="group flex flex-col justify-between overflow-hidden rounded-2xl border border-shopzy-border bg-shopzy-white p-3.5 shadow-card transition-all duration-200 hover:-translate-y-0.5 hover:border-shopzy-lilac hover:shadow-card-hover">
      <div>
        <div className="relative overflow-hidden rounded-xl bg-shopzy-bg">
          <Link to={`/product/${product.slug}`} className="block aspect-[4/3] overflow-hidden">
            <ProductImage
              src={product.primaryImageUrl}
              alt={product.name}
              className="h-full w-full transition-transform duration-300 group-hover:scale-105"
            />
          </Link>

          {product.badgeLabel && (
            <span className="absolute left-2.5 top-2.5 rounded-full bg-shopzy-purple px-2.5 py-0.5 text-[11px] font-bold text-white shadow-sm">
              {product.badgeLabel}
            </span>
          )}

          <button
            type="button"
            onClick={() => togglePreviewWishlist(product)}
            aria-label={
              isWishlisted
                ? `Remove ${product.name} from wishlist`
                : `Add ${product.name} to wishlist`
            }
            className={`absolute right-2.5 top-2.5 flex h-8 w-8 items-center justify-center rounded-full border bg-shopzy-white/95 shadow-sm transition ${
              isWishlisted
                ? 'border-shopzy-purple text-shopzy-purple'
                : 'border-shopzy-border text-shopzy-muted hover:border-shopzy-lilac hover:text-shopzy-purple'
            }`}
          >
            <Heart className={`h-4 w-4 ${isWishlisted ? 'fill-shopzy-purple' : ''}`} aria-hidden="true" />
          </button>
        </div>

        <div className="mt-3 space-y-1.5">
          <div className="flex items-center justify-between text-[11px] font-semibold uppercase tracking-wide text-shopzy-muted">
            <span>{product.brandName}</span>
            <span
              className={
                !inStock
                  ? 'text-rose-600'
                  : product.stockQuantity <= 10
                  ? 'text-amber-700'
                  : 'text-emerald-700'
              }
            >
              {inStock
                ? product.stockQuantity <= 10
                  ? `Only ${product.stockQuantity} left`
                  : 'In Stock'
                : 'Out of Stock'}
            </span>
          </div>

          <Link
            to={`/product/${product.slug}`}
            className="block text-sm font-bold leading-snug text-shopzy-ink transition hover:text-shopzy-purple line-clamp-2"
          >
            {product.name}
          </Link>

          <RatingStars rating={Number(product.ratingAverage)} reviewCount={product.reviewCount} />
        </div>
      </div>

      <div className="mt-3 space-y-3 border-t border-shopzy-border/70 pt-3">
        <PriceDisplay
          price={Number(product.price)}
          originalPrice={Number(product.originalPrice)}
          size="sm"
        />
        <Button
          type="button"
          variant="secondary"
          size="sm"
          fullWidth
          disabled={!inStock}
          onClick={() => addToPreviewCart(product)}
        >
          <ShoppingCart className="h-3.5 w-3.5" aria-hidden="true" />
          <span>{inStock ? 'Add to Cart' : 'Out of Stock'}</span>
        </Button>
      </div>
    </article>
  );
}
