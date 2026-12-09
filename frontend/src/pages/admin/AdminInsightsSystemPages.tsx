import { useEffect, useState, type FormEvent } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Download, Save, ScrollText } from 'lucide-react';
import { Button } from '../../components/common/Button';
import { ErrorState } from '../../components/common/ErrorState';
import { Input } from '../../components/common/Input';
import { LoadingState } from '../../components/common/LoadingState';
import { Select } from '../../components/common/Select';
import {
  downloadAdminOrdersCsv,
  fetchAdminAnalytics,
  fetchAdminAuditLogs,
  fetchAdminReports,
  fetchAdminSettings,
  updateAdminSettings,
} from '../../services/adminService';
import { formatInr } from '../../utils/currency';
import { parseApiError } from '../../utils/error';
import { AdminLayout } from './AdminLayout';

export function AdminReportsPage() {
  const [downloading, setDownloading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ['admin', 'reports'],
    queryFn: fetchAdminReports,
  });

  const handleExportCsv = async () => {
    setDownloading(true);
    setErrorMsg(null);
    try {
      const blob = await downloadAdminOrdersCsv();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'shopzy-orders-report.csv';
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      setErrorMsg(parseApiError(err, 'Could not download CSV report.').message);
    } finally {
      setDownloading(false);
    }
  };

  return (
    <AdminLayout
      title="Reports"
      subtitle="Financial, tax, refund, and inventory valuation summaries with CSV export."
      actions={
        <Button size="sm" onClick={handleExportCsv} disabled={downloading}>
          <Download className="h-4 w-4" aria-hidden="true" />
          Export Orders CSV
        </Button>
      }
    >
      {errorMsg && (
        <p className="rounded-xl bg-rose-50 px-3 py-2 text-xs font-semibold text-rose-700">
          {errorMsg}
        </p>
      )}
      {query.isLoading ? (
        <LoadingState message="Generating store report..." />
      ) : query.isError || !query.data ? (
        <ErrorState
          title="Could not load report"
          message={parseApiError(query.error, 'Try again shortly.').message}
          onRetry={() => query.refetch()}
        />
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {[
            { label: 'Total Revenue', value: formatInr(Number(query.data.totalRevenue)) },
            { label: 'Tax Collected', value: formatInr(Number(query.data.totalTax)) },
            { label: 'Total Refunds', value: formatInr(Number(query.data.totalRefunds)) },
            { label: 'Total Orders', value: String(query.data.totalOrders) },
            { label: 'Completed Orders', value: String(query.data.completedOrders) },
            { label: 'Cancelled / Refunded', value: String(query.data.cancelledOrRefundedOrders) },
            { label: 'Inventory Units', value: String(query.data.totalInventoryUnits) },
            { label: 'Inventory Valuation', value: formatInr(Number(query.data.inventoryValuation)) },
            { label: 'Low-Stock SKUs', value: String(query.data.lowStockItemsCount) },
            { label: 'Coupon Redemptions', value: String(query.data.totalCouponRedemptions) },
          ].map((item) => (
            <div
              key={item.label}
              className="rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card"
            >
              <p className="text-xs font-semibold text-shopzy-muted">{item.label}</p>
              <p className="mt-1 text-xl font-extrabold text-shopzy-ink">{item.value}</p>
            </div>
          ))}
        </div>
      )}
    </AdminLayout>
  );
}

