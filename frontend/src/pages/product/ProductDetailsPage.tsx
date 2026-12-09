import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  CheckCircle2,
  Heart,
  MapPin,
  RotateCcw,
  ShieldCheck,
  ShoppingCart,
  XCircle,
  Zap,
} from 'lucide-react';
import { useProductBySlug, useRelatedProducts } from '../../hooks/useCatalog';
import { usePreviewUi } from '../../context/PreviewUiContext';
import type { ProductSummaryDto } from '../../types/catalog';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { ErrorState } from '../../components/common/ErrorState';
import { LoadingState } from '../../components/common/LoadingState';
import { ProductImage } from '../../components/common/ProductImage';
import { RatingStars } from '../../components/common/RatingStars';
import { PriceDisplay } from '../../components/common/PriceDisplay';
import { Button } from '../../components/common/Button';
import { ProductCard } from '../../components/product/ProductCard';

export function ProductDetailsPage() {
  const { slug } = useParams<{ slug: string }>();
  const navigate = useNavigate();
  const { deliveryLocation, addToPreviewCart, togglePreviewWishlist, wishlistIds } =
    usePreviewUi();

  const productQuery = useProductBySlug(slug);
  const product = productQuery.data;
  const relatedQuery = useRelatedProducts(product?.id, 4);

  const [selectedImageIdx, setSelectedImageIdx] = useState(0);
  const [selectedVariantIdx, setSelectedVariantIdx] = useState(0);
  const [quantity, setQuantity] = useState(1);

  useEffect(() => {
    setSelectedImageIdx(0);
    setSelectedVariantIdx(0);
    setQuantity(1);
  }, [slug]);

  if (productQuery.isLoading) {
    return <LoadingState message="Loading product details..." />;
  }

  if (productQuery.isError || !product) {
    return (
      <ErrorState
        title="Product not found"
        message="This product could not be loaded from the SHOPZY catalogue API."
        onRetry={() => productQuery.refetch()}
      />
    );
  }

  const gallery =
    product.images.length > 0
      ? product.images
      : [
          {
            id: 0,
            imageUrl: product.primaryImageUrl,
            altText: product.name,
            sortOrder: 0,
            primary: true,
          },
        ];

  const activeVariant = product.variants[selectedVariantIdx];
  const effectivePrice = activeVariant?.priceOverride ?? product.price;
  const effectiveStock = activeVariant ? activeVariant.stockQuantity : product.stockQuantity;
  const inStock = effectiveStock > 0;
  const isWishlisted = wishlistIds.includes(product.id);

  const summarySnapshot: ProductSummaryDto = {
    id: product.id,
    sku: activeVariant?.variantSku ?? product.sku,
    name: product.name,
    slug: product.slug,
    brandName: product.brandName,
    brandSlug: product.brandSlug,
    categoryName: product.categoryName,
    categorySlug: product.categorySlug,
    parentCategoryName: product.parentCategoryName,
    parentCategorySlug: product.parentCategorySlug,
    price: effectivePrice,
    originalPrice: product.originalPrice,
    discountPercent: product.discountPercent,
    ratingAverage: product.ratingAverage,
    reviewCount: product.reviewCount,
    stockQuantity: effectiveStock,
    inStock,
    badgeLabel: product.badgeLabel,
    primaryImageUrl: product.primaryImageUrl,
    dealOfDay: false,
    trending: false,
    newArrival: false,
  };

  return (
    <div className="space-y-10">
      <Breadcrumbs
        items={[
          { label: product.parentCategoryName, to: `/category/${product.parentCategorySlug}` },
          {
            label: product.categoryName,
            to: `/category/${product.parentCategorySlug}?sub=${product.categorySlug}`,
          },
          { label: product.name },
        ]}
      />

      <section className="grid gap-8 rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card lg:grid-cols-12">
        <div className="space-y-3 lg:col-span-5">
          <div className="overflow-hidden rounded-2xl border border-shopzy-border bg-shopzy-bg">
            <ProductImage
              src={gallery[selectedImageIdx]?.imageUrl ?? product.primaryImageUrl}
              alt={gallery[selectedImageIdx]?.altText ?? product.name}
              className="aspect-square w-full"
            />
          </div>
          {gallery.length > 1 && (
            <div className="flex flex-wrap gap-2.5">
              {gallery.map((img, idx) => (
                <button
                  key={`${img.id}-${idx}`}
                  type="button"
                  onClick={() => setSelectedImageIdx(idx)}
                  aria-label={`View image ${idx + 1}`}
                  className={`overflow-hidden rounded-xl border-2 transition ${
                    selectedImageIdx === idx
                      ? 'border-shopzy-purple'
                      : 'border-shopzy-border hover:border-shopzy-lilac'
                  }`}
                >
                  <ProductImage
                    src={img.imageUrl}
                    alt={img.altText ?? `${product.name} view ${idx + 1}`}
                    className="h-16 w-16"
                  />
                </button>
              ))}
            </div>
          )}
        </div>

        <div className="space-y-5 lg:col-span-7">
          <div>
            <div className="flex flex-wrap items-center gap-2 text-xs font-semibold text-shopzy-purple">
              <span>{product.brandName}</span>
              <span className="text-shopzy-border">•</span>
              <span className="font-mono text-shopzy-muted">
                SKU: {activeVariant?.variantSku ?? product.sku}
              </span>
            </div>
            <h1 className="mt-1.5 text-2xl font-extrabold text-shopzy-ink sm:text-3xl">
              {product.name}
            </h1>
            <div className="mt-2.5 flex flex-wrap items-center gap-3">
              <RatingStars
                rating={Number(product.ratingAverage)}
                reviewCount={product.reviewCount}
                size="md"
              />
              {inStock ? (
                effectiveStock <= 10 ? (
                  <span className="inline-flex items-center gap-1 rounded-full bg-amber-50 px-2.5 py-0.5 text-xs font-semibold text-amber-800">
                    <CheckCircle2 className="h-3.5 w-3.5" aria-hidden="true" />
                    Low Stock (Only {effectiveStock} left)
                  </span>
                ) : (
                  <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-700">
                    <CheckCircle2 className="h-3.5 w-3.5" aria-hidden="true" />
                    In Stock ({effectiveStock} available)
                  </span>
                )
              ) : (
                <span className="inline-flex items-center gap-1 rounded-full bg-rose-50 px-2.5 py-0.5 text-xs font-semibold text-rose-700">
                  <XCircle className="h-3.5 w-3.5" aria-hidden="true" />
                  Out of Stock
                </span>
              )}
            </div>
          </div>

          <div className="border-y border-shopzy-border py-4">
            <PriceDisplay
              price={Number(effectivePrice)}
              originalPrice={Number(product.originalPrice)}
              size="lg"
            />
            <p className="mt-1 text-xs text-shopzy-muted">Inclusive of all taxes</p>
          </div>

          <div className="space-y-2">
            <p className="text-sm font-medium text-shopzy-ink">{product.shortDescription}</p>
            <p className="text-xs leading-relaxed text-shopzy-muted">{product.description}</p>
          </div>

          {product.variants.length > 0 && (
            <div>
              <p className="text-xs font-bold uppercase tracking-wider text-shopzy-muted">
                Available Options
              </p>
              <div className="mt-2 flex flex-wrap gap-2">
                {product.variants.map((variant, idx) => {
                  const label = [variant.color, variant.size].filter(Boolean).join(' · ');
                  return (
                    <button
                      key={variant.id}
                      type="button"
                      onClick={() => {
                        setSelectedVariantIdx(idx);
                        setQuantity(1);
                      }}
                      className={`rounded-xl border px-3 py-1.5 text-xs font-semibold transition ${
                        selectedVariantIdx === idx
                          ? 'border-shopzy-purple bg-shopzy-lavender text-shopzy-purple'
                          : 'border-shopzy-border bg-shopzy-white text-shopzy-ink hover:border-shopzy-lilac'
                      }`}
                    >
                      {label || variant.variantSku}
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          <div className="flex flex-wrap items-center gap-3">
            <div className="inline-flex items-center rounded-xl border border-shopzy-border bg-shopzy-bg">
              <button
                type="button"
                aria-label="Decrease quantity"
                disabled={!inStock}
                onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                className="px-3 py-2 text-sm font-bold text-shopzy-ink hover:text-shopzy-purple disabled:opacity-40"
              >
                -
              </button>
              <span className="px-3 text-sm font-bold text-shopzy-ink">{quantity}</span>
              <button
                type="button"
                aria-label="Increase quantity"
                disabled={!inStock || quantity >= Math.min(10, effectiveStock)}
                onClick={() => setQuantity((q) => Math.min(10, Math.min(effectiveStock, q + 1)))}
                className="px-3 py-2 text-sm font-bold text-shopzy-ink hover:text-shopzy-purple disabled:opacity-40"
              >
                +
              </button>
            </div>

            <Button
              type="button"
              disabled={!inStock}
              onClick={() => addToPreviewCart(summarySnapshot, quantity, activeVariant?.id ?? null)}
            >
              <ShoppingCart className="h-4 w-4" aria-hidden="true" />
              <span>{inStock ? 'Add to Cart' : 'Out of Stock'}</span>
            </Button>

            <Button
              type="button"
              variant="secondary"
              disabled={!inStock}
              onClick={() => {
                addToPreviewCart(summarySnapshot, quantity, activeVariant?.id ?? null);
                navigate('/checkout');
              }}
            >
              <Zap className="h-4 w-4" aria-hidden="true" />
              <span>Buy Now</span>
            </Button>

            <Button
              type="button"
              variant="outline"
              onClick={() => togglePreviewWishlist(summarySnapshot)}
            >
              <Heart
                className={`h-4 w-4 ${isWishlisted ? 'fill-shopzy-purple text-shopzy-purple' : ''}`}
                aria-hidden="true"
              />
              <span>{isWishlisted ? 'Saved' : 'Wishlist'}</span>
            </Button>
          </div>

          <div className="grid gap-3 rounded-2xl border border-shopzy-border bg-shopzy-bg p-4 text-xs sm:grid-cols-3">
            <div className="flex items-start gap-2">
              <MapPin className="mt-0.5 h-4 w-4 shrink-0 text-shopzy-purple" aria-hidden="true" />
              <div>
                <p className="font-bold text-shopzy-ink">
                  Deliver to {deliveryLocation.city} ({deliveryLocation.pincode})
                </p>
                <p className="text-shopzy-muted">Estimated in 2–4 business days</p>
              </div>
            </div>
            <div className="flex items-start gap-2">
              <RotateCcw className="mt-0.5 h-4 w-4 shrink-0 text-shopzy-purple" aria-hidden="true" />
              <div>
                <p className="font-bold text-shopzy-ink">Return Policy</p>
                <p className="text-shopzy-muted">{product.returnPolicy ?? '10-day returnable'}</p>
              </div>
            </div>
            <div className="flex items-start gap-2">
              <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-shopzy-purple" aria-hidden="true" />
              <div>
                <p className="font-bold text-shopzy-ink">Warranty</p>
                <p className="text-shopzy-muted">
                  {product.warrantyInfo ?? 'Standard Manufacturer Warranty'}
                </p>
              </div>
            </div>
          </div>

          {Object.keys(product.specifications).length > 0 && (
            <div>
              <h2 className="text-sm font-bold uppercase tracking-wider text-shopzy-muted">
                Specifications
              </h2>
              <dl className="mt-2 divide-y divide-shopzy-border rounded-2xl border border-shopzy-border bg-shopzy-white">
                {Object.entries(product.specifications).map(([key, value]) => (
                  <div key={key} className="grid grid-cols-3 px-4 py-2.5 text-xs">
                    <dt className="font-semibold text-shopzy-muted">{key}</dt>
                    <dd className="col-span-2 font-medium text-shopzy-ink">{value}</dd>
                  </div>
                ))}
              </dl>
            </div>
          )}
        </div>
      </section>

      {relatedQuery.data && relatedQuery.data.length > 0 && (
        <section className="space-y-4">
          <h2 className="text-xl font-extrabold text-shopzy-ink">Related Products</h2>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {relatedQuery.data.map((item) => (
              <ProductCard key={item.id} product={item} />
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
