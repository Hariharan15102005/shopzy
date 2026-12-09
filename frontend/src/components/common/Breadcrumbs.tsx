import { Link } from 'react-router-dom';
import { ChevronRight, Home } from 'lucide-react';

export interface BreadcrumbItem {
  label: string;
  to?: string;
}

interface BreadcrumbsProps {
  items: BreadcrumbItem[];
}

export function Breadcrumbs({ items }: BreadcrumbsProps) {
  return (
    <nav aria-label="Breadcrumb" className="flex flex-wrap items-center gap-1.5 text-xs text-shopzy-muted">
      <Link
        to="/"
        className="inline-flex items-center gap-1 font-medium text-shopzy-muted transition hover:text-shopzy-purple"
      >
        <Home className="h-3.5 w-3.5" aria-hidden="true" />
        <span>Home</span>
      </Link>
      {items.map((item, idx) => {
        const isLast = idx === items.length - 1;
        return (
          <span key={`${item.label}-${idx}`} className="inline-flex items-center gap-1.5">
            <ChevronRight className="h-3.5 w-3.5 text-shopzy-border" aria-hidden="true" />
            {item.to && !isLast ? (
              <Link to={item.to} className="font-medium transition hover:text-shopzy-purple">
                {item.label}
              </Link>
            ) : (
              <span className="font-semibold text-shopzy-ink" aria-current={isLast ? 'page' : undefined}>
                {item.label}
              </span>
            )}
          </span>
        );
      })}
    </nav>
  );
}
