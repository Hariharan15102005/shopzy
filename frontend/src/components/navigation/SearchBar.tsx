import { useState, useRef, useEffect, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { Search, TrendingUp } from 'lucide-react';
import { POPULAR_SEARCHES } from '../../data/storefrontConfig';
import { useCategories, useSearchSuggestions } from '../../hooks/useCatalog';
import { formatInr } from '../../utils/currency';

export function SearchBar() {
  const navigate = useNavigate();
  const [query, setQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [open, setOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);

  const { data: categories = [] } = useCategories();
  const { data: suggestions = [], isFetching } = useSearchSuggestions(query, selectedCategory);

  useEffect(() => {
    function handleOutsideClick(event: MouseEvent) {
      if (containerRef.current && !containerRef.current.contains(event.target as Node)) {
        setOpen(false);
      }
    }
    document.addEventListener('mousedown', handleOutsideClick);
    return () => document.removeEventListener('mousedown', handleOutsideClick);
  }, []);

  const trimmed = query.trim();

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    setOpen(false);
    const params = new URLSearchParams();
    if (trimmed) {
      params.set('q', trimmed);
    }
    if (selectedCategory !== 'all') {
      params.set('category', selectedCategory);
    }
    const qs = params.toString();
    navigate(qs ? `/catalog?${qs}` : '/catalog');
  };

  return (
    <div ref={containerRef} className="relative w-full">
      <form
        onSubmit={handleSubmit}
        role="search"
        aria-label="Search SHOPZY products"
        className="flex h-11 w-full overflow-hidden rounded-xl border border-shopzy-border bg-shopzy-bg transition focus-within:border-shopzy-purple focus-within:bg-shopzy-white focus-within:ring-2 focus-within:ring-shopzy-lavender"
      >
        <label htmlFor="header-category-select" className="sr-only">
          Search category
        </label>
        <select
          id="header-category-select"
          value={selectedCategory}
          onChange={(e) => setSelectedCategory(e.target.value)}
          className="hidden border-r border-shopzy-border bg-shopzy-lavender/50 px-3 text-xs font-semibold text-shopzy-ink focus:outline-none sm:block"
        >
          <option value="all">All Categories</option>
          {categories.map((cat) => (
            <option key={cat.id} value={cat.slug}>
              {cat.name}
            </option>
          ))}
        </select>

        <label htmlFor="header-search-input" className="sr-only">
          Search SHOPZY
        </label>
        <input
          id="header-search-input"
          type="search"
          value={query}
          onFocus={() => setOpen(true)}
          onChange={(e) => {
            setQuery(e.target.value);
            setOpen(true);
          }}
          placeholder="Search electronics, fashion, home essentials, books..."
          className="w-full bg-transparent px-3.5 text-sm text-shopzy-ink placeholder:text-shopzy-muted focus:outline-none"
        />

        <button
          type="submit"
          aria-label="Search"
          className="flex items-center justify-center bg-shopzy-purple px-4 text-white transition hover:bg-shopzy-lilac"
        >
          <Search className="h-4 w-4" aria-hidden="true" />
        </button>
      </form>

      {open && (
        <div className="absolute left-0 right-0 top-12 z-40 rounded-2xl border border-shopzy-border bg-shopzy-white p-3 shadow-card-hover">
          {trimmed.length >= 2 ? (
            <div>
              <p className="px-2 pb-1.5 text-[11px] font-bold uppercase tracking-wider text-shopzy-muted">
                {isFetching ? 'Searching SHOPZY catalogue...' : 'Product Suggestions'}
              </p>
              {suggestions.length > 0 ? (
                <ul className="space-y-1">
                  {suggestions.map((item) => (
                    <li key={item.id}>
                      <button
                        type="button"
                        onClick={() => {
                          setOpen(false);
                          navigate(`/product/${item.slug}`);
                        }}
                        className="flex w-full items-center justify-between rounded-xl px-2.5 py-2 text-left text-sm transition hover:bg-shopzy-lavender/50"
                      >
                        <div className="min-w-0">
                          <p className="truncate font-medium text-shopzy-ink">{item.name}</p>
                          <p className="text-[11px] text-shopzy-muted">
                            {item.brandName} · {item.categoryName}
                          </p>
                        </div>
                        <span className="ml-3 shrink-0 text-xs font-bold text-shopzy-purple">
                          {formatInr(Number(item.price))}
                        </span>
                      </button>
                    </li>
                  ))}
                </ul>
              ) : !isFetching ? (
                <p className="px-2 py-2 text-xs text-shopzy-muted">
                  No direct matches. Press Enter to run full catalogue search.
                </p>
              ) : null}
            </div>
          ) : (
            <div>
              <p className="flex items-center gap-1.5 px-2 pb-2 text-[11px] font-bold uppercase tracking-wider text-shopzy-muted">
                <TrendingUp className="h-3.5 w-3.5 text-shopzy-purple" aria-hidden="true" />
                <span>Popular Searches</span>
              </p>
              <div className="flex flex-wrap gap-1.5 px-1">
                {POPULAR_SEARCHES.map((term) => (
                  <button
                    key={term}
                    type="button"
                    onClick={() => {
                      setQuery(term);
                      setOpen(false);
                      navigate(`/catalog?q=${encodeURIComponent(term)}`);
                    }}
                    className="rounded-full border border-shopzy-border bg-shopzy-bg px-3 py-1 text-xs font-medium text-shopzy-ink transition hover:border-shopzy-lilac hover:bg-shopzy-lavender/60"
                  >
                    {term}
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
