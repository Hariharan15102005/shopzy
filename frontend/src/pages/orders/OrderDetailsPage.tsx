import { useState, type FormEvent } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Link, useParams } from 'react-router-dom';
import {
  CheckCircle2,
  Circle,
  Download,
  FileText,
  RotateCcw,
  Truck,
  XCircle,
} from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { Button } from '../../components/common/Button';
import { ErrorState } from '../../components/common/ErrorState';
import { Input } from '../../components/common/Input';
import { LoadingState } from '../../components/common/LoadingState';
import { ProductImage } from '../../components/common/ProductImage';
import { usePreviewUi } from '../../context/PreviewUiContext';
import {
  cancelCustomerOrder,
  completePendingOrderPayment,
  downloadOrderInvoiceBlob,
  fetchOrderDetail,
  fetchOrderInvoice,
  requestOrderReturn,
} from '../../services/orderService';
import type { InvoiceDto } from '../../types/order';
import { formatInr } from '../../utils/currency';
import { parseApiError } from '../../utils/error';

export function OrderDetailsPage() {
  const { orderReference } = useParams<{ orderReference: string }>();
  const queryClient = useQueryClient();
  const { showToast } = usePreviewUi();

  const [cancelReason, setCancelReason] = useState('');
  const [showCancelForm, setShowCancelForm] = useState(false);
  const [returnReason, setReturnReason] = useState('');
  const [returnComments, setReturnComments] = useState('');
  const [showReturnForm, setShowReturnForm] = useState(false);
  const [actionError, setActionError] = useState<string | null>(null);
  const [invoicePreview, setInvoicePreview] = useState<InvoiceDto | null>(null);

  const query = useQuery({
    queryKey: ['orders', 'detail', orderReference],
    queryFn: () => fetchOrderDetail(orderReference!),
    enabled: Boolean(orderReference),
  });

  const refreshOrderData = (updatedOrder: unknown) => {
    queryClient.setQueryData(['orders', 'detail', orderReference], updatedOrder);
    queryClient.invalidateQueries({ queryKey: ['orders', 'list'] });
  };

  const payMutation = useMutation({
    mutationFn: () =>
      completePendingOrderPayment(orderReference!, { simulateOutcome: 'SUCCESS' }),
    onSuccess: (updated) => {
      refreshOrderData(updated);
      setActionError(null);
      showToast('Payment confirmed. Order is now CONFIRMED.');
    },
    onError: (err) => setActionError(parseApiError(err, 'Payment could not be confirmed.').message),
  });

  const cancelMutation = useMutation({
    mutationFn: (reason: string) => cancelCustomerOrder(orderReference!, reason),
    onSuccess: (updated) => {
      refreshOrderData(updated);
      setShowCancelForm(false);
      setCancelReason('');
      setActionError(null);
      showToast('Order cancelled and inventory released.');
    },
    onError: (err) => setActionError(parseApiError(err, 'Could not cancel order.').message),
  });

  const returnMutation = useMutation({
    mutationFn: (payload: { reason: string; comments?: string }) =>
      requestOrderReturn(orderReference!, payload),
    onSuccess: (updated) => {
      refreshOrderData(updated);
      setShowReturnForm(false);
      setReturnReason('');
      setReturnComments('');
      setActionError(null);
      showToast('Return request submitted.');
    },
    onError: (err) => setActionError(parseApiError(err, 'Could not submit return request.').message),
  });

  const handleViewInvoice = async () => {
    try {
      const inv = await fetchOrderInvoice(orderReference!);
      setInvoicePreview(inv);
    } catch (err) {
      setActionError(parseApiError(err, 'Could not load invoice.').message);
    }
  };

  const handleDownloadInvoice = async () => {
    try {
      const blob = await downloadOrderInvoiceBlob(orderReference!);
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `invoice-${orderReference}.txt`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
    } catch (err) {
      setActionError(parseApiError(err, 'Could not download invoice.').message);
    }
  };

  if (query.isLoading) {
    return <LoadingState message="Loading order details & tracking timeline..." />;
  }

  if (query.isError || !query.data) {
    return (
      <ErrorState
        title="Order not found"
        message="This order could not be retrieved."
        onRetry={() => query.refetch()}
      />
    );
  }

  const order = query.data;

  const onCancelSubmit = (e: FormEvent) => {
    e.preventDefault();
    if (cancelReason.trim().length < 3) {
      setActionError('Please enter a cancellation reason (at least 3 characters).');
      return;
    }
    cancelMutation.mutate(cancelReason.trim());
  };

  const onReturnSubmit = (e: FormEvent) => {
    e.preventDefault();
    if (returnReason.trim().length < 3) {
      setActionError('Please enter a return reason.');
      return;
    }
    returnMutation.mutate({
      reason: returnReason.trim(),
      comments: returnComments.trim() || undefined,
    });
  };

  return (
    <div className="space-y-6">
      <Breadcrumbs
        items={[{ label: 'My Orders', to: '/orders' }, { label: order.orderReference }]}
      />

      {/* Order Header */}
      <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <p className="font-mono text-xs font-extrabold text-shopzy-purple">
              {order.orderReference}
            </p>
            <h1 className="mt-1 text-2xl font-extrabold text-shopzy-ink">
              Order Status: {order.status.replace(/_/g, ' ')}
            </h1>
            <p className="mt-1 text-xs text-shopzy-muted">
              Placed on {new Date(order.createdAt).toLocaleString('en-IN')} · Delivery:{' '}
              {order.deliveryOption}
            </p>
          </div>

          <div className="flex flex-wrap gap-2">
            <Button type="button" size="sm" variant="outline" onClick={handleViewInvoice}>
              <FileText className="h-3.5 w-3.5" aria-hidden="true" />
              <span>View Invoice</span>
            </Button>
            <Button type="button" size="sm" variant="secondary" onClick={handleDownloadInvoice}>
              <Download className="h-3.5 w-3.5" aria-hidden="true" />
              <span>Download Invoice</span>
            </Button>
            {order.payable && (
              <Button
                type="button"
                size="sm"
                disabled={payMutation.isPending}
                onClick={() => payMutation.mutate()}
              >
                {payMutation.isPending ? 'Confirming...' : 'Complete Pending Payment'}
              </Button>
            )}
            {order.cancellable && (
              <Button
                type="button"
                size="sm"
                variant="danger"
                onClick={() => setShowCancelForm((v) => !v)}
              >
                <XCircle className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Cancel Order</span>
              </Button>
            )}
            {order.returnable && (
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => setShowReturnForm((v) => !v)}
              >
                <RotateCcw className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Request Return</span>
              </Button>
            )}
          </div>
        </div>

        {actionError && (
          <div
            role="alert"
            className="mt-4 rounded-xl border border-rose-200 bg-rose-50 p-3 text-xs font-medium text-rose-700"
          >
            {actionError}
          </div>
        )}

        {showCancelForm && (
          <form
            onSubmit={onCancelSubmit}
            className="mt-4 space-y-3 rounded-2xl border border-rose-200 bg-rose-50/50 p-4"
          >
            <Input
              label="Reason for Cancellation"
              placeholder="Ordered by mistake / Need to change delivery address"
              value={cancelReason}
              onChange={(e) => setCancelReason(e.target.value)}
            />
            <div className="flex gap-2">
              <Button type="submit" size="sm" variant="danger" disabled={cancelMutation.isPending}>
                {cancelMutation.isPending ? 'Cancelling...' : 'Confirm Cancellation'}
              </Button>
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => setShowCancelForm(false)}
              >
                Keep Order
              </Button>
            </div>
          </form>
        )}

        {showReturnForm && (
          <form
            onSubmit={onReturnSubmit}
            className="mt-4 space-y-3 rounded-2xl border border-shopzy-lilac bg-shopzy-lavender/30 p-4"
          >
            <Input
              label="Return Reason"
              placeholder="Damaged item / Wrong size or model"
              value={returnReason}
              onChange={(e) => setReturnReason(e.target.value)}
            />
            <Input
              label="Additional Comments (Optional)"
              placeholder="Package seal intact..."
              value={returnComments}
              onChange={(e) => setReturnComments(e.target.value)}
            />
            <div className="flex gap-2">
              <Button type="submit" size="sm" disabled={returnMutation.isPending}>
                {returnMutation.isPending ? 'Submitting...' : 'Submit Return Request'}
              </Button>
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => setShowReturnForm(false)}
              >
                Cancel
              </Button>
            </div>
          </form>
        )}
      </section>

      {/* Tracking Timeline */}
      <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <Truck className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
            <h2 className="text-lg font-extrabold text-shopzy-ink">Tracking Timeline</h2>
          </div>
          {order.shipment && (
            <p className="text-xs font-semibold text-shopzy-muted">
              {order.shipment.carrierName} · Tracking:{' '}
              <span className="font-mono text-shopzy-purple">{order.shipment.trackingNumber}</span>
              {' · '}Est. Delivery: {order.shipment.estimatedDeliveryDate}
            </p>
          )}
        </div>

        <ol className="mt-5 space-y-4">
          {order.trackingTimeline.map((step) => (
            <li key={step.key} className="flex items-start gap-3">
              {step.completed ? (
                <CheckCircle2
                  className={`mt-0.5 h-5 w-5 shrink-0 ${
                    step.current ? 'text-shopzy-purple' : 'text-emerald-600'
                  }`}
                  aria-hidden="true"
                />
              ) : (
                <Circle className="mt-0.5 h-5 w-5 shrink-0 text-shopzy-border" aria-hidden="true" />
              )}
              <div className="flex-1">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <p
                    className={`text-sm font-bold ${
                      step.completed ? 'text-shopzy-ink' : 'text-shopzy-muted'
                    }`}
                  >
                    {step.label}
                  </p>
                  {step.timestamp && (
                    <span className="text-[11px] text-shopzy-muted">
                      {new Date(step.timestamp).toLocaleString('en-IN')}
                    </span>
                  )}
                </div>
                <p className="text-xs text-shopzy-muted">{step.description}</p>
              </div>
            </li>
          ))}
        </ol>
      </section>

      {/* Items, Shipping, Payment & Refunds */}
      <div className="grid gap-6 lg:grid-cols-12">
        <div className="space-y-4 lg:col-span-8">
          <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
            <h2 className="text-base font-extrabold text-shopzy-ink">
              Order Items ({order.items.length})
            </h2>
            <div className="mt-4 space-y-3">
              {order.items.map((item) => (
                <div
                  key={item.id}
                  className="flex items-center justify-between gap-4 rounded-2xl border border-shopzy-border p-3"
                >
                  <div className="flex items-center gap-3">
                    <ProductImage
                      src={item.primaryImageUrl}
                      alt={item.productName}
                      className="h-16 w-16 shrink-0 rounded-xl"
                    />
                    <div>
                      <p className="text-[11px] font-bold uppercase text-shopzy-purple">
                        {item.brandName}
                      </p>
                      <Link
                        to={`/product/${item.productSlug}`}
                        className="text-sm font-bold text-shopzy-ink hover:text-shopzy-purple"
                      >
                        {item.productName}
                      </Link>
                      {item.variantLabel && (
                        <p className="text-xs text-shopzy-muted">{item.variantLabel}</p>
                      )}
                      <p className="text-xs text-shopzy-muted">
                        Qty: {item.quantity} × {formatInr(Number(item.unitPrice))}
                      </p>
                    </div>
                  </div>
                  <span className="text-sm font-extrabold text-shopzy-ink">
                    {formatInr(Number(item.lineTotal))}
                  </span>
                </div>
              ))}
            </div>
          </section>

          {order.returnRequest && (
            <section className="rounded-3xl border border-amber-200 bg-amber-50/60 p-5 text-xs">
              <h3 className="text-sm font-extrabold text-amber-900">
                Return Request ({order.returnRequest.returnReference})
              </h3>
              <p className="mt-1 text-amber-800">
                Status: <strong>{order.returnRequest.status}</strong> · Reason:{' '}
                {order.returnRequest.reason}
              </p>
            </section>
          )}

          {order.refunds.length > 0 && (
            <section className="rounded-3xl border border-emerald-200 bg-emerald-50/70 p-5 text-xs">
              <h3 className="text-sm font-extrabold text-emerald-900">Refunds</h3>
              {order.refunds.map((ref) => (
                <div key={ref.refundReference} className="mt-2 text-emerald-800">
                  <strong>{ref.refundReference}</strong> · {formatInr(Number(ref.amount))} ·{' '}
                  {ref.status} ({ref.reason})
                </div>
              ))}
            </section>
          )}
        </div>

        <aside className="space-y-4 lg:col-span-4">
          <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card text-xs">
            <h2 className="text-sm font-extrabold text-shopzy-ink">Delivery Address</h2>
            <div className="mt-2 space-y-0.5 text-shopzy-muted">
              <p className="font-bold text-shopzy-ink">{order.shippingAddress.fullName}</p>
              <p>{order.shippingAddress.addressLine1}</p>
              {order.shippingAddress.addressLine2 && <p>{order.shippingAddress.addressLine2}</p>}
              <p>
                {order.shippingAddress.city}, {order.shippingAddress.state} –{' '}
                {order.shippingAddress.postalCode}
              </p>
              <p className="font-semibold text-shopzy-ink">Phone: {order.shippingAddress.phone}</p>
            </div>
          </div>

          {order.payment && (
            <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card text-xs">
              <h2 className="text-sm font-extrabold text-shopzy-ink">Payment Information</h2>
              <dl className="mt-2 space-y-1.5">
                <div className="flex justify-between">
                  <dt className="text-shopzy-muted">Method</dt>
                  <dd className="font-bold text-shopzy-ink">{order.payment.paymentMethod}</dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-shopzy-muted">Status</dt>
                  <dd className="font-bold text-shopzy-purple">{order.payment.status}</dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-shopzy-muted">Instrument</dt>
                  <dd className="font-medium text-shopzy-ink">{order.payment.maskedInstrument}</dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-shopzy-muted">Tx Ref</dt>
                  <dd className="font-mono text-shopzy-ink">{order.payment.transactionReference}</dd>
                </div>
              </dl>
            </div>
          )}

          <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card text-sm">
            <h2 className="text-sm font-extrabold text-shopzy-ink">Price Breakdown</h2>
            <div className="mt-3 space-y-1.5 border-y border-shopzy-border py-3 text-xs">
              <div className="flex justify-between text-shopzy-muted">
                <span>Subtotal</span>
                <span className="font-semibold text-shopzy-ink">{formatInr(Number(order.subtotal))}</span>
              </div>
              {Number(order.couponDiscount) > 0 && (
                <div className="flex justify-between text-emerald-700">
                  <span>Coupon ({order.couponCode})</span>
                  <span>−{formatInr(Number(order.couponDiscount))}</span>
                </div>
              )}
              <div className="flex justify-between text-shopzy-muted">
                <span>Shipping</span>
                <span>
                  {Number(order.shippingFee) === 0 ? 'Free' : formatInr(Number(order.shippingFee))}
                </span>
              </div>
              <div className="flex justify-between text-shopzy-muted">
                <span>GST ({Number(order.taxRatePercent ?? 18)}%)</span>
                <span>{formatInr(Number(order.taxAmount))}</span>
              </div>
            </div>
            <div className="mt-3 flex justify-between text-base font-extrabold text-shopzy-ink">
              <span>Grand Total</span>
              <span>{formatInr(Number(order.grandTotal))}</span>
            </div>
          </div>
        </aside>
      </div>

      {/* Printable Invoice Preview */}
      {invoicePreview && (
        <section className="rounded-3xl border border-shopzy-purple bg-shopzy-white p-6 shadow-card">
          <div className="flex items-center justify-between border-b border-shopzy-border pb-3">
            <div>
              <h2 className="text-base font-extrabold text-shopzy-ink">
                Tax Invoice {invoicePreview.invoiceNumber}
              </h2>
              <p className="text-xs text-shopzy-muted">
                Billed to {invoicePreview.customerName} ({invoicePreview.customerEmail})
              </p>
            </div>
            <Button size="sm" variant="ghost" onClick={() => setInvoicePreview(null)}>
              Close
            </Button>
          </div>
          <div className="mt-4 space-y-2 text-xs">
            {invoicePreview.items.map((item) => (
              <div key={item.id} className="flex justify-between">
                <span>
                  {item.productName} × {item.quantity}
                </span>
                <span className="font-bold">{formatInr(Number(item.lineTotal))}</span>
              </div>
            ))}
            <div className="border-t border-shopzy-border pt-2 font-extrabold flex justify-between text-sm">
              <span>Invoice Total (incl. {Number(invoicePreview.taxRatePercent)}% GST)</span>
              <span>{formatInr(Number(invoicePreview.grandTotal))}</span>
            </div>
          </div>
        </section>
      )}
    </div>
  );
}
