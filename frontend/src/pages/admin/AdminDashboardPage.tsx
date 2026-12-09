import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { AlertTriangle, IndianRupee, Package, ShoppingBag, TrendingUp, Users } from 'lucide-react';
import { ErrorState } from '../../components/common/ErrorState';
import { LoadingState } from '../../components/common/LoadingState';
import { fetchAdminDashboard } from '../../services/adminService';
import { formatInr } from '../../utils/currency';
import { parseApiError } from '../../utils/error';
import { AdminLayout } from './AdminLayout';

export function AdminDashboardPage() {
  const query = useQuery({
    queryKey: ['admin', 'dashboard'],
    queryFn: fetchAdminDashboard,
  });

  if (query.isLoading) {
    return (
      <AdminLayout title="Admin Dashboard" subtitle="Loading store metrics and insights...">
        <LoadingState message="Loading SHOPZY Admin Dashboard..." />
      </AdminLayout>
    );
  }

  if (query.isError || !query.data) {
    return (
      <AdminLayout title="Admin Dashboard" subtitle="Store metrics and operational overview">
        <ErrorState
          title="Could not load admin dashboard"
          message={parseApiError(query.error, 'Verify ADMIN role permissions.').message}
          onRetry={() => query.refetch()}
        />
      </AdminLayout>
    );
  }

  const d = query.data;
  const maxRev = Math.max(1, ...d.revenueSeries.map((r) => Number(r.revenue)));
  const maxCatRev = Math.max(1, ...d.categoryPerformance.map((c) => Number(c.revenue)));

  const kpis = [
    { label: 'Total Revenue', value: formatInr(Number(d.totalRevenue)), icon: IndianRupee, tone: 'text-emerald-700 bg-emerald-50' },
    { label: 'Total Orders', value: String(d.totalOrders), icon: ShoppingBag, tone: 'text-shopzy-purple bg-shopzy-lavender' },
    { label: 'Total Customers', value: String(d.totalCustomers), icon: Users, tone: 'text-sky-700 bg-sky-50' },
    { label: 'Total Products', value: String(d.totalProducts), icon: Package, tone: 'text-indigo-700 bg-indigo-50' },
    { label: 'Pending Orders', value: String(d.pendingOrders), icon: TrendingUp, tone: 'text-amber-800 bg-amber-50' },
    { label: 'Low-Stock Items', value: String(d.lowStockCount), icon: AlertTriangle, tone: 'text-rose-700 bg-rose-50' },
  ];

  return (
    <AdminLayout
      title="Admin Dashboard"
      subtitle="Live revenue, orders, inventory alerts, category performance, and best sellers."
    >
      {/* KPI Cards */}
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {kpis.map((kpi) => {
          const Icon = kpi.icon;
          return (
            <div
              key={kpi.label}
              className="flex items-center justify-between rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card"
            >
              <div>
                <p className="text-xs font-semibold text-shopzy-muted">{kpi.label}</p>
                <p className="mt-1 text-2xl font-extrabold text-shopzy-ink">{kpi.value}</p>
              </div>
              <div className={`flex h-11 w-11 items-center justify-center rounded-2xl ${kpi.tone}`}>
                <Icon className="h-5 w-5" aria-hidden="true" />
              </div>
            </div>
          );
        })}
      </div>

      {/* Charts */}
      <div className="grid gap-6 lg:grid-cols-2">
        <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <h2 className="text-base font-extrabold text-shopzy-ink">Revenue Trend</h2>
          {d.revenueSeries.length === 0 ? (
            <p className="mt-4 text-xs text-shopzy-muted">No completed revenue days recorded yet.</p>
          ) : (
            <div className="mt-4 space-y-2.5" aria-label="Revenue chart">
              {d.revenueSeries.slice(-7).map((pt) => {
                const widthPct = Math.max(6, Math.round((Number(pt.revenue) / maxRev) * 100));
                return (
                  <div key={pt.date} className="space-y-1 text-xs">
                    <div className="flex justify-between">
                      <span className="font-mono font-semibold text-shopzy-ink">{pt.date}</span>
                      <span className="font-bold text-shopzy-purple">
                        {formatInr(Number(pt.revenue))} ({pt.orderCount} orders)
                      </span>
                    </div>
                    <div className="h-2.5 w-full overflow-hidden rounded-full bg-shopzy-bg">
                      <div
                        className="h-full rounded-full bg-shopzy-purple transition-all"
                        style={{ width: `${widthPct}%` }}
                      />
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </section>

        <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <h2 className="text-base font-extrabold text-shopzy-ink">Category Performance</h2>
          {d.categoryPerformance.length === 0 ? (
            <p className="mt-4 text-xs text-shopzy-muted">Category sales appear once orders are placed.</p>
          ) : (
            <div className="mt-4 space-y-2.5">
              {d.categoryPerformance.slice(0, 6).map((cat) => {
                const widthPct = Math.max(6, Math.round((Number(cat.revenue) / maxCatRev) * 100));
                return (
                  <div key={cat.categoryId} className="space-y-1 text-xs">
                    <div className="flex justify-between">
                      <span className="font-semibold text-shopzy-ink">{cat.categoryName}</span>
                      <span className="font-bold text-emerald-700">
                        {formatInr(Number(cat.revenue))} · {cat.unitsSold} units
                      </span>
                    </div>
                    <div className="h-2.5 w-full overflow-hidden rounded-full bg-shopzy-bg">
                      <div
                        className="h-full rounded-full bg-emerald-500 transition-all"
                        style={{ width: `${widthPct}%` }}
                      />
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </section>
      </div>

      {/* Low Stock & Best Sellers */}
      <div className="grid gap-6 lg:grid-cols-2">
        <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-extrabold text-shopzy-ink">Low-Stock Products</h2>
            <Link to="/admin/inventory" className="text-xs font-bold text-shopzy-purple hover:underline">
              Manage Stock
            </Link>
          </div>
          <div className="mt-3 overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-shopzy-border text-shopzy-muted">
                <tr>
                  <th className="py-2">Product</th>
                  <th className="py-2">Available</th>
                  <th className="py-2">Reserved</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-shopzy-border">
                {d.lowStockProducts.map((item) => (
                  <tr key={item.id}>
                    <td className="py-2 font-semibold text-shopzy-ink">{item.productName}</td>
                    <td className="py-2 font-bold text-rose-700">{item.availableStock}</td>
                    <td className="py-2 text-shopzy-muted">{item.reservedStock}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-extrabold text-shopzy-ink">Best-Selling Products</h2>
            <Link to="/admin/products" className="text-xs font-bold text-shopzy-purple hover:underline">
              View All
            </Link>
          </div>
          <div className="mt-3 overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-shopzy-border text-shopzy-muted">
                <tr>
                  <th className="py-2">Product</th>
                  <th className="py-2">Sold</th>
                  <th className="py-2">Price</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-shopzy-border">
                {d.bestSellingProducts.map((p) => (
                  <tr key={p.id}>
                    <td className="py-2 font-semibold text-shopzy-ink">{p.name}</td>
                    <td className="py-2 font-bold text-shopzy-purple">{p.soldCount}</td>
                    <td className="py-2 font-semibold">{formatInr(Number(p.price))}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </div>

      {/* Recent Orders */}
      <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-extrabold text-shopzy-ink">Recent Orders</h2>
          <Link to="/admin/orders" className="text-xs font-bold text-shopzy-purple hover:underline">
            All Orders
          </Link>
        </div>
        {d.recentOrders.length === 0 ? (
          <p className="mt-3 text-xs text-shopzy-muted">No orders placed yet.</p>
        ) : (
          <div className="mt-3 overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-shopzy-border text-shopzy-muted">
                <tr>
                  <th className="py-2">Order Ref</th>
                  <th className="py-2">Status</th>
                  <th className="py-2">Payment</th>
                  <th className="py-2">Total</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-shopzy-border">
                {d.recentOrders.map((o) => (
                  <tr key={o.id}>
                    <td className="py-2 font-mono font-bold text-shopzy-purple">{o.orderReference}</td>
                    <td className="py-2 font-semibold">{o.status}</td>
                    <td className="py-2">{o.paymentMethod} ({o.paymentStatus})</td>
                    <td className="py-2 font-bold">{formatInr(Number(o.grandTotal))}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </AdminLayout>
  );
}
