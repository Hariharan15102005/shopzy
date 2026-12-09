import { useState, type FormEvent } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { BadgePercent, Megaphone, Plus, RefreshCw, RotateCcw } from 'lucide-react';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { LoadingState } from '../../components/common/LoadingState';
import { Select } from '../../components/common/Select';
import {
  createAdminCoupon,
  createAdminPromotion,
  fetchAdminCategories,
  fetchAdminCoupons,
  fetchAdminPromotions,
  fetchAdminRefunds,
  fetchAdminReturns,
  issueAdminRefund,
  processAdminReturn,
  toggleAdminCoupon,
  toggleAdminPromotion,
} from '../../services/adminService';
import { formatInr } from '../../utils/currency';
import { parseApiError } from '../../utils/error';
import { AdminLayout } from './AdminLayout';

export function AdminCouponsPage() {
  const queryClient = useQueryClient();
  const [formOpen, setFormOpen] = useState(false);
  const [search, setSearch] = useState('');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const [code, setCode] = useState('');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [discountType, setDiscountType] = useState<'PERCENTAGE' | 'FIXED'>('PERCENTAGE');
  const [discountValue, setDiscountValue] = useState('15');
  const [minPurchaseAmount, setMinPurchaseAmount] = useState('500');
  const [maxDiscountAmount, setMaxDiscountAmount] = useState('1500');
  const [firstOrderOnly, setFirstOrderOnly] = useState(false);
  const [restrictedCategorySlug, setRestrictedCategorySlug] = useState('');

  const couponsQuery = useQuery({
    queryKey: ['admin', 'coupons'],
    queryFn: fetchAdminCoupons,
  });

  const categoriesQuery = useQuery({
    queryKey: ['admin', 'categories'],
    queryFn: fetchAdminCategories,
  });

  const createMutation = useMutation({
    mutationFn: (payload: Record<string, unknown>) => createAdminCoupon(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'coupons'] });
      setFormOpen(false);
      setCode('');
      setTitle('');
      setDescription('');
      setErrorMsg(null);
    },
    onError: (err) => setErrorMsg(parseApiError(err, 'Could not create coupon.').message),
  });

  const toggleMutation = useMutation({
    mutationFn: (id: number) => toggleAdminCoupon(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['admin', 'coupons'] }),
  });

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    createMutation.mutate({
      code: code.trim().toUpperCase(),
      title: title.trim(),
      description: description.trim() || undefined,
      discountType,
      discountValue: Number(discountValue),
      minPurchaseAmount: minPurchaseAmount ? Number(minPurchaseAmount) : 0,
      maxDiscountAmount: maxDiscountAmount ? Number(maxDiscountAmount) : undefined,
      firstOrderOnly,
      restrictedCategorySlug: restrictedCategorySlug || undefined,
      active: true,
    });
  };

  const filtered = (couponsQuery.data ?? []).filter((c) => {
    if (!search.trim()) return true;
    const term = search.toLowerCase();
    return c.code.toLowerCase().includes(term) || c.title.toLowerCase().includes(term);
  });

  return (
    <AdminLayout
      title="Coupons"
      subtitle="Create percentage or fixed coupons with minimum order, cap, and category rules."
      actions={
        <Button size="sm" onClick={() => setFormOpen((v) => !v)}>
          <Plus className="h-4 w-4" aria-hidden="true" />
          New Coupon
        </Button>
      }
    >
      {formOpen && (
        <form
          onSubmit={handleSubmit}
          className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card"
        >
          <h2 className="text-base font-extrabold text-shopzy-ink">Create Coupon</h2>
          {errorMsg && (
            <p className="mt-2 rounded-xl bg-rose-50 px-3 py-2 text-xs font-semibold text-rose-700">
              {errorMsg}
            </p>
          )}
          <div className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            <Input
              label="Coupon Code"
              value={code}
              onChange={(e) => setCode(e.target.value)}
              placeholder="FESTIVE15"
              required
            />
            <Input
              label="Title"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Festive 15% Off"
              required
            />
            <Select
              label="Discount Type"
              value={discountType}
              onChange={(e) => setDiscountType(e.target.value as 'PERCENTAGE' | 'FIXED')}
              options={[
                { label: 'PERCENTAGE (%)', value: 'PERCENTAGE' },
                { label: 'FIXED (INR)', value: 'FIXED' },
              ]}
            />
            <Input
              label="Discount Value"
              type="number"
              min="0.01"
              step="0.01"
              value={discountValue}
              onChange={(e) => setDiscountValue(e.target.value)}
              required
            />
            <Input
              label="Min Purchase (INR)"
              type="number"
              min="0"
              value={minPurchaseAmount}
              onChange={(e) => setMinPurchaseAmount(e.target.value)}
            />
            <Input
              label="Max Discount (INR)"
              type="number"
              min="1"
              value={maxDiscountAmount}
              onChange={(e) => setMaxDiscountAmount(e.target.value)}
            />
            <Select
              label="Restrict to Category"
              value={restrictedCategorySlug}
              onChange={(e) => setRestrictedCategorySlug(e.target.value)}
              options={[
                { label: 'All categories', value: '' },
                ...(categoriesQuery.data ?? []).map((cat) => ({ label: cat.name, value: cat.slug })),
              ]}
            />
            <Input
              label="Description"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Optional description"
            />
            <label className="flex items-center gap-2 self-end pb-2 text-xs font-semibold text-shopzy-ink">
              <input
                type="checkbox"
                checked={firstOrderOnly}
                onChange={(e) => setFirstOrderOnly(e.target.checked)}
                className="h-4 w-4 rounded border-shopzy-border accent-shopzy-purple"
              />
              First order eligible only
            </label>
          </div>
          <div className="mt-4 flex gap-2">
            <Button type="submit" disabled={createMutation.isPending}>
              Save Coupon
            </Button>
            <Button type="button" variant="secondary" onClick={() => setFormOpen(false)}>
              Cancel
            </Button>
          </div>
        </form>
      )}

      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
        <div className="mb-4 max-w-sm">
          <Input
            label="Search coupons"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Code or title..."
          />
        </div>
        {couponsQuery.isLoading ? (
          <LoadingState message="Loading coupons..." />
        ) : filtered.length === 0 ? (
          <p className="text-xs text-shopzy-muted">No coupons match your filter.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-shopzy-border text-shopzy-muted">
                  <th className="py-2 pr-3">Code</th>
                  <th className="py-2 pr-3">Title</th>
                  <th className="py-2 pr-3">Discount</th>
                  <th className="py-2 pr-3">Min Order</th>
                  <th className="py-2 pr-3">Eligibility</th>
                  <th className="py-2 pr-3">Status</th>
                  <th className="py-2 text-right">Action</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((coupon) => (
                  <tr key={coupon.id} className="border-b border-shopzy-border/60">
                    <td className="py-2.5 pr-3 font-mono font-bold text-shopzy-purple">
                      <span className="inline-flex items-center gap-1">
                        <BadgePercent className="h-3.5 w-3.5" aria-hidden="true" />
                        {coupon.code}
                      </span>
                    </td>
                    <td className="py-2.5 pr-3 font-semibold text-shopzy-ink">{coupon.title}</td>
                    <td className="py-2.5 pr-3 font-bold">
                      {coupon.discountType === 'PERCENTAGE'
                        ? `${coupon.discountValue}%`
                        : formatInr(Number(coupon.discountValue))}
                      {coupon.maxDiscountAmount && (
                        <span className="ml-1 text-[11px] font-normal text-shopzy-muted">
                          (cap {formatInr(Number(coupon.maxDiscountAmount))})
                        </span>
                      )}
                    </td>
                    <td className="py-2.5 pr-3">{formatInr(Number(coupon.minPurchaseAmount))}</td>
                    <td className="py-2.5 pr-3 text-shopzy-muted">
                      {coupon.firstOrderOnly ? 'First order' : 'All customers'}
                      {coupon.restrictedCategoryName ? ` · ${coupon.restrictedCategoryName}` : ''}
                    </td>
                    <td className="py-2.5 pr-3">
                      <span
                        className={`rounded-full px-2 py-0.5 text-[11px] font-bold ${
                          coupon.active
                            ? 'bg-emerald-50 text-emerald-700'
                            : 'bg-slate-100 text-slate-600'
                        }`}
                      >
                        {coupon.active ? 'Active' : 'Paused'}
                      </span>
                    </td>
                    <td className="py-2.5 text-right">
                      <Button
                        size="sm"
                        variant="secondary"
                        onClick={() => toggleMutation.mutate(coupon.id)}
                        disabled={toggleMutation.isPending}
                      >
                        {coupon.active ? 'Disable' : 'Enable'}
                      </Button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </AdminLayout>
  );
}

export function AdminPromotionsPage() {
  const queryClient = useQueryClient();
  const [formOpen, setFormOpen] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const [name, setName] = useState('');
  const [code, setCode] = useState('');
  const [bannerTitle, setBannerTitle] = useState('');
  const [description, setDescription] = useState('');
  const [discountPercent, setDiscountPercent] = useState('20');
  const [targetCategoryId, setTargetCategoryId] = useState('');

  const promosQuery = useQuery({
    queryKey: ['admin', 'promotions'],
    queryFn: fetchAdminPromotions,
  });

  const categoriesQuery = useQuery({
    queryKey: ['admin', 'categories'],
    queryFn: fetchAdminCategories,
  });

  const createMutation = useMutation({
    mutationFn: (payload: Record<string, unknown>) => createAdminPromotion(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'promotions'] });
      setFormOpen(false);
      setName('');
      setCode('');
      setBannerTitle('');
      setDescription('');
      setErrorMsg(null);
    },
    onError: (err) => setErrorMsg(parseApiError(err, 'Could not create promotion.').message),
  });

  const toggleMutation = useMutation({
    mutationFn: (id: number) => toggleAdminPromotion(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['admin', 'promotions'] }),
  });

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    createMutation.mutate({
      name: name.trim(),
      code: code.trim().toUpperCase(),
      bannerTitle: bannerTitle.trim(),
      description: description.trim() || undefined,
      discountPercent: Number(discountPercent),
      targetCategoryId: targetCategoryId ? Number(targetCategoryId) : undefined,
      active: true,
    });
  };

  return (
    <AdminLayout
      title="Promotions"
      subtitle="Manage storefront seasonal campaigns, flash sale banners, and category offers."
      actions={
        <Button size="sm" onClick={() => setFormOpen((v) => !v)}>
          <Plus className="h-4 w-4" aria-hidden="true" />
          New Promotion
        </Button>
      }
    >
      {formOpen && (
        <form
          onSubmit={handleSubmit}
          className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card"
        >
          <h2 className="text-base font-extrabold text-shopzy-ink">Create Promotion Campaign</h2>
          {errorMsg && (
            <p className="mt-2 rounded-xl bg-rose-50 px-3 py-2 text-xs font-semibold text-rose-700">
              {errorMsg}
            </p>
          )}
          <div className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            <Input
              label="Campaign Name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Monsoon Electronics Fest"
              required
            />
            <Input
              label="Promo Code"
              value={code}
              onChange={(e) => setCode(e.target.value)}
              placeholder="MONSOON20"
              required
            />
            <Input
              label="Discount (%)"
              type="number"
              min="1"
              max="90"
              value={discountPercent}
              onChange={(e) => setDiscountPercent(e.target.value)}
              required
            />
            <Input
              label="Banner Headline"
              value={bannerTitle}
              onChange={(e) => setBannerTitle(e.target.value)}
              placeholder="Up to 20% off Audio & Tech"
              required
            />
            <Select
              label="Target Category"
              value={targetCategoryId}
              onChange={(e) => setTargetCategoryId(e.target.value)}
              options={[
                { label: 'Storewide', value: '' },
                ...(categoriesQuery.data ?? []).map((cat) => ({
                  label: cat.name,
                  value: String(cat.id),
                })),
              ]}
            />
            <Input
              label="Description"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Campaign notes"
            />
          </div>
          <div className="mt-4 flex gap-2">
            <Button type="submit" disabled={createMutation.isPending}>
              Launch Campaign
            </Button>
            <Button type="button" variant="secondary" onClick={() => setFormOpen(false)}>
              Cancel
            </Button>
          </div>
        </form>
      )}

      {promosQuery.isLoading ? (
        <LoadingState message="Loading promotions..." />
      ) : (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {(promosQuery.data ?? []).map((promo) => (
            <div
              key={promo.id}
              className="flex flex-col justify-between rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card"
            >
              <div>
                <div className="flex items-start justify-between gap-2">
                  <span className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-2.5 py-1 font-mono text-[11px] font-bold text-shopzy-purple">
                    <Megaphone className="h-3.5 w-3.5" aria-hidden="true" />
                    {promo.code}
                  </span>
                  <span
                    className={`rounded-full px-2 py-0.5 text-[11px] font-bold ${
                      promo.active ? 'bg-emerald-50 text-emerald-700' : 'bg-slate-100 text-slate-600'
                    }`}
                  >
                    {promo.active ? 'Active' : 'Paused'}
                  </span>
                </div>
                <h3 className="mt-3 text-base font-extrabold text-shopzy-ink">{promo.name}</h3>
                <p className="mt-1 text-xs font-semibold text-shopzy-purple">{promo.bannerTitle}</p>
                {promo.description && (
                  <p className="mt-2 text-xs text-shopzy-muted">{promo.description}</p>
                )}
              </div>
              <div className="mt-4 flex items-center justify-between border-t border-shopzy-border pt-3 text-xs">
                <div>
                  <span className="font-bold text-shopzy-ink">{promo.discountPercent}% Off</span>
                  <span className="ml-2 text-shopzy-muted">
                    {promo.targetCategoryName ?? 'All categories'}
                  </span>
                </div>
                <Button
                  size="sm"
                  variant="secondary"
                  onClick={() => toggleMutation.mutate(promo.id)}
                >
                  {promo.active ? 'Pause' : 'Activate'}
                </Button>
              </div>
            </div>
          ))}
        </div>
      )}
    </AdminLayout>
  );
}

