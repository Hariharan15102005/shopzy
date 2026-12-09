import { Link, useParams, useSearchParams } from 'react-router-dom';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import { useCategoryBySlug, useProducts } from '../../hooks/useCatalog';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { EmptyState } from '../../components/common/EmptyState';
import { ErrorState } from '../../components/common/ErrorState';
import { LoadingState, ProductGridSkeleton } from '../../components/common/LoadingState';
import { ProductCard } from '../../components/product/ProductCard';
import { Button } from '../../components/common/Button';

export function CategoryPage() {
  const { slug } = useParams<{ slug: string }>();
  const [searchParams, setSearchParams] = useSearchParams();
  const activeSub = searchParams.get('sub') ?? '';
  const sortBy = searchParams.get('sort') ?? 'featured';
  const currentPage = Math.max(0, Number(searchParams.get('page') ?? '0') || 0);

  const categoryQuery = useCategoryBySlug(slug);
  const productsQuery = useProducts({
    category: activeSub || slug,
    sort: sortBy,
    page: currentPage,
    size: 12,
  });

  if (categoryQuery.isLoading) {
    return <LoadingState message="Loading department..." />;
  }

  if (categoryQuery.isError || !categoryQuery.data) {
    return (
      <ErrorState
        title="Category unavailable"
        message="Could not load this category from the SHOPZY backend."
        onRetry={() => categoryQuery.refetch()}
      />
    );
  }

  const category = categoryQuery.data;
  const paged = productsQuery.data;
  const products = paged?.content ?? [];

  const updateParam = (key: string, value: string) => {
    const next = new URLSearchParams(searchParams);
    if (!value) next.delete(key);
    else next.set(key, value);
    if (key !== 'page') next.delete('page');
    setSearchParams(next);
  };

  return (
    <div className="space-y-6">
      <Breadcrumbs
        items={[
          { label: 'Categories', to: '/catalog' },
          { label: category.name },
        ]}
      />

      <section className="rounded-2xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
        <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-shopzy-purple">
              Department · {category.productCount} products
            </p>
            <h1 className="mt-1 text-2xl font-extrabold text-shopzy-ink sm:text-3xl">
              {category.name}
            </h1>
            {category.description && (
              <p className="mt-1 text-sm text-shopzy-muted">{category.description}</p>
            )}
          </div>
          <div className="flex flex-wrap items-center gap-2.5">
            <select
              aria-label="Sort category products"
              value={sortBy}
              onChange={(e) => updateParam('sort', e.target.value)}
              className="rounded-xl border border-shopzy-border bg-shopzy-bg px-3 py-2 text-xs font-semibold text-shopzy-ink"
            >
              <option value="featured">Featured</option>
              <option value="price_asc">Price: Low to High</option>
              <option value="price_desc">Price: High to Low</option>
              <option value="rating">Customer Rating</option>
              <option value="discount">Highest Discount</option>
            </select>
            <Link
              to={`/catalog?category=${category.slug}`}
              className="rounded-xl bg-shopzy-lavender px-4 py-2 text-xs font-bold text-shopzy-purple hover:bg-shopzy-lilac/30"
            >
              All Filters
            </Link>
          </div>
        </div>

        <div className="mt-5 flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => updateParam('sub', '')}
            className={`rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
              !activeSub
                ? 'bg-shopzy-purple text-white'
                : 'border border-shopzy-border bg-shopzy-bg text-shopzy-ink hover:border-shopzy-lilac'
            }`}
          >
            All {category.name}
          </button>
          {category.subcategories.map((sub) => (
            <button
              key={sub.slug}
              type="button"
              onClick={() => updateParam('sub', sub.slug)}
              className={`rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                activeSub === sub.slug
                  ? 'bg-shopzy-purple text-white'
                  : 'border border-shopzy-border bg-shopzy-bg text-shopzy-ink hover:border-shopzy-lilac'
              }`}
            >
              {sub.name} ({sub.productCount})
            </button>
          ))}
        </div>
      </section>

      {productsQuery.isLoading ? (
        <ProductGridSkeleton count={4} />
      ) : products.length === 0 ? (
        <EmptyState
          title={`No products found in ${activeSub || category.name}`}
          description="Try selecting another subcategory or browsing all products."
          actionLabel={`View all ${category.name}`}
          actionTo={`/category/${category.slug}`}
        />
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {products.map((product) => (
              <ProductCard key={product.id} product={product} />
            ))}
          </div>

          {paged && paged.totalPages > 1 && (
            <div className="flex items-center justify-between rounded-2xl border border-shopzy-border bg-shopzy-white px-4 py-3 shadow-card">
              <p className="text-xs text-shopzy-muted">
                Page {paged.page + 1} of {paged.totalPages} ({paged.totalElements} items)
              </p>
              <div className="flex gap-2">
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  disabled={paged.first}
                  onClick={() => updateParam('page', String(paged.page - 1))}
                >
                  <ChevronLeft className="h-4 w-4" aria-hidden="true" />
                  <span>Prev</span>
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
            </div>
          )}
        </>
      )}
    </div>
  );
}
