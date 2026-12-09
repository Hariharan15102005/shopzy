import { useEffect, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  AlertTriangle,
  CheckCircle2,
  CreditCard,
  MapPin,
  Plus,
  ShieldCheck,
  Smartphone,
  Truck,
  Wallet,
} from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { Button } from '../../components/common/Button';
import { EmptyState } from '../../components/common/EmptyState';
import { Input } from '../../components/common/Input';
import { LoadingState } from '../../components/common/LoadingState';
import { ProductImage } from '../../components/common/ProductImage';
import { Select } from '../../components/common/Select';
import { usePreviewUi } from '../../context/PreviewUiContext';
import { createAddress, fetchMyAddresses } from '../../services/accountService';
import { fetchCheckoutSummary, placeOrder } from '../../services/orderService';
import type { AddressRequest } from '../../types/auth';
import type { DeliveryOptionCode, PaymentMethodCode, SimulateOutcome } from '../../types/order';
import { formatInr } from '../../utils/currency';
import { parseApiError } from '../../utils/error';

const inlineAddressSchema = z.object({
  fullName: z.string().trim().min(2, 'Recipient name is required').max(120),
  phone: z.string().trim().regex(/^[6-9][0-9]{9}$/, 'Enter a valid 10-digit Indian mobile number'),
  addressLine1: z.string().trim().min(5, 'Address line 1 is required').max(255),
  addressLine2: z.string().trim().max(255).optional().or(z.literal('')),
  landmark: z.string().trim().max(150).optional().or(z.literal('')),
  city: z.string().trim().min(2, 'City is required').max(100),
  state: z.string().trim().min(2, 'State is required').max(100),
  postalCode: z.string().trim().regex(/^[1-9][0-9]{5}$/, 'Enter a valid 6-digit PIN code'),
  addressType: z.enum(['HOME', 'WORK', 'OTHER']),
});

type InlineAddressValues = z.infer<typeof inlineAddressSchema>;

function newIdempotencyKey(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID();
  }
  return `ord-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`;
}

const STEPS = [
  { id: 1, label: 'Delivery Address' },
  { id: 2, label: 'Delivery Options' },
  { id: 3, label: 'Payment Method' },
  { id: 4, label: 'Review & Place Order' },
] as const;