export function AdminReturnsPage() {
  const queryClient = useQueryClient();
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [notes, setNotes] = useState('');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ['admin', 'returns', statusFilter, page],
    queryFn: () =>
      fetchAdminReturns({
        status: statusFilter || undefined,
        page,
        size: 12,
      }),
  });

  const processMutation = useMutation({
    mutationFn: ({ returnReference, status }: { returnReference: string; status: string }) =>
      processAdminReturn(returnReference, status, notes.trim() || undefined),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'returns'] });
      queryClient.invalidateQueries({ queryKey: ['admin', 'dashboard'] });
      setNotes('');
      setErrorMsg(null);
    },
    onError: (err) => setErrorMsg(parseApiError(err, 'Could not process return request.').message),
  });

  return (
    <AdminLayout
      title="Returns"
      subtitle="Approve, schedule pickup, complete restocking, or reject customer return requests."
    >
      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
        <div className="mb-4 grid gap-3 sm:grid-cols-2">
          <Select
            label="Filter by Status"
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              setPage(0);
            }}
            options={[
              { label: 'All returns', value: '' },
              { label: 'REQUESTED', value: 'REQUESTED' },
              { label: 'APPROVED', value: 'APPROVED' },
              { label: 'PICKED_UP', value: 'PICKED_UP' },
              { label: 'COMPLETED', value: 'COMPLETED' },
              { label: 'REJECTED', value: 'REJECTED' },
            ]}
          />
          <Input
            label="Processing Notes"
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
            placeholder="Optional inspection note applied on next action"
          />
        </div>

        {errorMsg && (
          <p className="mb-3 rounded-xl bg-rose-50 px-3 py-2 text-xs font-semibold text-rose-700">
            {errorMsg}
          </p>
        )}

        {query.isLoading ? (
          <LoadingState message="Loading return requests..." />
        ) : !query.data || query.data.content.length === 0 ? (
          <p className="text-xs text-shopzy-muted">No return requests found.</p>
        ) : (
          <div className="space-y-3">
            {query.data.content.map((ret) => (
              <div
                key={ret.id}
                className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-shopzy-border p-4 text-xs"
              >
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="inline-flex items-center gap-1 font-mono font-bold text-shopzy-purple">
                      <RotateCcw className="h-3.5 w-3.5" aria-hidden="true" />
                      {ret.returnReference}
                    </span>
                    <span className="rounded-full bg-shopzy-lavender px-2 py-0.5 text-[11px] font-bold text-shopzy-purple">
                      {ret.status}
                    </span>
                    <span className="font-mono text-shopzy-muted">Order {ret.orderReference}</span>
                  </div>
                  <p className="font-semibold text-shopzy-ink">
                    {ret.customerEmail} · Reason: {ret.reason}
                  </p>
                  {ret.comments && <p className="text-shopzy-muted">{ret.comments}</p>}
                </div>
                <div className="flex flex-wrap gap-1.5">
                  {ret.status === 'REQUESTED' && (
                    <>
                      <Button
                        size="sm"
                        onClick={() =>
                          processMutation.mutate({
                            returnReference: ret.returnReference,
                            status: 'APPROVED',
                          })
                        }
                      >
                        Approve
                      </Button>
                      <Button
                        size="sm"
                        variant="secondary"
                        onClick={() =>
                          processMutation.mutate({
                            returnReference: ret.returnReference,
                            status: 'REJECTED',
                          })
                        }
                      >
                        Reject
                      </Button>
                    </>
                  )}
                  {ret.status === 'APPROVED' && (
                    <Button
                      size="sm"
                      variant="secondary"
                      onClick={() =>
                        processMutation.mutate({
                          returnReference: ret.returnReference,
                          status: 'PICKED_UP',
                        })
                      }
                    >
                      Mark Picked Up
                    </Button>
                  )}
                  {(ret.status === 'APPROVED' || ret.status === 'PICKED_UP') && (
                    <Button
                      size="sm"
                      onClick={() =>
                        processMutation.mutate({
                          returnReference: ret.returnReference,
                          status: 'COMPLETED',
                        })
                      }
                    >
                      Complete & Restock
                    </Button>
                  )}
                </div>
              </div>
            ))}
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

export function AdminRefundsPage() {
  const queryClient = useQueryClient();
  const [page] = useState(0);
  const [orderReference, setOrderReference] = useState('');
  const [notes, setNotes] = useState('');
  const [feedback, setFeedback] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const query = useQuery({
    queryKey: ['admin', 'refunds', page],
    queryFn: () => fetchAdminRefunds(page, 12),
  });

  const issueMutation = useMutation({
    mutationFn: () => issueAdminRefund(orderReference.trim(), notes.trim() || undefined),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'refunds'] });
      queryClient.invalidateQueries({ queryKey: ['admin', 'orders'] });
      setFeedback(`Refund issued for ${orderReference.trim()}`);
      setOrderReference('');
      setNotes('');
      setErrorMsg(null);
    },
    onError: (err) => setErrorMsg(parseApiError(err, 'Could not issue refund.').message),
  });

  const handleIssue = (e: FormEvent) => {
    e.preventDefault();
    if (!orderReference.trim()) return;
    issueMutation.mutate();
  };

  return (
    <AdminLayout
      title="Refunds"
      subtitle="Review processed refunds and trigger refunds on eligible returned or cancelled orders."
    >
      <form
        onSubmit={handleIssue}
        className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card"
      >
        <h2 className="text-base font-extrabold text-shopzy-ink">Issue Refund by Order Reference</h2>
        {feedback && (
          <p className="mt-2 rounded-xl bg-emerald-50 px-3 py-2 text-xs font-semibold text-emerald-700">
            {feedback}
          </p>
        )}
        {errorMsg && (
          <p className="mt-2 rounded-xl bg-rose-50 px-3 py-2 text-xs font-semibold text-rose-700">
            {errorMsg}
          </p>
        )}
        <div className="mt-3 grid gap-3 sm:grid-cols-3">
          <Input
            label="Order Reference"
            value={orderReference}
            onChange={(e) => setOrderReference(e.target.value)}
            placeholder="ORD-20260401-..."
            required
          />
          <Input
            label="Refund Notes"
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
            placeholder="Reason / gateway note"
          />
          <div className="self-end">
            <Button type="submit" disabled={issueMutation.isPending}>
              <RefreshCw className="h-4 w-4" aria-hidden="true" />
              Issue Refund
            </Button>
          </div>
        </div>
      </form>

      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
        {query.isLoading ? (
          <LoadingState message="Loading refunds..." />
        ) : !query.data || query.data.content.length === 0 ? (
          <p className="text-xs text-shopzy-muted">No refunds have been recorded yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-shopzy-border text-shopzy-muted">
                  <th className="py-2 pr-3">Refund Ref</th>
                  <th className="py-2 pr-3">Order</th>
                  <th className="py-2 pr-3">Customer</th>
                  <th className="py-2 pr-3">Amount</th>
                  <th className="py-2 pr-3">Status</th>
                  <th className="py-2">Reason</th>
                </tr>
              </thead>
              <tbody>
                {query.data.content.map((rf) => (
                  <tr key={rf.id} className="border-b border-shopzy-border/60">
                    <td className="py-2.5 pr-3 font-mono font-bold text-shopzy-purple">
                      {rf.refundReference}
                    </td>
                    <td className="py-2.5 pr-3 font-mono">{rf.orderReference}</td>
                    <td className="py-2.5 pr-3">{rf.customerEmail}</td>
                    <td className="py-2.5 pr-3 font-bold">{formatInr(Number(rf.amount))}</td>
                    <td className="py-2.5 pr-3">
                      <span className="rounded-full bg-emerald-50 px-2 py-0.5 text-[11px] font-bold text-emerald-700">
                        {rf.status}
                      </span>
                    </td>
                    <td className="py-2.5 text-shopzy-muted">{rf.reason}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </AdminLayout>
  );
}
