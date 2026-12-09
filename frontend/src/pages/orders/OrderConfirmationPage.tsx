import { useQuery } from '@tanstack/react-query';
import { Link, useLocation, useParams } from 'react-router-dom';
import { CheckCircle2, Clock, Package, Truck } from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { Button } from '../../components/common/Button';
import { ErrorState } from '../../components/common/ErrorState';
import { LoadingState } from '../../components/common/LoadingState';
import { fetchOrderDetail } from '../../services/orderService';
import type { OrderDetailDto } from '../../types/order';
import { formatInr } from '../../utils/currency';

export function OrderConfirmationPage() {
  const { orderReference } = useParams<{ orderReference: string }>();
  const location = useLocation();
  const navOrder = (location.state as { order?: OrderDetailDto } | null)?.order;

  const query = useQuery({
    queryKey: ['orders', 'detail', orderReference],
    queryFn: () => fetchOrderDetail(orderReference!),
    enabled: Boolean(orderReference) && !navOrder,
    initialData: navOrder,
  });

  if (query.isLoading && !query.data) {
    return <LoadingState message="Loading order confirmation..." />;
  }

  if ((query.isError && !query.data) || !query.data) {
    return (
      <ErrorState
        title="Order confirmation unavailable"
        message="We could not locate this order reference."
        onRetry={() => query.refetch()}
      />
    );
  }

  const order = query.data;
  const isPendingPayment = order.status === 'PENDING';

  return (
    <div className="space-y-6">
      <Breadcrumbs
        items={[
          { label: 'My Orders', to: '/orders' },
          { label: order.orderReference },
          { label: 'Confirmation' },
        ]}
      />

      <section className="mx-auto max-w-3xl rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-8">
        <div className="flex items-start gap-4">
          <div
            className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl ${
              isPendingPayment ? 'bg-amber-50 text-amber-700' : 'bg-emerald-50 text-emerald-700'
            }`}
          >
            {isPendingPayment ? (
              <Clock className="h-6 w-6" aria-hidden="true" />
            ) : (
              <CheckCircle2 className="h-6 w-6" aria-hidden="true" />
            )}
          </div>
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-shopzy-purple">
              Order Reference: {order.orderReference}
            </p>
            <h1 className="mt-1 text-2xl font-extrabold text-shopzy-ink">
              {isPendingPayment
                ? 'Order Created — Awaiting Payment Confirmation'
                : 'Thank You! Your SHOPZY Order Is Confirmed'}
            </h1>
            <p className="mt-1 text-sm text-shopzy-muted">
              {isPendingPayment
                ? 'Complete your simulated payment on the Order Details page to confirm dispatch.'
                : 'Inventory has been reserved and your shipment label has been created.'}
            </p>
          </div>
        </div>

        <div className="mt-6 grid gap-4 rounded-2xl border border-shopzy-border bg-shopzy-bg p-4 text-xs sm:grid-cols-3">
          <div>
            <p className="font-semibold text-shopzy-muted">Order Status</p>
            <p className="mt-1 font-extrabold text-shopzy-ink">{order.status}</p>
          </div>
          <div>
            <p className="font-semibold text-shopzy-muted">Payment</p>
            <p className="mt-1 font-extrabold text-shopzy-ink">
              {order.payment?.paymentMethod} · {order.payment?.status}
            </p>
          </div>
          <div>
            <p className="font-semibold text-shopzy-muted">Tracking Number</p>
            <p className="mt-1 font-mono font-bold text-shopzy-purple">
              {order.shipment?.trackingNumber || 'Pending'}
            </p>
          </div>
        </div>

        <div className="mt-6 space-y-2 border-y border-shopzy-border py-4 text-sm">
          <div className="flex justify-between text-shopzy-muted">
            <span>Delivering To</span>
            <span className="font-semibold text-shopzy-ink">
              {order.shippingAddress.fullName}, {order.shippingAddress.city} –{' '}
              {order.shippingAddress.postalCode}
            </span>
          </div>
          {order.shipment && (
            <div className="flex justify-between text-shopzy-muted">
              <span>Estimated Delivery</span>
              <span className="font-semibold text-shopzy-ink">
                {order.shipment.estimatedDeliveryDate}
              </span>
            </div>
          )}
          <div className="flex justify-between text-base font-extrabold text-shopzy-ink">
            <span>Total Paid / Payable</span>
            <span>{formatInr(Number(order.grandTotal))}</span>
          </div>
        </div>

        <div className="mt-6 flex flex-wrap gap-3">
          <Link to={`/orders/${order.orderReference}`}>
            <Button>
              <Truck className="h-4 w-4" aria-hidden="true" />
              <span>Track &amp; Manage Order</span>
            </Button>
          </Link>
          <Link to="/orders">
            <Button variant="outline">
              <Package className="h-4 w-4" aria-hidden="true" />
              <span>View Order History</span>
            </Button>
          </Link>
          <Link to="/catalog">
            <Button variant="ghost">Continue Shopping</Button>
          </Link>
        </div>
      </section>
    </div>
  );
}
