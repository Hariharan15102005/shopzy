import { useQuery } from '@tanstack/react-query';
import { ShieldCheck } from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { ErrorState } from '../../components/common/ErrorState';
import { LoadingState } from '../../components/common/LoadingState';
import { fetchAdminOverview } from '../../services/accountService';
import { parseApiError } from '../../utils/error';

export function AdminGuardPage() {
  const query = useQuery({
    queryKey: ['admin', 'overview'],
    queryFn: fetchAdminOverview,
    retry: false,
  });

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: 'Admin Console' }]} />

      {query.isLoading ? (
        <LoadingState message="Verifying administrator authorization..." />
      ) : query.isError ? (
        <ErrorState
          title="Admin Access Blocked"
          message={parseApiError(query.error, 'You do not have permission to view admin resources.').message}
          onRetry={() => query.refetch()}
        />
      ) : (
        <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-8">
          <div className="inline-flex items-center gap-2 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-bold text-shopzy-purple">
            <ShieldCheck className="h-4 w-4" aria-hidden="true" />
            <span>ROLE_ADMIN Verified</span>
          </div>

          <h1 className="mt-3 text-2xl font-extrabold text-shopzy-ink">SHOPZY Admin Console</h1>
          <p className="mt-1 text-sm text-shopzy-muted">{query.data?.phaseStatus}</p>

          <div className="mt-6 grid gap-4 sm:grid-cols-2">
            <div className="rounded-2xl border border-shopzy-border bg-shopzy-bg p-4">
              <p className="text-xs font-semibold text-shopzy-muted">Authenticated Admin</p>
              <p className="mt-1 text-sm font-extrabold text-shopzy-ink">{query.data?.adminEmail}</p>
            </div>
            <div className="rounded-2xl border border-shopzy-border bg-shopzy-bg p-4">
              <p className="text-xs font-semibold text-shopzy-muted">Registered Accounts</p>
              <p className="mt-1 text-2xl font-extrabold text-shopzy-purple">
                {query.data?.registeredUsersCount}
              </p>
            </div>
          </div>
        </section>
      )}
    </div>
  );
}
