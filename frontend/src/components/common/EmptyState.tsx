import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';
import { PackageOpen } from 'lucide-react';

interface EmptyStateProps {
  title: string;
  description: string;
  actionLabel?: string;
  actionTo?: string;
  icon?: ReactNode;
}

export function EmptyState({
  title,
  description,
  actionLabel,
  actionTo,
  icon,
}: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center rounded-2xl border border-shopzy-border bg-shopzy-white p-10 text-center shadow-card">
      <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-shopzy-lavender text-shopzy-purple">
        {icon ?? <PackageOpen className="h-6 w-6" aria-hidden="true" />}
      </div>
      <h3 className="mt-4 text-lg font-bold text-shopzy-ink">{title}</h3>
      <p className="mt-1.5 max-w-md text-sm text-shopzy-muted">{description}</p>
      {actionLabel && actionTo && (
        <Link
          to={actionTo}
          className="mt-5 inline-flex items-center justify-center rounded-xl bg-shopzy-purple px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-shopzy-lilac"
        >
          {actionLabel}
        </Link>
      )}
    </div>
  );
}