export function AdminAnalyticsPage() {
  const query = useQuery({
    queryKey: ['admin', 'analytics'],
    queryFn: fetchAdminAnalytics,
  });

  if (query.isLoading) {
    return (
      <AdminLayout title="Sales Analytics" subtitle="Loading analytics...">
        <LoadingState message="Calculating sales analytics..." />
      </AdminLayout>
    );
  }

  if (query.isError || !query.data) {
    return (
      <AdminLayout title="Sales Analytics" subtitle="Revenue breakdown and payment mix">
        <ErrorState
          title="Could not load analytics"
          message={parseApiError(query.error, 'Try refreshing.').message}
          onRetry={() => query.refetch()}
        />
      </AdminLayout>
    );
  }

  const a = query.data;
  const maxDaily = Math.max(1, ...a.dailyRevenue.map((d) => Number(d.revenue)));

  return (
    <AdminLayout
      title="Sales Analytics"
      subtitle="Gross revenue, AOV, tax, coupon impact, payment mix, and category performance."
    >
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
        {[
          { label: 'Gross Revenue', value: formatInr(Number(a.grossRevenue)) },
          { label: 'Average Order Value', value: formatInr(Number(a.averageOrderValue)) },
          { label: 'Tax Collected', value: formatInr(Number(a.totalTaxCollected)) },
          { label: 'Coupon Discounts', value: formatInr(Number(a.totalCouponDiscounts)) },
          { label: 'Total Orders', value: String(a.totalOrders) },
        ].map((card) => (
          <div
            key={card.label}
            className="rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card"
          >
            <p className="text-xs font-semibold text-shopzy-muted">{card.label}</p>
            <p className="mt-1 text-lg font-extrabold text-shopzy-ink">{card.value}</p>
          </div>
        ))}
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <h2 className="text-base font-extrabold text-shopzy-ink">Orders by Status</h2>
          <div className="mt-3 space-y-2 text-xs">
            {Object.entries(a.ordersByStatus).map(([status, count]) => (
              <div
                key={status}
                className="flex items-center justify-between rounded-xl border border-shopzy-border/70 px-3 py-2"
              >
                <span className="font-semibold text-shopzy-ink">{status}</span>
                <span className="rounded-full bg-shopzy-lavender px-2.5 py-0.5 font-bold text-shopzy-purple">
                  {count}
                </span>
              </div>
            ))}
          </div>
        </section>

        <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <h2 className="text-base font-extrabold text-shopzy-ink">Payment Method Mix</h2>
          <div className="mt-3 space-y-2 text-xs">
            {Object.entries(a.ordersByPaymentMethod).map(([method, count]) => (
              <div
                key={method}
                className="flex items-center justify-between rounded-xl border border-shopzy-border/70 px-3 py-2"
              >
                <span className="font-semibold text-shopzy-ink">{method}</span>
                <span className="rounded-full bg-emerald-50 px-2.5 py-0.5 font-bold text-emerald-700">
                  {count} orders
                </span>
              </div>
            ))}
          </div>
        </section>
      </div>

      <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
        <h2 className="text-base font-extrabold text-shopzy-ink">Daily Revenue Timeline</h2>
        {a.dailyRevenue.length === 0 ? (
          <p className="mt-3 text-xs text-shopzy-muted">No daily revenue records available yet.</p>
        ) : (
          <div className="mt-4 space-y-2 text-xs">
            {a.dailyRevenue.map((pt) => {
              const pct = Math.max(5, Math.round((Number(pt.revenue) / maxDaily) * 100));
              return (
                <div key={pt.date} className="space-y-1">
                  <div className="flex justify-between">
                    <span className="font-mono font-semibold">{pt.date}</span>
                    <span className="font-bold text-shopzy-purple">
                      {formatInr(Number(pt.revenue))} ({pt.orderCount} orders)
                    </span>
                  </div>
                  <div className="h-2.5 rounded-full bg-shopzy-lavender">
                    <div className="h-full rounded-full bg-shopzy-purple" style={{ width: `${pct}%` }} />
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </section>
    </AdminLayout>
  );
}

export function AdminSettingsPage() {
  const queryClient = useQueryClient();
  const [drafts, setDrafts] = useState<Record<string, string>>({});
  const [savedMsg, setSavedMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ['admin', 'settings'],
    queryFn: fetchAdminSettings,
  });

  useEffect(() => {
    if (query.data) {
      const next: Record<string, string> = {};
      query.data.forEach((s) => {
        next[s.settingKey] = s.settingValue;
      });
      setDrafts(next);
    }
  }, [query.data]);

  const saveMutation = useMutation({
    mutationFn: (items: { settingKey: string; settingValue: string }[]) =>
      updateAdminSettings(items),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'settings'] });
      setSavedMsg('Store settings saved and audit logged.');
      setErrorMsg(null);
    },
    onError: (err) => setErrorMsg(parseApiError(err, 'Could not update settings.').message),
  });

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    const payload = Object.entries(drafts).map(([settingKey, settingValue]) => ({
      settingKey,
      settingValue,
    }));
    if (payload.length === 0) return;
    saveMutation.mutate(payload);
  };

  return (
    <AdminLayout
      title="Settings"
      subtitle="Configure store identity, tax rules, shipping thresholds, and operational policies."
    >
      {query.isLoading ? (
        <LoadingState message="Loading store settings..." />
      ) : (
        <form
          onSubmit={handleSubmit}
          className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card"
        >
          {savedMsg && (
            <p className="mb-3 rounded-xl bg-emerald-50 px-3 py-2 text-xs font-semibold text-emerald-700">
              {savedMsg}
            </p>
          )}
          {errorMsg && (
            <p className="mb-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-semibold text-rose-700">
              {errorMsg}
            </p>
          )}
          <div className="grid gap-4 md:grid-cols-2">
            {(query.data ?? []).map((setting) => (
              <div key={setting.id} className="rounded-2xl border border-shopzy-border/80 p-3.5">
                <div className="mb-2 flex items-center justify-between text-[11px]">
                  <span className="font-mono font-bold text-shopzy-purple">{setting.settingKey}</span>
                  <span className="rounded-full bg-shopzy-lavender px-2 py-0.5 font-semibold text-shopzy-ink">
                    {setting.category}
                  </span>
                </div>
                <Input
                  label={setting.description ?? setting.settingKey}
                  value={drafts[setting.settingKey] ?? ''}
                  onChange={(e) =>
                    setDrafts((prev) => ({
                      ...prev,
                      [setting.settingKey]: e.target.value,
                    }))
                  }
                  required
                />
              </div>
            ))}
          </div>
          <div className="mt-5 flex justify-end">
            <Button type="submit" disabled={saveMutation.isPending}>
              <Save className="h-4 w-4" aria-hidden="true" />
              Save Settings
            </Button>
          </div>
        </form>
      )}
    </AdminLayout>
  );
}

