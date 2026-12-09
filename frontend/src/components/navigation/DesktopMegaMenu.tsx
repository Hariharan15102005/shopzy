import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ChevronRight } from 'lucide-react';
import { useCategories } from '../../hooks/useCatalog';

interface DesktopMegaMenuProps {
  onClose: () => void;
}

export function DesktopMegaMenu({ onClose }: DesktopMegaMenuProps) {
  const { data: categories = [], isLoading } = useCategories();
  const [activeCatId, setActiveCatId] = useState<number | null>(null);

  useEffect(() => {
    if (categories.length > 0 && activeCatId === null) {
      setActiveCatId(categories[0].id);
    }
  }, [categories, activeCatId]);

  const activeCategory = categories.find((cat) => cat.id === activeCatId) ?? categories[0];

  return (
    <div
      className="absolute left-0 right-0 top-full z-40 border-b border-t border-shopzy-border bg-shopzy-white shadow-card-hover"
      role="region"
      aria-label="All Categories Mega Menu"
    >
      <div className="mx-auto max-w-7xl px-6 py-6">
        {isLoading ? (
          <p className="text-xs text-shopzy-muted">Loading categories...</p>
        ) : categories.length === 0 ? (
          <p className="text-xs text-shopzy-muted">
            Categories are currently unavailable. Ensure the backend API is running.
          </p>
        ) : (
          <div className="grid grid-cols-12 gap-6">
            <div className="col-span-4 border-r border-shopzy-border pr-4">
              <p className="mb-2 px-3 text-[11px] font-bold uppercase tracking-wider text-shopzy-muted">
                Shop by Category
              </p>
              <ul className="space-y-1">
                {categories.map((category) => {
                  const isSelected = activeCategory && category.id === activeCategory.id;
                  return (
                    <li key={category.id}>
                      <Link
                        to={`/category/${category.slug}`}
                        onMouseEnter={() => setActiveCatId(category.id)}
                        onFocus={() => setActiveCatId(category.id)}
                        onClick={onClose}
                        className={`flex items-center justify-between rounded-xl px-3 py-2 text-sm font-semibold transition ${
                          isSelected
                            ? 'bg-shopzy-lavender text-shopzy-purple'
                            : 'text-shopzy-ink hover:bg-shopzy-bg'
                        }`}
                      >
                        <span>{category.name}</span>
                        <ChevronRight className="h-4 w-4" aria-hidden="true" />
                      </Link>
                    </li>
                  );
                })}
              </ul>
            </div>

            {activeCategory && (
              <div className="col-span-8 flex flex-col justify-between">
                <div>
                  <div className="flex items-center justify-between border-b border-shopzy-border pb-3">
                    <div>
                      <h3 className="text-lg font-extrabold text-shopzy-ink">
                        {activeCategory.name}
                      </h3>
                      <p className="text-xs text-shopzy-muted">{activeCategory.description}</p>
                    </div>
                    <Link
                      to={`/category/${activeCategory.slug}`}
                      onClick={onClose}
                      className="rounded-lg bg-shopzy-lavender px-3 py-1.5 text-xs font-bold text-shopzy-purple hover:bg-shopzy-lilac/30"
                    >
                      Explore All ({activeCategory.productCount})
                    </Link>
                  </div>

                  <div className="mt-4 grid grid-cols-2 gap-2.5 sm:grid-cols-3">
                    {activeCategory.subcategories.map((sub) => (
                      <Link
                        key={sub.slug}
                        to={`/category/${activeCategory.slug}?sub=${sub.slug}`}
                        onClick={onClose}
                        className="flex items-center justify-between rounded-xl border border-shopzy-border bg-shopzy-bg px-3.5 py-2.5 text-sm font-medium text-shopzy-ink transition hover:border-shopzy-lilac hover:bg-shopzy-lavender/50 hover:text-shopzy-purple"
                      >
                        <span>{sub.name}</span>
                        <span className="text-[11px] text-shopzy-muted">{sub.productCount}</span>
                      </Link>
                    ))}
                  </div>
                </div>

                <div className="mt-6 flex items-center justify-between rounded-xl bg-shopzy-lavender/60 px-4 py-3 text-xs">
                  <span className="font-semibold text-shopzy-ink">
                    Looking for curated offers in {activeCategory.name}?
                  </span>
                  <Link
                    to={`/catalog?category=${activeCategory.slug}&sort=discount`}
                    onClick={onClose}
                    className="font-bold text-shopzy-purple hover:underline"
                  >
                    View Discounted Picks →
                  </Link>
                </div>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
