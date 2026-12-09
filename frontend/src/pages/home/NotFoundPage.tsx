import { Link } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';

export function NotFoundPage() {
  return (
    <div className="mx-auto max-w-lg rounded-2xl border border-shopzy-border bg-shopzy-white p-8 text-center shadow-card">
      <p className="text-sm font-bold uppercase tracking-wider text-shopzy-purple">404</p>
      <h1 className="mt-2 text-2xl font-extrabold text-shopzy-ink">Page Not Found</h1>
      <p className="mt-2 text-sm text-shopzy-muted">
        The page you requested could not be found on SHOPZY.
      </p>
      <Link
        to="/"
        className="mt-6 inline-flex items-center gap-2 rounded-xl bg-shopzy-purple px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-shopzy-lilac"
      >
        <ArrowLeft className="h-4 w-4" aria-hidden="true" />
        <span>Return to SHOPZY Home</span>
      </Link>
    </div>
  );
}