export function AdminAuditLogsPage() {
  const [entityType, setEntityType] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);

  const query = useQuery({
    queryKey: ['admin', 'audit-logs', entityType, search, page],
    queryFn: () =>
      fetchAdminAuditLogs({
        entityType: entityType || undefined,
        q: search || undefined,
        page,
        size: 15,
      }),
  });

  return (
    <AdminLayout
      title="Audit Logs"
      subtitle="Immutable trail of administrative actions across products, orders, users, and settings."
    >
      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
        <div className="mb-4 grid gap-3 sm:grid-cols-2">
          <Select
            label="Entity Type"
            value={entityType}
            onChange={(e) => {
              setEntityType(e.target.value);
              setPage(0);
            }}
            options={[
              { label: 'All entities', value: '' },
              { label: 'PRODUCT', value: 'PRODUCT' },
              { label: 'CATEGORY', value: 'CATEGORY' },
              { label: 'BRAND', value: 'BRAND' },
              { label: 'INVENTORY', value: 'INVENTORY' },
              { label: 'ORDER', value: 'ORDER' },
              { label: 'CUSTOMER', value: 'CUSTOMER' },
              { label: 'REVIEW', value: 'REVIEW' },
              { label: 'COUPON', value: 'COUPON' },
              { label: 'PROMOTION', value: 'PROMOTION' },
              { label: 'RETURN', value: 'RETURN' },
              { label: 'REFUND', value: 'REFUND' },
              { label: 'SETTINGS', value: 'SETTINGS' },
            ]}
          />
          <Input
            label="Search Action / Actor / Details"
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(0);
            }}
            placeholder="e.g. admin@shopzy.in or PRODUCT_CREATED"
          />
        </div>

        {query.isLoading ? (
          <LoadingState message="Loading audit logs..." />
        ) : !query.data || query.data.content.length === 0 ? (
          <p className="text-xs text-shopzy-muted">No audit log entries match your filter.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-shopzy-border text-shopzy-muted">
                  <th className="py-2 pr-3">Actor</th>
                  <th className="py-2 pr-3">Action</th>
                  <th className="py-2 pr-3">Target</th>
                  <th className="py-2 pr-3">Details</th>
                  <th className="py-2">Timestamp</th>
                </tr>
              </thead>
              <tbody>
                {query.data.content.map((log) => (
                  <tr key={log.id} className="border-b border-shopzy-border/60">
                    <td className="py-2.5 pr-3 font-semibold text-shopzy-ink">{log.actorEmail}</td>
                    <td className="py-2.5 pr-3">
                      <span className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-2 py-0.5 font-mono text-[11px] font-bold text-shopzy-purple">
                        <ScrollText className="h-3 w-3" aria-hidden="true" />
                        {log.action}
                      </span>
                    </td>
                    <td className="py-2.5 pr-3 font-mono text-[11px]">
                      {log.entityType} #{log.entityId}
                    </td>
                    <td className="py-2.5 pr-3 text-shopzy-muted">{log.details ?? '—'}</td>
                    <td className="py-2.5 text-shopzy-muted">
                      {new Date(log.createdAt).toLocaleString()}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {query.data && query.data.totalPages > 1 && (
          <div className="mt-4 flex items-center justify-end gap-2 text-xs">
            <Button size="sm" variant="secondary" disabled={page === 0} onClick={() => setPage((p) => p - 1)}>
              Previous
            </Button>
            <span>
              Page {query.data.page + 1} of {query.data.totalPages}
            </span>
            <Button
              size="sm"
              variant="secondary"
              disabled={query.data.last}
              onClick={() => setPage((p) => p + 1)}
            >
              Next
            </Button>
          </div>
        )}
      </div>
    </AdminLayout>
  );
}
