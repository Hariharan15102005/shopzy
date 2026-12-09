import type { ProductSummaryDto } from '../../../types/catalog';
import { SectionHeading } from '../../../components/common/SectionHeading';
import { ProductCard } from '../../../components/product/ProductCard';
import { ProductGridSkeleton } from '../../../components/common/LoadingState';

interface ProductCollectionSectionProps {
  eyebrow?: string;
  title: string;
  subtitle?: string;
  actionLabel?: string;
  actionTo?: string;
  products: ProductSummaryDto[];
  isLoading?: boolean;
}

export function ProductCollectionSection({
  eyebrow,
  title,
  subtitle,
  actionLabel,
  actionTo,
  products,
  isLoading = false,
}: ProductCollectionSectionProps) {
  return (
    <section className="space-y-4">
      <SectionHeading
        eyebrow={eyebrow}
        title={title}
        subtitle={subtitle}
        actionLabel={actionLabel}
        actionTo={actionTo}
      />

      {isLoading ? (
        <ProductGridSkeleton count={4} />
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {products.map((product) => (
            <ProductCard key={product.id} product={product} />
          ))}
        </div>
      )}
    </section>
  );
}
