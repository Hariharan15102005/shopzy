import { Link } from 'react-router-dom';
import {
  BookOpen,
  Dumbbell,
  Gamepad2,
  Laptop,
  Shirt,
  ShoppingBasket,
  Sofa,
  Sparkles,
} from 'lucide-react';
import { useCategories } from '../../../hooks/useCatalog';
import { SectionHeading } from '../../../components/common/SectionHeading';

const iconMap: Record<string, typeof Laptop> = {
  laptop: Laptop,
  shirt: Shirt,
  sofa: Sofa,
  sparkles: Sparkles,
  book: BookOpen,
  dumbbell: Dumbbell,
  gamepad: Gamepad2,
  shoppingBasket: ShoppingBasket,
};

export function CategoryShowcase() {
  const { data: categories = [], isLoading } = useCategories();

  return (
    <section className="space-y-4">
      <SectionHeading
        eyebrow="Browse Departments"
        title="Shop by Category"
        subtitle="Eight core departments designed for everyday Indian households"
        actionLabel="View Full Catalog"
        actionTo="/catalog"
      />

      {isLoading ? (
        <div className="grid grid-cols-2 gap-3.5 sm:grid-cols-4 lg:grid-cols-8">
          {Array.from({ length: 8 }).map((_, idx) => (
            <div
              key={idx}
              className="h-32 animate-pulse rounded-2xl border border-shopzy-border bg-shopzy-white"
            />
          ))}
        </div>
      ) : (
        <div className="grid grid-cols-2 gap-3.5 sm:grid-cols-4 lg:grid-cols-8">
          {categories.map((category) => {
            const Icon = iconMap[category.iconName ?? 'laptop'] ?? Laptop;
            return (
              <Link
                key={category.id}
                to={`/category/${category.slug}`}
                className="group flex flex-col items-center rounded-2xl border border-shopzy-border bg-shopzy-white p-4 text-center shadow-card transition-all duration-200 hover:-translate-y-0.5 hover:border-shopzy-lilac hover:shadow-card-hover"
              >
                <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-shopzy-lavender text-shopzy-purple transition group-hover:bg-shopzy-purple group-hover:text-white">
                  <Icon className="h-5 w-5" aria-hidden="true" />
                </div>
                <h3 className="mt-3 text-xs font-bold text-shopzy-ink sm:text-sm">
                  {category.name}
                </h3>
                <p className="mt-1 text-[11px] font-medium text-shopzy-muted">
                  {category.productCount} items
                </p>
              </Link>
            );
          })}
        </div>
      )}
    </section>
  );
}
