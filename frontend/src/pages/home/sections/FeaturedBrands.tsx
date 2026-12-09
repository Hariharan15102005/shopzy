import { Link } from 'react-router-dom';
import { useBrands } from '../../../hooks/useCatalog';
import { SectionHeading } from '../../../components/common/SectionHeading';

export function FeaturedBrands() {
  const { data: brands = [] } = useBrands();
  const displayBrands = brands.slice(0, 10);

  return (
    <section className="space-y-4">
      <SectionHeading
        eyebrow="Authorized Partners"
        title="Featured Brands"
        subtitle="Explore popular brands across electronics, fashion, home, and fitness"
        actionLabel="Explore Catalog"
        actionTo="/catalog"
      />

      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
        {displayBrands.map((brand) => (
          <Link
            key={brand.id}
            to={`/catalog?brand=${encodeURIComponent(brand.slug)}`}
            className="rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card transition hover:-translate-y-0.5 hover:border-shopzy-lilac hover:shadow-card-hover"
          >
            <p className="text-base font-extrabold text-shopzy-ink">{brand.name}</p>
            <p className="mt-0.5 text-xs text-shopzy-muted">{brand.tagline ?? 'Official Brand'}</p>
            <span className="mt-2.5 inline-block rounded-md bg-shopzy-lavender/70 px-2 py-0.5 text-[10px] font-bold text-shopzy-purple">
              {brand.productCount} products
            </span>
          </Link>
        ))}
      </div>
    </section>
  );
}
