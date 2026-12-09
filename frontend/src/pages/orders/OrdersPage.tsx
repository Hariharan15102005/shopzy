import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { ArrowRight, Package } from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { Button } from '../../components/common/Button';
import { EmptyState } from '../../components/common/EmptyState';
import { ErrorState } from '../../components/common/ErrorState';
import { LoadingState } from '../../components/common/LoadingState';
import { ProductImage } from '../../components/common/ProductImage';
import { fetchOrders } from '../../services/orderService';
import { formatInr } from '../../utils/currency';

function statusBadgeClass(status: string): string {
  switch (status) {
    case 'DELIVERED':
    case 'REFUNDED':
      return 'bg-emerald-50 text-emerald-700';
    case 'CANCELLED':
      return 'bg-rose-50 text-rose-700';
    case 'RETURN_REQUESTED':
    case 'RETURNED':
    case 'PENDING':
      return 'bg-amber-50 text-amber-800';
    default:
      return 'bg-shopzy-lavender text-shopzy-purple';
  }
}

export function OrdersPage() {
  const [page, setPage] = useState(0);

  const query = useQuery({
    queryKey: ['orders', 'list', page],
    queryFn: () => fetchOrders(page, 10),
  });

  if (query.isLoading) {
    return <LoadingState message="Loading your order history..." />;
  }

  if (query.isError) {
    return (
      <ErrorState
        title="Could not load orders"
        message="Unable to retrieve your order history right now."
        onRetry={() => query.refetch()}
      />
    );
  }

  const data = query.data;
  const orders = data?.content ?? [];

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: 'My Orders' }]} />

      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
        <h1 className="text-2xl font-extrabold text-shopzy-ink">My Orders &amp; Tracking</h1>
        <p className="mt-1 text-sm text-shopzy-muted">
          Track active shipments, download invoices, or manage cancellations and returns.
        </p>
      </div>

      {orders.length === 0 ? (
        <EmptyState
          title="You have not placed any orders yet"
          description="Explore our catalog and complete checkout to track your orders here."
          actionLabel="Start Shopping"
          actionTo="/catalog"
          icon={<Package className="h-6 w-6" aria-hidden="true" />}
        />
      ) : (
        <div className="space-y-4">
          {orders.map((order) => (
            <article
              key={order.id}
              className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card"
            >
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-shopzy-border pb-4">
                <div className="space-y-0.5">
                  <p className="font-mono text-xs font-extrabold text-shopzy-purple">
                    {order.orderReference}
                  </p>
                  <p className="text-xs text-shopzy-muted">
                    Placed on {new Date(order.createdAt).toLocaleDateString('en-IN')} ·{' '}
                    {order.totalItemsCount} {order.totalItemsCount === 1 ? 'item' : 'items'}
                  </p>
                </div>

                <div className="flex flex-wrap items-center gap-2.5">
                  <span
                    className={`rounded-full px-3 py-1 text-xs font-bold ${statusBadgeClass(
                      order.status
                    )}`}
                  >
                    {order.status.replace(/_/g, ' ')}
                  </span>
                  <span className="text-base font-extrabold text-shopzy-ink">
                    {formatInr(Number(order.grandTotal))}
                  </span>
                </div>
              </div>

              <div className="mt-4 flex flex-wrap items-center justify-between gap-4">
                <div className="flex flex-wrap items-center gap-3">
                  {order.items.slice(0, 3).map((item) => (
                    <div key={item.id} className="flex items-center gap-2.5">
                      <ProductImage
                        src={item.primaryImageUrl}
                        alt={item.productName}
                        className="h-14 w-14 rounded-xl"
                      />
                      <div className="max-w-[180px]">
                        <p className="truncate text-xs font-bold text-shopzy-ink">
                          {item.productName}
                        </p>
                        <p className="text-[11px] text-shopzy-muted">Qty: {item.quantity}</p>
                      </div>
                    </div>
                  ))}
                  {order.items.length > 3 && (
                    <span className="text-xs font-semibold text-shopzy-muted">
                      +{order.items.length - 3} more
                    </span>
                  )}
                </div>

                <Link to={`/orders/${order.orderReference}`}>
                  <Button size="sm" variant="secondary">
                    <span>View Details &amp; Track</span>
                    <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
                  </Button>
                </Link>
              </div>
            </article>
          ))}

          {data && data.totalPages > 1 && (
            <div className="flex items-center justify-between pt-2">
              <Button
                size="sm"
                variant="outline"
                disabled={data.first}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
              >
                Previous
              </Button>
              <span className="text-xs font-semibold text-shopzy-muted">
                Page {data.page + 1} of {data.totalPages}
              </span>
              <Button
                size="sm"
                variant="outline"
                disabled={data.last}
                onClick={() => setPage((p) => p + 1)}
              >
                Next
              </Button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
