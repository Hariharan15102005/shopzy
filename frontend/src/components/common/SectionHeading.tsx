import { Link } from 'react-router-dom';
import { ChevronRight } from 'lucide-react';

interface SectionHeadingProps {
  title: string;
  subtitle?: string;
  eyebrow?: string;
  actionLabel?: string;
  actionTo?: string;
}

export function SectionHeading({
  title,
  subtitle,
  eyebrow,
  actionLabel,
  actionTo,
}: SectionHeadingProps) {
  return (
    <div className="flex flex-col justify-between gap-2 sm:flex-row sm:items-end">
      <div>
        {eyebrow && (
          <p className="text-xs font-bold uppercase tracking-wider text-shopzy-purple">{eyebrow}</p>
        )}
        <h2 className="mt-0.5 text-xl font-extrabold tracking-tight text-shopzy-ink sm:text-2xl">
          {title}
        </h2>
        {subtitle && <p className="mt-1 text-sm text-shopzy-muted">{subtitle}</p>}
      </div>
      {actionLabel && actionTo && (
        <Link
          to={actionTo}
          className="inline-flex items-center gap-1 self-start text-sm font-semibold text-shopzy-purple transition hover:text-shopzy-lilac sm:self-auto"
        >
          <span>{actionLabel}</span>
          <ChevronRight className="h-4 w-4" aria-hidden="true" />
        </Link>
      )}
    </div>
  );
}
