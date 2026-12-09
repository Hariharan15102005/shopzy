import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Button } from '../../components/common/Button';
import { LoadingState } from '../../components/common/LoadingState';
import {
  adjustAdminInventory,
  fetchAdminCustomers,
  fetchAdminInventory,
  fetchAdminOrders,
  fetchAdminReviews,
  fetchInventoryTransactions,
  moderateAdminReview,
  updateAdminCustomerRoles,
  updateAdminCustomerStatus,
  updateAdminOrderStatus,
} from '../../services/adminService';
import { formatInr } from '../../utils/currency';
import { parseApiError } from '../../utils/error';
import { AdminLayout } from './AdminLayout';

const NEXT_ORDER_STATUSES: Record<string, string[]> = {
  PENDING: ['CONFIRMED', 'CANCELLED'],
  CONFIRMED: ['PROCESSING', 'CANCELLED'],
  PROCESSING: ['SHIPPED', 'CANCELLED'],
  SHIPPED: ['OUT_FOR_DELIVERY'],
  OUT_FOR_DELIVERY: ['DELIVERED'],
  DELIVERED: [],
  RETURN_REQUESTED: ['RETURNED'],
  RETURNED: ['REFUNDED'],
  CANCELLED: [],
  REFUNDED: [],
};

export function AdminInventoryPage() {
  const queryClient = useQueryClient();
  const [lowStockOnly, setLowStockOnly] = useState(false);
  const [page, setPage] = useState(0);
  const [selectedProductId, setSelectedProductId] = useState<number | null>(null);
  const [deltaByProduct, setDeltaByProduct] = useState<Record<number, string>>({});
  const [feedback, setFeedback] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ['admin', 'inventory', lowStockOnly, page],
    queryFn: () => fetchAdminInventory({ lowStockOnly, page, size: 12 }),
  });

  const txQuery = useQuery({
    queryKey: ['admin', 'inventory', 'tx', selectedProductId],
    queryFn: () => fetchInventoryTransactions(selectedProductId!),
    enabled: selectedProductId !== null,
  });

  const adjustMutation = useMutation({
    mutationFn: ({ productId, delta }: { productId: number; delta: number }) =>
      adjustAdminInventory(productId, { delta, notes: 'Adjusted via Admin Inventory Console' }),
    onSuccess: (updated) => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'inventory'] });
      setFeedback(`Updated ${updated.productName} available stock to ${updated.availableStock}.`);
    },
    onError: (err) => setFeedback(parseApiError(err, 'Stock adjustment failed.').message),
  });

  return (
    <AdminLayout title="Inventory" subtitle="Manage available stock, reserved units, thresholds, and transaction history.">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <label className="flex items-center gap-2 rounded-xl border border-shopzy-border bg-shopzy-white px-3 py-2 text-xs font-semibold">
          <input
            type="checkbox"
            checked={lowStockOnly}
            onChange={(e) => {
              setLowStockOnly(e.target.checked);
              setPage(0);
            }}
          />
          <span>Show Low-Stock Items Only</span>
        </label>
        {feedback && <span className="text-xs font-semibold text-shopzy-purple">{feedback}</span>}
      </div>

      {query.isLoading ? (
        <LoadingState message="Loading inventory..." />
      ) : (
        <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-shopzy-border text-shopzy-muted">
              <tr>
                <th className="py-2">SKU</th>
                <th className="py-2">Product</th>
                <th className="py-2">Available</th>
                <th className="py-2">Reserved</th>
                <th className="py-2">Status</th>
                <th className="py-2">Adjust Delta</th>
                <th className="py-2 text-right">History</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-shopzy-border">
              {(query.data?.content ?? []).map((inv) => (
                <tr key={inv.id}>
                  <td className="py-2 font-mono text-shopzy-muted">{inv.productSku}</td>
                  <td className="py-2 font-bold text-shopzy-ink">{inv.productName}</td>
                  <td className="py-2 font-extrabold">{inv.availableStock}</td>
                  <td className="py-2">{inv.reservedStock}</td>
                  <td className="py-2">
                    <span
                      className={`rounded-full px-2 py-0.5 text-[10px] font-bold ${
                        inv.stockStatus === 'OUT_OF_STOCK'
                          ? 'bg-rose-50 text-rose-700'
                          : inv.stockStatus === 'LOW_STOCK'
                          ? 'bg-amber-50 text-amber-800'
                          : 'bg-emerald-50 text-emerald-700'
                      }`}
                    >
                      {inv.stockStatus}
                    </span>
                  </td>
                  <td className="py-2">
                    <div className="flex items-center gap-1.5">
                      <input
                        type="number"
                        aria-label={`Stock delta for ${inv.productName}`}
                        placeholder="+5 / -2"
                        value={deltaByProduct[inv.productId] ?? ''}
                        onChange={(e) =>
                          setDeltaByProduct((prev) => ({ ...prev, [inv.productId]: e.target.value }))
                        }
                        className="w-20 rounded-lg border border-shopzy-border px-2 py-1 text-xs"
                      />
                      <Button
                        size="sm"
                        variant="secondary"
                        onClick={() => {
                          const d = Number(deltaByProduct[inv.productId]);
                          if (!Number.isNaN(d) && d !== 0) {
                            adjustMutation.mutate({ productId: inv.productId, delta: d });
                          }
                        }}
                      >
                        Apply
                      </Button>
                    </div>
                  </td>
                  <td className="py-2 text-right">
                    <button
                      type="button"
                      onClick={() => setSelectedProductId(inv.productId)}
                      className="font-semibold text-shopzy-purple hover:underline"
                    >
                      Transactions
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {query.data && query.data.totalPages > 1 && (
            <div className="mt-4 flex items-center justify-between text-xs">
              <Button size="sm" variant="outline" disabled={query.data.first} onClick={() => setPage((p) => p - 1)}>
                Previous
              </Button>
              <span>Page {query.data.page + 1} of {query.data.totalPages}</span>
              <Button size="sm" variant="outline" disabled={query.data.last} onClick={() => setPage((p) => p + 1)}>
                Next
              </Button>
            </div>
          )}
        </div>
      )}

      {selectedProductId !== null && (
        <div className="rounded-3xl border border-shopzy-lilac bg-shopzy-white p-5 shadow-card">
          <div className="flex items-center justify-between border-b border-shopzy-border pb-2">
            <h2 className="text-sm font-extrabold text-shopzy-ink">
              Inventory Transactions (Product #{selectedProductId})
            </h2>
            <button
              type="button"
              onClick={() => setSelectedProductId(null)}
              className="text-xs font-semibold text-shopzy-muted"
            >
              Close
            </button>
          </div>
          <div className="mt-3 space-y-2 text-xs">
            {(txQuery.data?.content ?? []).map((tx) => (
              <div key={tx.id} className="flex flex-wrap justify-between border-b border-shopzy-border/60 pb-1.5">
                <span>
                  <strong>{tx.transactionType}</strong> ({tx.quantityDelta > 0 ? `+${tx.quantityDelta}` : tx.quantityDelta}) · {tx.notes}
                </span>
                <span className="text-shopzy-muted">
                  Avail: {tx.availableBefore}→{tx.availableAfter} | Res: {tx.reservedBefore}→{tx.reservedAfter}
                </span>
              </div>
            ))}
          </div>
        </div>
      )}
    </AdminLayout>
  );
}

export function AdminOrdersPage() {
  const queryClient = useQueryClient();
  const [q, setQ] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [feedback, setFeedback] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ['admin', 'orders', statusFilter, q, page],
    queryFn: () =>
      fetchAdminOrders({
        status: statusFilter || undefined,
        q: q || undefined,
        page,
        size: 12,
      }),
  });

  const transitionMutation = useMutation({
    mutationFn: ({ orderRef, nextStatus }: { orderRef: string; nextStatus: string }) =>
      updateAdminOrderStatus(orderRef, nextStatus),
    onSuccess: (updated) => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'orders'] });
      setFeedback(`Order ${updated.orderReference} moved to ${updated.status}.`);
    },
    onError: (err) => setFeedback(parseApiError(err, 'Status transition failed.').message),
  });

  return (
    <AdminLayout title="Orders" subtitle="Monitor customer orders and advance valid fulfillment states.">
      <div className="flex flex-wrap items-center gap-3">
        <input
          type="search"
          aria-label="Search orders"
          placeholder="Order ref, customer name or email..."
          value={q}
          onChange={(e) => {
            setQ(e.target.value);
            setPage(0);
          }}
          className="rounded-xl border border-shopzy-border bg-shopzy-white px-3 py-2 text-xs"
        />
        <select
          aria-label="Filter order status"
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value);
            setPage(0);
          }}
          className="rounded-xl border border-shopzy-border bg-shopzy-white px-3 py-2 text-xs"
        >
          <option value="">All Statuses</option>
          {Object.keys(NEXT_ORDER_STATUSES).map((s) => (
            <option key={s} value={s}>{s}</option>
          ))}
        </select>
        {feedback && <span className="text-xs font-semibold text-shopzy-purple">{feedback}</span>}
      </div>

      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card overflow-x-auto">
        <table className="w-full text-left text-xs">
          <thead className="border-b border-shopzy-border text-shopzy-muted">
            <tr>
              <th className="py-2">Order Ref</th>
              <th className="py-2">Status</th>
              <th className="py-2">Payment</th>
              <th className="py-2">Items</th>
              <th className="py-2">Total</th>
              <th className="py-2 text-right">Transition</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-shopzy-border">
            {(query.data?.content ?? []).map((o) => {
              const nextOptions = NEXT_ORDER_STATUSES[o.status] ?? [];
              return (
                <tr key={o.id}>
                  <td className="py-2 font-mono font-bold text-shopzy-purple">{o.orderReference}</td>
                  <td className="py-2 font-bold">{o.status}</td>
                  <td className="py-2">{o.paymentMethod} ({o.paymentStatus})</td>
                  <td className="py-2">{o.totalItemsCount}</td>
                  <td className="py-2 font-bold">{formatInr(Number(o.grandTotal))}</td>
                  <td className="py-2 text-right space-x-1.5">
                    {nextOptions.map((next) => (
                      <Button
                        key={next}
                        size="sm"
                        variant={next === 'CANCELLED' ? 'danger' : 'secondary'}
                        onClick={() =>
                          transitionMutation.mutate({ orderRef: o.orderReference, nextStatus: next })
                        }
                      >
                        {next}
                      </Button>
                    ))}
                    {nextOptions.length === 0 && <span className="text-shopzy-muted">—</span>}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </AdminLayout>
  );
}

export function AdminCustomersPage() {
  const queryClient = useQueryClient();
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  const [feedback, setFeedback] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ['admin', 'customers', q, page],
    queryFn: () => fetchAdminCustomers({ q: q || undefined, page, size: 12 }),
  });

  const statusMutation = useMutation({
    mutationFn: ({ id, enabled, accountLocked }: { id: number; enabled: boolean; accountLocked: boolean }) =>
      updateAdminCustomerStatus(id, { enabled, accountLocked }),
    onSuccess: (updated) => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'customers'] });
      setFeedback(`Updated status for ${updated.email}.`);
    },
    onError: (err) => setFeedback(parseApiError(err, 'Could not update customer status.').message),
  });

  const roleMutation = useMutation({
    mutationFn: ({ id, roles }: { id: number; roles: string[] }) =>
      updateAdminCustomerRoles(id, roles),
    onSuccess: (updated) => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'customers'] });
      setFeedback(`Updated roles for ${updated.email}.`);
    },
    onError: (err) => setFeedback(parseApiError(err, 'Could not update roles.').message),
  });

  return (
    <AdminLayout title="Customers" subtitle="Search customer accounts, manage lock/enable states, and assign roles.">
      <div className="flex flex-wrap items-center gap-3">
        <input
          type="search"
          aria-label="Search customers"
          placeholder="Search name, email, or phone..."
          value={q}
          onChange={(e) => {
            setQ(e.target.value);
            setPage(0);
          }}
          className="rounded-xl border border-shopzy-border bg-shopzy-white px-3 py-2 text-xs"
        />
        {feedback && <span className="text-xs font-semibold text-shopzy-purple">{feedback}</span>}
      </div>

      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card overflow-x-auto">
        <table className="w-full text-left text-xs">
          <thead className="border-b border-shopzy-border text-shopzy-muted">
            <tr>
              <th className="py-2">Name</th>
              <th className="py-2">Email</th>
              <th className="py-2">Orders</th>
              <th className="py-2">Roles</th>
              <th className="py-2">Account State</th>
              <th className="py-2 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-shopzy-border">
            {(query.data?.content ?? []).map((u) => {
              const isAdminUser = u.roles.includes('ROLE_ADMIN');
              return (
                <tr key={u.id}>
                  <td className="py-2 font-bold text-shopzy-ink">{u.fullName}</td>
                  <td className="py-2">{u.email}</td>
                  <td className="py-2">{u.orderCount}</td>
                  <td className="py-2">{u.roles.join(', ')}</td>
                  <td className="py-2">
                    {u.enabled && !u.accountLocked ? (
                      <span className="rounded-full bg-emerald-50 px-2 py-0.5 text-[10px] font-bold text-emerald-700">
                        ACTIVE
                      </span>
                    ) : (
                      <span className="rounded-full bg-rose-50 px-2 py-0.5 text-[10px] font-bold text-rose-700">
                        RESTRICTED
                      </span>
                    )}
                  </td>
                  <td className="py-2 text-right space-x-2">
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() =>
                        statusMutation.mutate({
                          id: u.id,
                          enabled: !u.enabled,
                          accountLocked: u.accountLocked,
                        })
                      }
                    >
                      {u.enabled ? 'Disable' : 'Enable'}
                    </Button>
                    <Button
                      size="sm"
                      variant="secondary"
                      onClick={() =>
                        roleMutation.mutate({
                          id: u.id,
                          roles: isAdminUser ? ['ROLE_CUSTOMER'] : ['ROLE_CUSTOMER', 'ROLE_ADMIN'],
                        })
                      }
                    >
                      {isAdminUser ? 'Revoke Admin' : 'Make Admin'}
                    </Button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </AdminLayout>
  );
}

export function AdminReviewsPage() {
  const queryClient = useQueryClient();
  const [statusFilter, setStatusFilter] = useState('');
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);

  const query = useQuery({
    queryKey: ['admin', 'reviews', statusFilter, q, page],
    queryFn: () =>
      fetchAdminReviews({
        status: statusFilter || undefined,
        q: q || undefined,
        page,
        size: 12,
      }),
  });

  const moderateMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) =>
      moderateAdminReview(id, status, `Moderated to ${status}`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['admin', 'reviews'] }),
  });

  return (
    <AdminLayout title="Reviews" subtitle="Approve, reject, or hide customer product reviews.">
      <div className="flex flex-wrap gap-3">
        <input
          type="search"
          aria-label="Search reviews"
          placeholder="Search product, title, or reviewer..."
          value={q}
          onChange={(e) => {
            setQ(e.target.value);
            setPage(0);
          }}
          className="rounded-xl border border-shopzy-border bg-shopzy-white px-3 py-2 text-xs"
        />
        <select
          aria-label="Filter review status"
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value);
            setPage(0);
          }}
          className="rounded-xl border border-shopzy-border bg-shopzy-white px-3 py-2 text-xs"
        >
          <option value="">All Statuses</option>
          <option value="PENDING">PENDING</option>
          <option value="APPROVED">APPROVED</option>
          <option value="REJECTED">REJECTED</option>
          <option value="HIDDEN">HIDDEN</option>
        </select>
      </div>

      <div className="space-y-3">
        {(query.data?.content ?? []).map((r) => (
          <div
            key={r.id}
            className="flex flex-wrap items-start justify-between gap-4 rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card text-xs"
          >
            <div className="space-y-1 max-w-2xl">
              <div className="flex items-center gap-2">
                <span className="font-bold text-shopzy-purple">{r.productName}</span>
                <span className="rounded-full bg-shopzy-bg px-2 py-0.5 text-[10px] font-bold">
                  {r.moderationStatus}
                </span>
                <span>★ {r.rating}/5</span>
              </div>
              <p className="font-extrabold text-shopzy-ink">{r.title}</p>
              <p className="text-shopzy-muted">{r.comment}</p>
              <p className="text-[11px] text-shopzy-muted">By {r.reviewerName}</p>
            </div>
            <div className="flex gap-2">
              <Button size="sm" variant="secondary" onClick={() => moderateMutation.mutate({ id: r.id, status: 'APPROVED' })}>
                Approve
              </Button>
              <Button size="sm" variant="danger" onClick={() => moderateMutation.mutate({ id: r.id, status: 'REJECTED' })}>
                Reject
              </Button>
              <Button size="sm" variant="outline" onClick={() => moderateMutation.mutate({ id: r.id, status: 'HIDDEN' })}>
                Hide
              </Button>
            </div>
          </div>
        ))}
      </div>
    </AdminLayout>
  );
}
