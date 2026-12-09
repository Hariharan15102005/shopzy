import type { ReactNode } from 'react';
import { Link, Navigate, useLocation } from 'react-router-dom';
import { ShieldAlert } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { LoadingState } from '../components/common/LoadingState';

interface GuardProps {
  children: ReactNode;
}

export function ProtectedRoute({ children }: GuardProps) {
  const { isAuthenticated, isInitializing } = useAuth();
  const location = useLocation();

  if (isInitializing) {
    return <LoadingState message="Verifying your SHOPZY session..." />;
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  return <>{children}</>;
}

export function AdminRoute({ children }: GuardProps) {
  const { isAuthenticated, isAdmin, isInitializing } = useAuth();
  const location = useLocation();

  if (isInitializing) {
    return <LoadingState message="Checking administrator permissions..." />;
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (!isAdmin) {
    return (
      <div className="mx-auto max-w-lg rounded-3xl border border-rose-200 bg-shopzy-white p-8 text-center shadow-card">
        <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-rose-50 text-rose-600">
          <ShieldAlert className="h-6 w-6" aria-hidden="true" />
        </div>
        <h1 className="mt-4 text-xl font-extrabold text-shopzy-ink">Access Denied (403)</h1>
        <p className="mt-2 text-sm text-shopzy-muted">
          Your account does not have administrator privileges required to view this area.
        </p>
        <div className="mt-6 flex flex-wrap justify-center gap-3">
          <Link
            to="/account"
            className="rounded-xl bg-shopzy-purple px-4 py-2.5 text-xs font-bold text-white transition hover:bg-shopzy-lilac"
          >
            Go to My Account
          </Link>
          <Link
            to="/"
            className="rounded-xl border border-shopzy-border px-4 py-2.5 text-xs font-bold text-shopzy-ink transition hover:border-shopzy-lilac"
          >
            Return Home
          </Link>
        </div>
      </div>
    );
  }

  return <>{children}</>;
}

export function GuestOnlyRoute({ children }: GuardProps) {
  const { isAuthenticated, isInitializing } = useAuth();
  const location = useLocation();

  if (isInitializing) {
    return <LoadingState message="Checking session..." />;
  }

  if (isAuthenticated) {
    const state = location.state as { from?: { pathname?: string } } | null;
    const destination = state?.from?.pathname || '/account';
    return <Navigate to={destination} replace />;
  }

  return <>{children}</>;
}
