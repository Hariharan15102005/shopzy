import { useProducts } from '../../hooks/useCatalog';
import { HeroBanner } from './sections/HeroBanner';
import { CategoryShowcase } from './sections/CategoryShowcase';
import { ProductCollectionSection } from './sections/ProductCollectionSection';
import { PromoBanners } from './sections/PromoBanners';
import { FeaturedBrands } from './sections/FeaturedBrands';
import { TestimonialsSection } from './sections/TestimonialsSection';
import { NewsletterSection } from './sections/NewsletterSection';

export function HomePage() {
  const dealsQuery = useProducts({ deal: true, sort: 'discount', size: 4 });
  const bestSellersQuery = useProducts({ sort: 'bestselling', size: 4 });
  const trendingQuery = useProducts({ trending: true, sort: 'rating', size: 4 });
  const newArrivalsQuery = useProducts({ newArrival: true, sort: 'newest', size: 4 });

  return (
    <div className="space-y-12">
      <HeroBanner />

      <CategoryShowcase />

      <ProductCollectionSection
        eyebrow="Limited-Time Value"
        title="Today's Deals"
        subtitle="Top price drops across audio, smartwatches, kitchen, and fitness"
        actionLabel="View All Deals"
        actionTo="/deals"
        products={dealsQuery.data?.content ?? []}
        isLoading={dealsQuery.isLoading}
      />

      <PromoBanners />

      <ProductCollectionSection
        eyebrow="Customer Favorites"
        title="Best-Selling Products"
        subtitle="Most-purchased items across India"
        actionLabel="Shop Best Sellers"
        actionTo="/best-sellers"
        products={bestSellersQuery.data?.content ?? []}
        isLoading={bestSellersQuery.isLoading}
      />

      <ProductCollectionSection
        eyebrow="Popular This Week"
        title="Trending Products"
        subtitle="High-demand picks gaining momentum right now"
        actionLabel="Explore Trending"
        actionTo="/catalog?sort=rating"
        products={trendingQuery.data?.content ?? []}
        isLoading={trendingQuery.isLoading}
      />

      <ProductCollectionSection
        eyebrow="Fresh on SHOPZY"
        title="New Arrivals"
        subtitle="Latest additions across electronics, fashion, home, and coffee"
        actionLabel="See New Arrivals"
        actionTo="/new-arrivals"
        products={newArrivalsQuery.data?.content ?? []}
        isLoading={newArrivalsQuery.isLoading}
      />

      <FeaturedBrands />

      <TestimonialsSection />

      <NewsletterSection />
    </div>
  );
}
