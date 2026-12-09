import {
  Activity,
  CheckCircle2,
  Database,
  RefreshCw,
  Server,
  ShieldCheck,
  AlertTriangle,
} from 'lucide-react';
import { useSystemHealth } from '../../hooks/useSystemHealth';
import { StatusBadge } from '../../components/common/StatusBadge';

const ROADMAP_PHASES = [
  { phase: 1, title: 'Architecture and Project Setup', status: 'Active' },
  { phase: 2, title: 'Frontend Foundation', status: 'Pending' },
  { phase: 3, title: 'Product Catalogue and Search', status: 'Pending' },
  { phase: 4, title: 'Authentication and Customer Accounts', status: 'Pending' },
  { phase: 5, title: 'Shopping Features', status: 'Pending' },
  { phase: 6, title: 'Checkout, Payments and Orders', status: 'Pending' },
  { phase: 7, title: 'Admin Dashboard', status: 'Pending' },
  { phase: 8, title: 'Security, Testing and Quality Assurance', status: 'Pending' },
  { phase: 9, title: 'Nginx and OpsPilot AI Integration Readiness', status: 'Pending' },
  { phase: 10, title: 'Deployment Preparation and Final Verification', status: 'Pending' },
];

export function SystemStatusHomePage() {
  const { data, isLoading, isError, error, refetch, isFetching } = useSystemHealth();
  const health = data?.data;

  return (
    <div className="space-y-6">
      <section className="rounded-2xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-8">
        <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
          <div>
            <StatusBadge label="Phase 1 — Foundation" tone="neutral" />
            <h1 className="mt-3 text-2xl font-extrabold tracking-tight text-shopzy-ink sm:text-3xl">
              SHOPZY Platform Architecture
            </h1>
            <p className="mt-1.5 max-w-2xl text-sm text-shopzy-muted sm:text-base">
              Everything You Need, All in One Place. This Phase 1 workspace establishes the React
              TypeScript frontend, Java 21 Spring Boot modular monolith backend, and MySQL 8
              Flyway persistence layer.
            </p>
          </div>
          <button
            type="button"
            onClick={() => refetch()}
            disabled={isFetching}
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-shopzy-purple px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-shopzy-lilac disabled:opacity-60"
          >
            <RefreshCw className={`h-4 w-4 ${isFetching ? 'animate-spin' : ''}`} aria-hidden="true" />
            <span>{isFetching ? 'Checking...' : 'Verify Backend'}</span>
          </button>
        </div>
      </section>

      <section className="grid gap-4 md:grid-cols-3">
        <div className="rounded-2xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <div className="flex items-center justify-between">
            <span className="text-sm font-semibold text-shopzy-muted">Backend API</span>
            <Server className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
          </div>
          <div className="mt-3">
            {isLoading ? (
              <p className="text-sm text-shopzy-muted">Connecting to /api/v1/health...</p>
            ) : isError ? (
              <div className="space-y-1.5">
                <StatusBadge label="UNREACHABLE" tone="error" />
                <p className="text-xs text-rose-700">
                  {error instanceof Error ? error.message : 'Unable to reach backend API.'}
                </p>
              </div>
            ) : (
              <div className="space-y-1.5">
                <StatusBadge label={health?.status ?? 'UP'} tone="success" />
                <p className="text-sm font-medium text-shopzy-ink">
                  {data?.message ?? 'Connected'}
                </p>
                <p className="text-xs text-shopzy-muted">
                  Profile: <span className="font-mono">{health?.environment}</span> · Version:{' '}
                  <span className="font-mono">{health?.version}</span>
                </p>
              </div>
            )}
          </div>
        </div>

        <div className="rounded-2xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <div className="flex items-center justify-between">
            <span className="text-sm font-semibold text-shopzy-muted">Database Connectivity</span>
            <Database className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
          </div>
          <div className="mt-3">
            {isLoading ? (
              <p className="text-sm text-shopzy-muted">Checking database...</p>
            ) : isError ? (
              <div className="space-y-1.5">
                <StatusBadge label="UNKNOWN" tone="warning" />
                <p className="text-xs text-shopzy-muted">
                  Start the Spring Boot backend to verify MySQL 8 connectivity.
                </p>
              </div>
            ) : (
              <div className="space-y-1.5">
                <StatusBadge
                  label={health?.databaseStatus ?? 'DOWN'}
                  tone={health?.databaseStatus === 'UP' ? 'success' : 'error'}
                />
                <p className="text-sm font-medium text-shopzy-ink">
                  Engine: {health?.databaseProduct}
                </p>
                <p className="text-xs text-shopzy-muted">Managed via Flyway migrations</p>
              </div>
            )}
          </div>
        </div>

        <div className="rounded-2xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <div className="flex items-center justify-between">
            <span className="text-sm font-semibold text-shopzy-muted">Observability & Security</span>
            <ShieldCheck className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
          </div>
          <div className="mt-3 space-y-1.5">
            {isError ? (
              <div className="flex items-center gap-1.5 text-xs text-amber-700">
                <AlertTriangle className="h-4 w-4 shrink-0" aria-hidden="true" />
                <span>Waiting for backend response</span>
              </div>
            ) : (
              <div className="flex items-center gap-1.5 text-xs text-emerald-700">
                <CheckCircle2 className="h-4 w-4 shrink-0" aria-hidden="true" />
                <span>Correlation ID & CORS active</span>
              </div>
            )}
            <p className="text-xs text-shopzy-muted">
              Correlation ID:{' '}
              <span className="font-mono text-shopzy-ink">
                {data?.correlationId ?? 'pending'}
              </span>
            </p>
            <p className="text-xs text-shopzy-muted">
              Actuator: <span className="font-mono">/actuator/health</span> &{' '}
              <span className="font-mono">/actuator/prometheus</span>
            </p>
          </div>
        </div>
      </section>

      <section className="rounded-2xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
        <div className="flex items-center gap-2">
          <Activity className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
          <h2 className="text-lg font-bold text-shopzy-ink">10-Phase Delivery Roadmap</h2>
        </div>
        <p className="mt-1 text-sm text-shopzy-muted">
          Features are built strictly phase by phase. Shopping pages and APIs will be added starting
          in Phase 2 and Phase 3.
        </p>

        <div className="mt-4 grid gap-2.5 sm:grid-cols-2">
          {ROADMAP_PHASES.map((item) => (
            <div
              key={item.phase}
              className="flex items-center justify-between rounded-xl border border-shopzy-border bg-shopzy-bg px-4 py-3"
            >
              <div className="flex items-center gap-3">
                <span className="flex h-7 w-7 items-center justify-center rounded-lg bg-shopzy-lavender text-xs font-bold text-shopzy-purple">
                  {item.phase}
                </span>
                <span className="text-sm font-medium text-shopzy-ink">{item.title}</span>
              </div>
              <StatusBadge
                label={item.status}
                tone={item.status === 'Active' ? 'success' : 'neutral'}
              />
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
