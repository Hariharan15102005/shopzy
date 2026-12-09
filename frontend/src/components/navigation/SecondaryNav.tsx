import { useState, useRef, useEffect } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { ChevronDown, LayoutGrid } from 'lucide-react';
import { DesktopMegaMenu } from './DesktopMegaMenu';

const SECONDARY_LINKS = [
  { label: "Today's Deals", to: '/deals' },
  { label: 'Best Sellers', to: '/best-sellers' },
  { label: 'New Arrivals', to: '/new-arrivals' },
  { label: 'Electronics', to: '/category/electronics' },
  { label: 'Fashion', to: '/category/fashion' },
  { label: 'Home & Kitchen', to: '/category/home-kitchen' },
  { label: 'Beauty', to: '/category/beauty' },
  { label: 'Books', to: '/category/books' },
  { label: 'Sports', to: '/category/sports' },
  { label: 'Customer Service', to: '/customer-service' },
];

export function SecondaryNav() {
  const [megaMenuOpen, setMegaMenuOpen] = useState(false);
  const location = useLocation();
  const wrapperRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    setMegaMenuOpen(false);
  }, [location.pathname, location.search]);

  useEffect(() => {
    function handleEsc(event: KeyboardEvent) {
      if (event.key === 'Escape') {
        setMegaMenuOpen(false);
      }
    }
    function handleOutside(event: MouseEvent) {
      if (wrapperRef.current && !wrapperRef.current.contains(event.target as Node)) {
        setMegaMenuOpen(false);
      }
    }
    document.addEventListener('keydown', handleEsc);
    document.addEventListener('mousedown', handleOutside);
    return () => {
      document.removeEventListener('keydown', handleEsc);
      document.removeEventListener('mousedown', handleOutside);
    };
  }, []);

  return (
    <div
      ref={wrapperRef}
      className="relative hidden border-b border-shopzy-border bg-shopzy-white/95 lg:block"
    >
      <div className="mx-auto flex max-w-7xl items-center gap-1 overflow-x-auto px-6 py-2">
        <button
          type="button"
          onClick={() => setMegaMenuOpen((open) => !open)}
          aria-expanded={megaMenuOpen}
          className={`inline-flex shrink-0 items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-bold transition ${
            megaMenuOpen
              ? 'bg-shopzy-purple text-white'
              : 'bg-shopzy-lavender/70 text-shopzy-purple hover:bg-shopzy-lavender'
          }`}
        >
          <LayoutGrid className="h-3.5 w-3.5" aria-hidden="true" />
          <span>All Categories</span>
          <ChevronDown
            className={`h-3.5 w-3.5 transition-transform ${megaMenuOpen ? 'rotate-180' : ''}`}
            aria-hidden="true"
          />
        </button>

        <nav aria-label="Primary Categories" className="flex items-center gap-1">
          {SECONDARY_LINKS.map((item) => {
            const isActive = location.pathname === item.to;
            return (
              <Link
                key={item.to}
                to={item.to}
                className={`shrink-0 rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                  isActive
                    ? 'bg-shopzy-lavender text-shopzy-purple'
                    : 'text-shopzy-ink hover:bg-shopzy-bg hover:text-shopzy-purple'
                }`}
              >
                {item.label}
              </Link>
            );
          })}
        </nav>
      </div>

      {megaMenuOpen && <DesktopMegaMenu onClose={() => setMegaMenuOpen(false)} />}
    </div>
  );
}
