import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { ChevronLeft, ChevronRight, SlidersHorizontal, X } from 'lucide-react';
import { useBrands, useCategories, useProducts } from '../../hooks/useCatalog';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { EmptyState } from '../../components/common/EmptyState';
import { ErrorState } from '../../components/common/ErrorState';
import { ProductGridSkeleton } from '../../components/common/LoadingState';
import { ProductCard } from '../../components/product/ProductCard';
import { Button } from '../../components/common/Button';

interface CatalogPageProps {
  presetMode?: 'all' | 'deals' | 'bestsellers' | 'new-arrivals';
}

export function CatalogPage({ presetMode = 'all' }: CatalogPageProps) {
  const [searchParams, setSearchParams] = useSearchParams();
  const [mobileDrawerOpen, setMobileDrawerOpen] = useState(false);

  const query = (searchParams.get('q') ?? '').trim();
  const selectedCategory = searchParams.get('category') ?? 'all';
  const selectedBrand = searchParams.get('brand') ?? 'all';
  const minPriceStr = searchParams.get('minPrice') ?? '';
  const maxPriceStr = searchParams.get('maxPrice') ?? '';
  const minRatingStr = searchParams.get('minRating') ?? '';
  const inStockOnly = searchParams.get('inStock') === 'true';
  const minDiscountStr = searchParams.get('minDiscount') ?? '';
  const sortBy =
    searchParams.get('sort') ??
    (presetMode === 'deals'
      ? 'discount'
      : presetMode === 'bestsellers'
      ? 'bestselling'
      : presetMode === 'new-arrivals'
      ? 'newest'
      : 'featured');
  const currentPage = Math.max(0, Number(searchParams.get('page') ?? '0') || 0);

  const [priceDraftMin, setPriceDraftMin] = useState(minPriceStr);
  const [priceDraftMax, setPriceDraftMax] = useState(maxPriceStr);

  const { data: categories = [] } = useCategories();
  const { data: brands = [] } = useBrands(selectedCategory !== 'all' ? selectedCategory : undefined);

  const productsQuery = useProducts({
    q: query || undefined,
    category: selectedCategory !== 'all' ? selectedCategory : undefined,
    brand: selectedBrand !== 'all' ? selectedBrand : undefined,
    minPrice: minPriceStr ? Number(minPriceStr) : undefined,
    maxPrice: maxPriceStr ? Number(maxPriceStr) : undefined,
    minRating: minRatingStr ? Number(minRatingStr) : undefined,
    inStock: inStockOnly ? true : undefined,
    minDiscount: minDiscountStr ? Number(minDiscountStr) : undefined,
    deal: presetMode === 'deals' ? true : undefined,
    bestSeller: presetMode === 'bestsellers' ? true : undefined,
    newArrival: presetMode === 'new-arrivals' ? true : undefined,
    sort: sortBy,
    page: currentPage,
    size: 12,
  });

  const paged = productsQuery.data;
  const products = paged?.content ?? [];

  const pageTitle =
    presetMode === 'deals'
      ? "Today's Deals"
      : presetMode === 'bestsellers'
      ? 'Best Sellers'
      : presetMode === 'new-arrivals'
      ? 'New Arrivals'
      : query
      ? `Search Results for "${query}"`
      : 'All Products';

  const updateParam = (key: string, value: string) => {
    const next = new URLSearchParams(searchParams);
    if (!value || value === 'all' || value === 'featured') {
      next.delete(key);
    } else {
      next.set(key, value);
    }
    if (key !== 'page') {
      next.delete('page');
    }
    setSearchParams(next);
  };

  const applyPriceRange = () => {
    const next = new URLSearchParams(searchParams);
    if (priceDraftMin.trim()) next.set('minPrice', priceDraftMin.trim());
    else next.delete('minPrice');
    if (priceDraftMax.trim()) next.set('maxPrice', priceDraftMax.trim());
    else next.delete('maxPrice');
    next.delete('page');
    setSearchParams(next);
  };

  const clearAllFilters = () => {
    setPriceDraftMin('');
    setPriceDraftMax('');
    setSearchParams(new URLSearchParams());
  };

  const hasActiveFilters = Boolean(
    query ||
      selectedCategory !== 'all' ||
      selectedBrand !== 'all' ||
      minPriceStr ||
      maxPriceStr ||
      minRatingStr ||
      inStockOnly ||
      minDiscountStr
  );

  const filterPanel = (
    <div className="space-y-5">
      <div>
        <h3 className="text-xs font-bold uppercase tracking-wider text-shopzy-muted">Category</h3>
        <div className="mt-2 space-y-1">
          <button
            type="button"
            onClick={() => updateParam('category', 'all')}
            className={`block w-full rounded-lg px-2.5 py-1.5 text-left text-xs font-semibold ${
              selectedCategory === 'all'
                ? 'bg-shopzy-lavender text-shopzy-purple'
                : 'text-shopzy-ink hover:bg-shopzy-bg'
            }`}
          >
            All Categories
          </button>
          {categories.map((cat) => (
            <button
              key={cat.id}
              type="button"
              onClick={() => updateParam('category', cat.slug)}
              className={`flex w-full items-center justify-between rounded-lg px-2.5 py-1.5 text-left text-xs font-semibold ${
                selectedCategory === cat.slug
                  ? 'bg-shopzy-lavender text-shopzy-purple'
                  : 'text-shopzy-ink hover:bg-shopzy-bg'
              }`}
            >
              <span>{cat.name}</span>
              <span className="text-[11px] text-shopzy-muted">{cat.productCount}</span>
            </button>
          ))}
        </div>
      </div>

      <div className="border-t border-shopzy-border pt-4">
        <h3 className="text-xs font-bold uppercase tracking-wider text-shopzy-muted">
          Price Range (INR)
        </h3>
        <div className="mt-2 flex items-center gap-2">
          <input
            type="number"
            min={0}
            aria-label="Minimum price"
            placeholder="Min ₹"
            value={priceDraftMin}
            onChange={(e) => setPriceDraftMin(e.target.value)}
            className="w-full rounded-lg border border-shopzy-border bg-shopzy-bg px-2.5 py-1.5 text-xs text-shopzy-ink focus:border-shopzy-purple focus:outline-none"
          />
          <span className="text-xs text-shopzy-muted">-</span>
          <input
            type="number"
            min={0}
            aria-label="Maximum price"
            placeholder="Max ₹"
            value={priceDraftMax}
            onChange={(e) => setPriceDraftMax(e.target.value)}
            className="w-full rounded-lg border border-shopzy-border bg-shopzy-bg px-2.5 py-1.5 text-xs text-shopzy-ink focus:border-shopzy-purple focus:outline-none"
          />
        </div>
        <Button
          type="button"
          variant="secondary"
          size="sm"
          fullWidth
          onClick={applyPriceRange}
          className="mt-2"
        >
          Apply Price
        </Button>
      </div>

      <div className="border-t border-shopzy-border pt-4">
        <h3 className="text-xs font-bold uppercase tracking-wider text-shopzy-muted">
          Customer Rating
        </h3>
        <div className="mt-2 space-y-1">
          {[
            { label: 'Any Rating', value: '' },
            { label: '4.5★ & Up', value: '4.5' },
            { label: '4.0★ & Up', value: '4.0' },
            { label: '3.5★ & Up', value: '3.5' },
          ].map((opt) => (
            <button
              key={opt.label}
              type="button"
              onClick={() => updateParam('minRating', opt.value)}
              className={`block w-full rounded-lg px-2.5 py-1.5 text-left text-xs font-semibold ${
                minRatingStr === opt.value
                  ? 'bg-shopzy-lavender text-shopzy-purple'
                  : 'text-shopzy-ink hover:bg-shopzy-bg'
              }`}
            >
              {opt.label}
            </button>
          ))}
        </div>
      </div>

      <div className="border-t border-shopzy-border pt-4">
        <h3 className="text-xs font-bold uppercase tracking-wider text-shopzy-muted">
          Discount &amp; Availability
        </h3>
        <label className="mt-2 flex cursor-pointer items-center gap-2 text-xs font-semibold text-shopzy-ink">
          <input
            type="checkbox"
            checked={inStockOnly}
            onChange={(e) => updateParam('inStock', e.target.checked ? 'true' : '')}
            className="h-4 w-4 rounded border-shopzy-border accent-shopzy-purple"
          />
          <span>In Stock Only</span>
        </label>

        <div className="mt-2.5 flex flex-wrap gap-1.5">
          {['10', '25', '40'].map((pct) => (
            <button
              key={pct}
              type="button"
              onClick={() => updateParam('minDiscount', minDiscountStr === pct ? '' : pct)}
              className={`rounded-full px-2.5 py-1 text-[11px] font-bold transition ${
                minDiscountStr === pct
                  ? 'bg-shopzy-purple text-white'
                  : 'border border-shopzy-border bg-shopzy-bg text-shopzy-ink hover:border-shopzy-lilac'
              }`}
            >
              {pct}%+ Off
            </button>
          ))}
        </div>
      </div>

      <div className="border-t border-shopzy-border pt-4">
        <h3 className="text-xs font-bold uppercase tracking-wider text-shopzy-muted">Brand</h3>
        <div className="mt-2 max-h-56 space-y-1 overflow-y-auto pr-1">
          <button
            type="button"
            onClick={() => updateParam('brand', 'all')}
            className={`block w-full rounded-lg px-2.5 py-1.5 text-left text-xs font-semibold ${
              selectedBrand === 'all'
                ? 'bg-shopzy-lavender text-shopzy-purple'
                : 'text-shopzy-ink hover:bg-shopzy-bg'
            }`}
          >
            All Brands
          </button>
          {brands.map((brand) => (
            <button
              key={brand.id}
              type="button"
              onClick={() => updateParam('brand', brand.slug)}
              className={`flex w-full items-center justify-between rounded-lg px-2.5 py-1.5 text-left text-xs font-semibold ${
                selectedBrand.toLowerCase() === brand.slug.toLowerCase() ||
                selectedBrand.toLowerCase() === brand.name.toLowerCase()
                  ? 'bg-shopzy-lavender text-shopzy-purple'
                  : 'text-shopzy-ink hover:bg-shopzy-bg'
              }`}
            >
              <span>{brand.name}</span>
              <span className="text-[11px] text-shopzy-muted">{brand.productCount}</span>
            </button>
          ))}
        </div>
      </div>
    </div>
  );

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: pageTitle }]} />

      <div className="flex flex-col justify-between gap-4 rounded-2xl border border-shopzy-border bg-shopzy-white p-5 shadow-card sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-extrabold text-shopzy-ink">{pageTitle}</h1>
          <p className="mt-1 text-xs text-shopzy-muted">
            {paged
              ? `Showing ${products.length} of ${paged.totalElements} products`
              : 'Loading products from SHOPZY catalogue...'}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => setMobileDrawerOpen(true)}
            className="lg:hidden"
          >
            <SlidersHorizontal className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Filters</span>
          </Button>

          <label htmlFor="catalog-sort" className="text-xs font-semibold text-shopzy-muted">
            Sort:
          </label>
          <select
            id="catalog-sort"
            value={sortBy}
            onChange={(e) => updateParam('sort', e.target.value)}
            className="rounded-xl border border-shopzy-border bg-shopzy-bg px-3 py-2 text-xs font-semibold text-shopzy-ink focus:border-shopzy-purple focus:outline-none"
          >
            <option value="featured">Featured</option>
            <option value="price_asc">Price: Low to High</option>
            <option value="price_desc">Price: High to Low</option>
            <option value="rating">Customer Rating</option>
            <option value="newest">Newest Arrivals</option>
            <option value="bestselling">Best Selling</option>
            <option value="discount">Highest Discount</option>
          </select>
        </div>
      </div>

      {hasActiveFilters && (
        <div className="flex flex-wrap items-center gap-2">
          {query && (
            <button
              type="button"
              onClick={() => updateParam('q', '')}
              className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-semibold text-shopzy-purple"
            >
              <span>Search: {query}</span>
              <X className="h-3 w-3" aria-hidden="true" />
            </button>
          )}
          {selectedCategory !== 'all' && (
            <button
              type="button"
              onClick={() => updateParam('category', 'all')}
              className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-semibold text-shopzy-purple"
            >
              <span>Category: {selectedCategory}</span>
              <X className="h-3 w-3" aria-hidden="true" />
            </button>
          )}
          {selectedBrand !== 'all' && (
            <button
              type="button"
              onClick={() => updateParam('brand', 'all')}
              className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-semibold text-shopzy-purple"
            >
              <span>Brand: {selectedBrand}</span>
              <X className="h-3 w-3" aria-hidden="true" />
            </button>
          )}
          {(minPriceStr || maxPriceStr) && (
            <button
              type="button"
              onClick={() => {
                setPriceDraftMin('');
                setPriceDraftMax('');
                const next = new URLSearchParams(searchParams);
                next.delete('minPrice');
                next.delete('maxPrice');
                setSearchParams(next);
              }}
              className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-semibold text-shopzy-purple"
            >
              <span>
                Price: ₹{minPriceStr || '0'} – ₹{maxPriceStr || 'Any'}
              </span>
              <X className="h-3 w-3" aria-hidden="true" />
            </button>
          )}
          {minRatingStr && (
            <button
              type="button"
              onClick={() => updateParam('minRating', '')}
              className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-semibold text-shopzy-purple"
            >
              <span>{minRatingStr}★ &amp; Up</span>
              <X className="h-3 w-3" aria-hidden="true" />
            </button>
          )}
          {inStockOnly && (
            <button
              type="button"
              onClick={() => updateParam('inStock', '')}
              className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-semibold text-shopzy-purple"
            >
              <span>In Stock Only</span>
              <X className="h-3 w-3" aria-hidden="true" />
            </button>
          )}
          {minDiscountStr && (
            <button
              type="button"
              onClick={() => updateParam('minDiscount', '')}
              className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-semibold text-shopzy-purple"
            >
              <span>{minDiscountStr}%+ Off</span>
              <X className="h-3 w-3" aria-hidden="true" />
            </button>
          )}
          <button
            type="button"
            onClick={clearAllFilters}
            className="text-xs font-bold text-shopzy-purple hover:underline"
          >
            Clear All Filters
          </button>
        </div>
      )}

      {/* Mobile Filter Drawer */}
      {mobileDrawerOpen && (
        <div
          className="fixed inset-0 z-50 flex lg:hidden"
          role="dialog"
          aria-modal="true"
          aria-label="Product Filters"
        >
          <div
            className="fixed inset-0 bg-shopzy-ink/40"
            onClick={() => setMobileDrawerOpen(false)}
          />
          <div className="relative z-10 flex h-full w-80 max-w-[85vw] flex-col bg-shopzy-white p-5 shadow-xl">
            <div className="flex items-center justify-between border-b border-shopzy-border pb-3">
              <h2 className="text-base font-extrabold text-shopzy-ink">Filter Products</h2>
              <button
                type="button"
                onClick={() => setMobileDrawerOpen(false)}
                aria-label="Close filters"
                className="rounded-lg p-1 text-shopzy-muted hover:bg-shopzy-bg"
              >
                <X className="h-5 w-5" aria-hidden="true" />
              </button>
            </div>
            <div className="mt-4 flex-1 overflow-y-auto">{filterPanel}</div>
          </div>
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-12">
        <aside className="hidden rounded-2xl border border-shopzy-border bg-shopzy-white p-5 shadow-card lg:col-span-3 lg:block lg:self-start">
          {filterPanel}
        </aside>

        <div className="space-y-6 lg:col-span-9">
          {productsQuery.isLoading ? (
            <ProductGridSkeleton count={6} />
          ) : productsQuery.isError ? (
            <ErrorState
              title="Unable to load products"
              message="Could not connect to the SHOPZY product catalogue API. Please ensure the Spring Boot backend is running."
              onRetry={() => productsQuery.refetch()}
            />
          ) : products.length === 0 ? (
            <EmptyState
              title="No matching products found"
              description="Try clearing one of your active filters or searching another keyword."
              actionLabel="Reset Catalog Filters"
              actionTo="/catalog"
            />
          ) : (
            <>
              <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
                {products.map((product) => (
                  <ProductCard key={product.id} product={product} />
                ))}
              </div>

              {paged && paged.totalPages > 1 && (
                <nav
                  aria-label="Catalog pagination"
                  className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-shopzy-border bg-shopzy-white px-4 py-3 shadow-card"
                >
                  <p className="text-xs font-medium text-shopzy-muted">
                    Page <span className="font-bold text-shopzy-ink">{paged.page + 1}</span> of{' '}
                    <span className="font-bold text-shopzy-ink">{paged.totalPages}</span>
                  </p>

                  <div className="flex items-center gap-1.5">
                    <Button
                      type="button"
                      variant="outline"
                      size="sm"
                      disabled={paged.first}
                      onClick={() => updateParam('page', String(paged.page - 1))}
                    >
                      <ChevronLeft className="h-4 w-4" aria-hidden="true" />
                      <span>Previous</span>
                    </Button>
                    <Button
                      type="button"
                      variant="outline"
                      size="sm"
                      disabled={paged.last}
                      onClick={() => updateParam('page', String(paged.page + 1))}
                    >
                      <span>Next</span>
                      <ChevronRight className="h-4 w-4" aria-hidden="true" />
                    </Button>
                  </div>
                </nav>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