export function CheckoutPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { cartData, isCartLoading, showToast } = usePreviewUi();

  const [step, setStep] = useState<number>(1);
  const [selectedAddressId, setSelectedAddressId] = useState<number | null>(null);
  const [showAddAddress, setShowAddAddress] = useState(false);
  const [deliveryOption, setDeliveryOption] = useState<DeliveryOptionCode>('STANDARD');
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethodCode>('COD');
  const [simulateOutcome, setSimulateOutcome] = useState<SimulateOutcome>('SUCCESS');
  const [sandboxVpa, setSandboxVpa] = useState('shopper@okaxis');
  const [cardLast4Label, setCardLast4Label] = useState('4242');
  const [idempotencyKey, setIdempotencyKey] = useState<string>(() => newIdempotencyKey());
  const [checkoutError, setCheckoutError] = useState<string | null>(null);

  const addressesQuery = useQuery({
    queryKey: ['account', 'addresses'],
    queryFn: fetchMyAddresses,
  });

  const summaryQuery = useQuery({
    queryKey: ['checkout', 'summary', selectedAddressId, deliveryOption, cartData?.appliedCouponCode ?? ''],
    queryFn: () =>
      fetchCheckoutSummary({
        addressId: selectedAddressId,
        deliveryOption,
        couponCode: cartData?.appliedCouponCode ?? undefined,
      }),
    enabled: Boolean(cartData && cartData.items.length > 0),
  });

  useEffect(() => {
    const addresses = addressesQuery.data;
    if (addresses && addresses.length > 0 && selectedAddressId === null) {
      const def = addresses.find((a) => a.isDefault) ?? addresses[0];
      setSelectedAddressId(def.id);
    }
  }, [addressesQuery.data, selectedAddressId]);

  useEffect(() => {
    if (summaryQuery.data?.simulatedPaymentsEnabled === false && paymentMethod !== 'COD') {
      setPaymentMethod('COD');
      setSimulateOutcome('SUCCESS');
    }
  }, [summaryQuery.data?.simulatedPaymentsEnabled, paymentMethod]);

  const {
    register,
    handleSubmit: handleAddressSubmit,
    reset: resetAddressForm,
    formState: { errors: addrErrors },
  } = useForm<InlineAddressValues>({
    resolver: zodResolver(inlineAddressSchema),
    defaultValues: { addressType: 'HOME' },
  });

  const addAddressMutation = useMutation({
    mutationFn: (payload: AddressRequest) => createAddress(payload),
    onSuccess: (created) => {
      queryClient.invalidateQueries({ queryKey: ['account', 'addresses'] });
      setSelectedAddressId(created.id);
      setShowAddAddress(false);
      resetAddressForm({ addressType: 'HOME' });
      showToast('Delivery address saved.');
    },
    onError: (err) => {
      setCheckoutError(parseApiError(err, 'Could not save address.').message);
    },
  });

  const placeOrderMutation = useMutation({
    mutationFn: (payload: Parameters<typeof placeOrder>[0]) => placeOrder(payload),
    onSuccess: (order) => {
      queryClient.invalidateQueries({ queryKey: ['shop', 'cart'] });
      queryClient.invalidateQueries({ queryKey: ['orders'] });
      navigate(`/orders/${order.orderReference}/confirmation`, {
        replace: true,
        state: { order },
      });
    },
    onError: (err) => {
      const parsed = parseApiError(err, 'Could not place your order.');
      setCheckoutError(parsed.message);
      // Generate a fresh key if payment simulation declined so user can retry cleanly
      if (parsed.status === 402) {
        setIdempotencyKey(newIdempotencyKey());
      }
    },
  });

  if (isCartLoading || addressesQuery.isLoading) {
    return <LoadingState message="Preparing secure checkout..." />;
  }

  const cartItems = cartData?.items ?? [];
  if (cartItems.length === 0) {
    return (
      <div className="space-y-6">
        <Breadcrumbs items={[{ label: 'Shopping Cart', to: '/cart' }, { label: 'Checkout' }]} />
        <EmptyState
          title="Your cart is empty"
          description="Add products to your shopping cart before proceeding to checkout."
          actionLabel="Browse Products"
          actionTo="/catalog"
        />
      </div>
    );
  }

  const addresses = addressesQuery.data ?? [];
  const selectedAddress = addresses.find((a) => a.id === selectedAddressId) ?? null;
  const summary = summaryQuery.data;

  const handlePlaceOrder = () => {
    if (!selectedAddressId) {
      setCheckoutError('Please select or add a delivery address.');
      setStep(1);
      return;
    }
    setCheckoutError(null);
    placeOrderMutation.mutate({
      addressId: selectedAddressId,
      deliveryOption,
      paymentMethod,
      idempotencyKey,
      couponCode: summary?.appliedCouponCode ?? undefined,
      simulateOutcome: paymentMethod === 'COD' ? 'SUCCESS' : simulateOutcome,
      sandboxVpa: paymentMethod === 'UPI_SIMULATED' ? sandboxVpa : undefined,
      cardLast4Label: paymentMethod === 'CARD_SIMULATED' ? cardLast4Label : undefined,
    });
  };

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: 'Shopping Cart', to: '/cart' }, { label: 'Checkout' }]} />

      {/* Stepper Header */}
      <nav aria-label="Checkout steps" className="grid grid-cols-2 gap-2 sm:grid-cols-4">
        {STEPS.map((s) => {
          const active = step === s.id;
          const completed = step > s.id;
          return (
            <button
              key={s.id}
              type="button"
              onClick={() => {
                if (s.id === 1 || selectedAddressId) setStep(s.id);
              }}
              className={`flex items-center gap-2 rounded-2xl border px-3.5 py-2.5 text-left text-xs font-bold transition ${
                active
                  ? 'border-shopzy-purple bg-shopzy-lavender text-shopzy-purple'
                  : completed
                  ? 'border-emerald-200 bg-emerald-50 text-emerald-800'
                  : 'border-shopzy-border bg-shopzy-white text-shopzy-muted'
              }`}
            >
              <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-white text-[11px] font-extrabold shadow-xs">
                {s.id}
              </span>
              <span className="truncate">{s.label}</span>
            </button>
          );
        })}
      </nav>

      {checkoutError && (
        <div
          role="alert"
          className="flex items-start gap-2.5 rounded-2xl border border-rose-200 bg-rose-50 p-4 text-xs font-medium text-rose-800"
        >
          <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-rose-600" aria-hidden="true" />
          <span>{checkoutError}</span>
        </div>
      )}

      {summary && !summary.readyForCheckout && summary.stockIssues.length > 0 && (
        <div
          role="alert"
          className="rounded-2xl border border-amber-200 bg-amber-50 p-4 text-xs font-medium text-amber-900"
        >
          <p className="font-bold">Stock availability update required:</p>
          <ul className="mt-1 list-disc pl-4">
            {summary.stockIssues.map((issue) => (
              <li key={issue}>{issue}</li>
            ))}
          </ul>
          <Link to="/cart" className="mt-2 inline-block font-bold text-shopzy-purple underline">
            Return to Cart to Adjust Quantities
          </Link>
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-12">
        <div className="space-y-5 lg:col-span-8">
          {/* STEP 1: DELIVERY ADDRESS */}
          {step === 1 && (
            <section className="space-y-4 rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-2.5">
                  <MapPin className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
                  <h1 className="text-lg font-extrabold text-shopzy-ink">1. Select Delivery Address</h1>
                </div>
                <Button
                  type="button"
                  size="sm"
                  variant="secondary"
                  onClick={() => setShowAddAddress((v) => !v)}
                >
                  <Plus className="h-4 w-4" aria-hidden="true" />
                  <span>{showAddAddress ? 'Hide Form' : 'Add New Address'}</span>
                </Button>
              </div>

              {showAddAddress && (
                <form
                  onSubmit={handleAddressSubmit((vals) =>
                    addAddressMutation.mutate({
                      ...vals,
                      addressLine2: vals.addressLine2 || undefined,
                      landmark: vals.landmark || undefined,
                      isDefault: addresses.length === 0,
                    })
                  )}
                  className="space-y-3 rounded-2xl border border-shopzy-lilac bg-shopzy-bg p-4"
                  noValidate
                >
                  <div className="grid gap-3 sm:grid-cols-2">
                    <Input label="Recipient Name" error={addrErrors.fullName?.message} {...register('fullName')} />
                    <Input label="Mobile Number" error={addrErrors.phone?.message} {...register('phone')} />
                  </div>
                  <Input label="Address Line 1" error={addrErrors.addressLine1?.message} {...register('addressLine1')} />
                  <div className="grid gap-3 sm:grid-cols-3">
                    <Input label="City" error={addrErrors.city?.message} {...register('city')} />
                    <Input label="State" error={addrErrors.state?.message} {...register('state')} />
                    <Input label="PIN Code" error={addrErrors.postalCode?.message} {...register('postalCode')} />
                  </div>
                  <Select
                    label="Address Type"
                    options={[
                      { label: 'Home', value: 'HOME' },
                      { label: 'Work', value: 'WORK' },
                      { label: 'Other', value: 'OTHER' },
                    ]}
                    {...register('addressType')}
                  />
                  <Button type="submit" size="sm" disabled={addAddressMutation.isPending}>
                    {addAddressMutation.isPending ? 'Saving...' : 'Save & Use Address'}
                  </Button>
                </form>
              )}

              {addresses.length === 0 ? (
                <p className="text-xs text-shopzy-muted">
                  No saved addresses found. Add a delivery address above to continue.
                </p>
              ) : (
                <div className="grid gap-3 sm:grid-cols-2">
                  {addresses.map((addr) => {
                    const isSelected = addr.id === selectedAddressId;
                    return (
                      <label
                        key={addr.id}
                        className={`cursor-pointer rounded-2xl border p-4 transition ${
                          isSelected
                            ? 'border-shopzy-purple bg-shopzy-lavender/40 ring-1 ring-shopzy-purple'
                            : 'border-shopzy-border bg-shopzy-white hover:border-shopzy-lilac'
                        }`}
                      >
                        <div className="flex items-start justify-between gap-2">
                          <div className="flex items-center gap-2">
                            <input
                              type="radio"
                              name="deliveryAddress"
                              checked={isSelected}
                              onChange={() => setSelectedAddressId(addr.id)}
                              className="text-shopzy-purple focus:ring-shopzy-purple"
                            />
                            <span className="text-sm font-extrabold text-shopzy-ink">{addr.fullName}</span>
                          </div>
                          <span className="rounded-full bg-shopzy-bg px-2 py-0.5 text-[10px] font-bold">
                            {addr.addressType}
                          </span>
                        </div>
                        <p className="mt-2 text-xs text-shopzy-muted">
                          {addr.addressLine1}
                          {addr.addressLine2 ? `, ${addr.addressLine2}` : ''}
                        </p>
                        <p className="text-xs text-shopzy-muted">
                          {addr.city}, {addr.state} – {addr.postalCode}
                        </p>
                        <p className="mt-1 text-xs font-semibold text-shopzy-ink">Mobile: {addr.phone}</p>
                      </label>
                    );
                  })}
                </div>
              )}

              <div className="flex justify-end pt-2">
                <Button type="button" disabled={!selectedAddressId} onClick={() => setStep(2)}>
                  Continue to Delivery Options
                </Button>
              </div>
            </section>
          )}

          {/* STEP 2: DELIVERY OPTIONS */}
          {step === 2 && (
            <section className="space-y-4 rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
              <div className="flex items-center gap-2.5">
                <Truck className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
                <h1 className="text-lg font-extrabold text-shopzy-ink">2. Choose Delivery Speed</h1>
              </div>

              <div className="space-y-3">
                {(summary?.deliveryOptions ?? []).map((opt) => {
                  const selected = deliveryOption === opt.code;
                  return (
                    <label
                      key={opt.code}
                      className={`flex cursor-pointer items-center justify-between gap-3 rounded-2xl border p-4 transition ${
                        selected
                          ? 'border-shopzy-purple bg-shopzy-lavender/40 ring-1 ring-shopzy-purple'
                          : 'border-shopzy-border hover:border-shopzy-lilac'
                      }`}
                    >
                      <div className="flex items-center gap-3">
                        <input
                          type="radio"
                          name="deliveryOption"
                          value={opt.code}
                          checked={selected}
                          onChange={() => setDeliveryOption(opt.code)}
                          className="text-shopzy-purple focus:ring-shopzy-purple"
                        />
                        <div>
                          <p className="text-sm font-bold text-shopzy-ink">{opt.label}</p>
                          <p className="text-xs text-shopzy-muted">
                            Estimated arrival: {opt.estimatedArrivalDate}
                          </p>
                        </div>
                      </div>
                      <span className="text-sm font-extrabold text-shopzy-ink">
                        {Number(opt.fee) === 0 ? (
                          <span className="text-emerald-700">Free</span>
                        ) : (
                          formatInr(Number(opt.fee))
                        )}
                      </span>
                    </label>
                  );
                })}
              </div>

              <div className="flex justify-between pt-2">
                <Button type="button" variant="outline" onClick={() => setStep(1)}>
                  Back
                </Button>
                <Button type="button" onClick={() => setStep(3)}>
                  Continue to Payment
                </Button>
              </div>
            </section>
          )}

          {/* STEP 3: PAYMENT SELECTION */}
          {step === 3 && (
            <section className="space-y-4 rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
              <div className="flex items-center gap-2.5">
                <Wallet className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
                <h1 className="text-lg font-extrabold text-shopzy-ink">3. Select Payment Method</h1>
              </div>

              <div className="rounded-2xl border border-shopzy-lilac bg-shopzy-lavender/50 px-4 py-3 text-xs text-shopzy-ink">
                {summary?.simulatedPaymentsEnabled === false ? (
                  <>
                    <strong>Production Checkout:</strong> Cash on Delivery (COD) is currently
                    enabled. Online card and UPI payments will appear once live gateway verification
                    is configured.
                  </>
                ) : (
                  <>
                    <strong>Safe Payment Sandbox:</strong> No external payment gateway is connected.
                    Real card numbers and CVV are never collected or stored.
                  </>
                )}
              </div>

              <div className="space-y-3">
                <label
                  className={`block cursor-pointer rounded-2xl border p-4 transition ${
                    paymentMethod === 'COD'
                      ? 'border-shopzy-purple bg-shopzy-lavender/40 ring-1 ring-shopzy-purple'
                      : 'border-shopzy-border'
                  }`}
                >
                  <div className="flex items-center gap-3">
                    <input
                      type="radio"
                      name="paymentMethod"
                      checked={paymentMethod === 'COD'}
                      onChange={() => {
                        setPaymentMethod('COD');
                        setSimulateOutcome('SUCCESS');
                      }}
                    />
                    <Wallet className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
                    <div>
                      <p className="text-sm font-bold text-shopzy-ink">Cash on Delivery (COD)</p>
                      <p className="text-xs text-shopzy-muted">Pay via cash or UPI when your order arrives</p>
                    </div>
                  </div>
                </label>

                {summary?.simulatedPaymentsEnabled !== false && (
                  <>
                <div
                  className={`rounded-2xl border p-4 transition ${
                    paymentMethod === 'UPI_SIMULATED'
                      ? 'border-shopzy-purple bg-shopzy-lavender/40 ring-1 ring-shopzy-purple'
                      : 'border-shopzy-border'
                  }`}
                >
                  <label className="flex cursor-pointer items-center gap-3">
                    <input
                      type="radio"
                      name="paymentMethod"
                      checked={paymentMethod === 'UPI_SIMULATED'}
                      onChange={() => setPaymentMethod('UPI_SIMULATED')}
                    />
                    <Smartphone className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
                    <div>
                      <p className="text-sm font-bold text-shopzy-ink">UPI (Sandbox Simulation)</p>
                      <p className="text-xs text-shopzy-muted">Test instant UPI payment confirmation or failure</p>
                    </div>
                  </label>
                  {paymentMethod === 'UPI_SIMULATED' && (
                    <div className="mt-3 grid gap-3 border-t border-shopzy-border pt-3 sm:grid-cols-2">
                      <Input
                        label="Sandbox UPI Handle"
                        value={sandboxVpa}
                        onChange={(e) => setSandboxVpa(e.target.value)}
                        placeholder="shopper@okaxis"
                      />
                      <Select
                        label="Simulation Outcome"
                        value={simulateOutcome}
                        onChange={(e) => setSimulateOutcome(e.target.value as SimulateOutcome)}
                        options={[
                          { label: 'Approve Payment (PAID)', value: 'SUCCESS' },
                          { label: 'Leave Pending (PENDING)', value: 'PENDING' },
                          { label: 'Simulate Decline (FAILED)', value: 'FAILURE' },
                        ]}
                      />
                    </div>
                  )}
                </div>

                <div
                  className={`rounded-2xl border p-4 transition ${
                    paymentMethod === 'CARD_SIMULATED'
                      ? 'border-shopzy-purple bg-shopzy-lavender/40 ring-1 ring-shopzy-purple'
                      : 'border-shopzy-border'
                  }`}
                >
                  <label className="flex cursor-pointer items-center gap-3">
                    <input
                      type="radio"
                      name="paymentMethod"
                      checked={paymentMethod === 'CARD_SIMULATED'}
                      onChange={() => setPaymentMethod('CARD_SIMULATED')}
                    />
                    <CreditCard className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
                    <div>
                      <p className="text-sm font-bold text-shopzy-ink">Card (Sandbox Simulation)</p>
                      <p className="text-xs text-shopzy-muted">
                        Tokenized sandbox test preset — no card numbers or CVV collected
                      </p>
                    </div>
                  </label>
                  {paymentMethod === 'CARD_SIMULATED' && (
                    <div className="mt-3 grid gap-3 border-t border-shopzy-border pt-3 sm:grid-cols-2">
                      <Select
                        label="Sandbox Card Preset"
                        value={cardLast4Label}
                        onChange={(e) => setCardLast4Label(e.target.value)}
                        options={[
                          { label: 'Sandbox Visa •••• 4242', value: '4242' },
                          { label: 'Sandbox Mastercard •••• 1111', value: '1111' },
                        ]}
                      />
                      <Select
                        label="Simulation Outcome"
                        value={simulateOutcome}
                        onChange={(e) => setSimulateOutcome(e.target.value as SimulateOutcome)}
                        options={[
                          { label: 'Approve Payment (PAID)', value: 'SUCCESS' },
                          { label: 'Leave Pending (PENDING)', value: 'PENDING' },
                          { label: 'Simulate Decline (FAILED)', value: 'FAILURE' },
                        ]}
                      />
                    </div>
                  )}
                </div>
                  </>
                )}
              </div>

              <div className="flex justify-between pt-2">
                <Button type="button" variant="outline" onClick={() => setStep(2)}>
                  Back
                </Button>
                <Button type="button" onClick={() => setStep(4)}>
                  Review Order
                </Button>
              </div>
            </section>
          )}

          {/* STEP 4: REVIEW & PLACE ORDER */}
          {step === 4 && (
            <section className="space-y-5 rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
              <div className="flex items-center gap-2.5">
                <ShieldCheck className="h-5 w-5 text-shopzy-purple" aria-hidden="true" />
                <h1 className="text-lg font-extrabold text-shopzy-ink">4. Review &amp; Place Order</h1>
              </div>

              <div className="grid gap-4 sm:grid-cols-2">
                <div className="rounded-2xl border border-shopzy-border bg-shopzy-bg p-4 text-xs">
                  <div className="flex items-center justify-between">
                    <span className="font-bold uppercase text-shopzy-muted">Deliver To</span>
                    <button
                      type="button"
                      onClick={() => setStep(1)}
                      className="font-bold text-shopzy-purple hover:underline"
                    >
                      Change
                    </button>
                  </div>
                  {selectedAddress && (
                    <div className="mt-2 space-y-0.5 text-shopzy-ink">
                      <p className="font-extrabold">{selectedAddress.fullName}</p>
                      <p className="text-shopzy-muted">{selectedAddress.addressLine1}</p>
                      <p className="text-shopzy-muted">
                        {selectedAddress.city}, {selectedAddress.state} – {selectedAddress.postalCode}
                      </p>
                      <p className="font-semibold">Mobile: {selectedAddress.phone}</p>
                    </div>
                  )}
                </div>

                <div className="rounded-2xl border border-shopzy-border bg-shopzy-bg p-4 text-xs">
                  <div className="flex items-center justify-between">
                    <span className="font-bold uppercase text-shopzy-muted">Delivery &amp; Payment</span>
                    <button
                      type="button"
                      onClick={() => setStep(3)}
                      className="font-bold text-shopzy-purple hover:underline"
                    >
                      Change
                    </button>
                  </div>
                  <div className="mt-2 space-y-1 text-shopzy-ink">
                    <p>
                      <strong>Delivery:</strong> {deliveryOption}
                    </p>
                    <p>
                      <strong>Payment:</strong>{' '}
                      {paymentMethod === 'COD'
                        ? 'Cash on Delivery'
                        : paymentMethod === 'UPI_SIMULATED'
                        ? `UPI Sandbox (${simulateOutcome})`
                        : `Card Sandbox •••• ${cardLast4Label} (${simulateOutcome})`}
                    </p>
                  </div>
                </div>
              </div>

              <div className="space-y-2.5">
                <h2 className="text-xs font-bold uppercase tracking-wider text-shopzy-muted">
                  Items in Your Order ({cartItems.length})
                </h2>
                {cartItems.map((item) => (
                  <div
                    key={item.id}
                    className="flex items-center justify-between gap-3 rounded-2xl border border-shopzy-border p-3"
                  >
                    <div className="flex items-center gap-3">
                      <ProductImage
                        src={item.primaryImageUrl}
                        alt={item.productName}
                        className="h-14 w-14 shrink-0 rounded-xl"
                      />
                      <div>
                        <p className="text-sm font-bold text-shopzy-ink">{item.productName}</p>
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

              <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
                <Button type="button" variant="outline" onClick={() => setStep(3)}>
                  Back
                </Button>
                <Button
                  type="button"
                  size="lg"
                  disabled={placeOrderMutation.isPending || !summary?.readyForCheckout}
                  onClick={handlePlaceOrder}
                >
                  <CheckCircle2 className="h-4 w-4" aria-hidden="true" />
                  <span>
                    {placeOrderMutation.isPending
                      ? 'Placing Order...'
                      : `Place Order (${formatInr(Number(summary?.grandTotal ?? 0))})`}
                  </span>
                </Button>
              </div>
            </section>
          )}
        </div>

        {/* PERSISTENT SERVER-CALCULATED ORDER SUMMARY */}
        <aside className="h-fit space-y-4 rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card lg:col-span-4">
          <h2 className="text-lg font-extrabold text-shopzy-ink">Order Summary</h2>

          {summaryQuery.isLoading ? (
            <p className="text-xs text-shopzy-muted">Calculating server totals...</p>
          ) : summary ? (
            <>
              <div className="space-y-2 border-y border-shopzy-border py-3 text-sm">
                <div className="flex justify-between text-shopzy-muted">
                  <span>MRP Total ({summary.totalItemsCount} items)</span>
                  <span className="font-semibold text-shopzy-ink">
                    {formatInr(Number(summary.mrpTotal))}
                  </span>
                </div>
                {Number(summary.productSavings) > 0 && (
                  <div className="flex justify-between text-emerald-700">
                    <span>Product Savings</span>
                    <span className="font-semibold">−{formatInr(Number(summary.productSavings))}</span>
                  </div>
                )}
                <div className="flex justify-between text-shopzy-muted">
                  <span>Subtotal</span>
                  <span className="font-semibold text-shopzy-ink">
                    {formatInr(Number(summary.subtotal))}
                  </span>
                </div>
                {Number(summary.couponDiscount) > 0 && (
                  <div className="flex justify-between text-emerald-700">
                    <span>Coupon ({summary.appliedCouponCode})</span>
                    <span className="font-semibold">−{formatInr(Number(summary.couponDiscount))}</span>
                  </div>
                )}
                <div className="flex justify-between text-shopzy-muted">
                  <span>Shipping ({summary.deliveryOption})</span>
                  <span className="font-semibold text-shopzy-ink">
                    {Number(summary.shippingFee) === 0 ? 'Free' : formatInr(Number(summary.shippingFee))}
                  </span>
                </div>
                <div className="flex justify-between text-shopzy-muted">
                  <span>GST ({Number(summary.taxRatePercent)}%)</span>
                  <span className="font-semibold text-shopzy-ink">
                    {formatInr(Number(summary.taxAmount))}
                  </span>
                </div>
              </div>

              <div className="flex justify-between text-base font-extrabold text-shopzy-ink">
                <span>Grand Total</span>
                <span>{formatInr(Number(summary.grandTotal))}</span>
              </div>

              {summary.couponNotice && (
                <p className="rounded-xl bg-amber-50 p-2.5 text-xs text-amber-900">
                  {summary.couponNotice}
                </p>
              )}
            </>
          ) : null}
        </aside>
      </div>
    </div>
  );
}
