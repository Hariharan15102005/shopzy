import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { ArrowRight, MapPin, Shield, UserCheck } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { fetchMyAddresses, fetchMyProfile } from '../../services/accountService';
import { AccountLayout } from './AccountLayout';
import { LoadingState } from '../../components/common/LoadingState';

export function AccountDashboardPage() {
  const { user } = useAuth();

  const profileQuery = useQuery({
    queryKey: ['account', 'profile'],
    queryFn: fetchMyProfile,
  });

  const addressesQuery = useQuery({
    queryKey: ['account', 'addresses'],
    queryFn: fetchMyAddresses,
  });

  const profile = profileQuery.data ?? user;
  const addresses = addressesQuery.data ?? [];
  const defaultAddress = addresses.find((a) => a.isDefault) ?? addresses[0] ?? null;

  return (
    <AccountLayout
      title={`Welcome back, ${profile?.fullName || 'Shopper'}`}
      subtitle="Manage your personal details, saved delivery addresses, and account security."
      breadcrumbLabel="My Account"
    >
      {profileQuery.isLoading ? (
        <LoadingState message="Loading your account overview..." />
      ) : (
        <div className="grid gap-5 md:grid-cols-2">
          <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-shopzy-lavender text-shopzy-purple">
                  <UserCheck className="h-5 w-5" aria-hidden="true" />
                </div>
                <h2 className="text-base font-extrabold text-shopzy-ink">Personal Information</h2>
              </div>
              <Link
                to="/account/profile"
                className="inline-flex items-center gap-1 text-xs font-bold text-shopzy-purple hover:underline"
              >
                <span>Edit</span>
                <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
              </Link>
            </div>

            <dl className="mt-4 space-y-2 text-xs">
              <div className="flex justify-between gap-2 border-b border-shopzy-border pb-2">
                <dt className="text-shopzy-muted">Full Name</dt>
                <dd className="font-semibold text-shopzy-ink">{profile?.fullName}</dd>
              </div>
              <div className="flex justify-between gap-2 border-b border-shopzy-border pb-2">
                <dt className="text-shopzy-muted">Email</dt>
                <dd className="font-semibold text-shopzy-ink">{profile?.email}</dd>
              </div>
              <div className="flex justify-between gap-2">
                <dt className="text-shopzy-muted">Phone</dt>
                <dd className="font-semibold text-shopzy-ink">{profile?.phone}</dd>
              </div>
            </dl>
          </div>

          <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-shopzy-lavender text-shopzy-purple">
                  <MapPin className="h-5 w-5" aria-hidden="true" />
                </div>
                <h2 className="text-base font-extrabold text-shopzy-ink">Default Delivery Address</h2>
              </div>
              <Link
                to="/account/addresses"
                className="inline-flex items-center gap-1 text-xs font-bold text-shopzy-purple hover:underline"
              >
                <span>Manage ({addresses.length})</span>
                <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
              </Link>
            </div>

            {defaultAddress ? (
              <div className="mt-4 space-y-1 text-xs text-shopzy-ink">
                <p className="font-bold">
                  {defaultAddress.fullName}{' '}
                  <span className="ml-1 rounded-full bg-shopzy-lavender px-2 py-0.5 text-[10px] font-bold text-shopzy-purple">
                    {defaultAddress.addressType}
                  </span>
                </p>
                <p className="text-shopzy-muted">
                  {defaultAddress.addressLine1}
                  {defaultAddress.addressLine2 ? `, ${defaultAddress.addressLine2}` : ''}
                </p>
                <p className="text-shopzy-muted">
                  {defaultAddress.city}, {defaultAddress.state} – {defaultAddress.postalCode}
                </p>
                <p className="font-medium text-shopzy-ink">Phone: {defaultAddress.phone}</p>
              </div>
            ) : (
              <div className="mt-4 space-y-2 text-xs text-shopzy-muted">
                <p>No delivery addresses saved yet.</p>
                <Link
                  to="/account/addresses"
                  className="inline-flex rounded-xl bg-shopzy-lavender px-3 py-1.5 font-bold text-shopzy-purple hover:bg-shopzy-lilac/30"
                >
                  Add Delivery Address
                </Link>
              </div>
            )}
          </div>

          <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card md:col-span-2">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-2.5">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-shopzy-lavender text-shopzy-purple">
                  <Shield className="h-5 w-5" aria-hidden="true" />
                </div>
                <div>
                  <h2 className="text-base font-extrabold text-shopzy-ink">Security &amp; Active Sessions</h2>
                  <p className="text-xs text-shopzy-muted">
                    Update your password or revoke active refresh sessions across devices.
                  </p>
                </div>
              </div>
              <Link
                to="/account/security"
                className="rounded-xl bg-shopzy-purple px-4 py-2 text-xs font-bold text-white transition hover:bg-shopzy-lilac"
              >
                Open Security Settings
              </Link>
            </div>
          </div>
        </div>
      )}
    </AccountLayout>
  );
}
