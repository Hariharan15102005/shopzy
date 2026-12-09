import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { CheckCircle2, Edit3, MapPin, Plus, Trash2 } from 'lucide-react';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { Select } from '../../components/common/Select';
import { LoadingState } from '../../components/common/LoadingState';
import {
  createAddress,
  deleteAddress,
  fetchMyAddresses,
  setDefaultAddress,
  updateAddress,
} from '../../services/accountService';
import type { Address, AddressRequest } from '../../types/auth';
import { parseApiError } from '../../utils/error';
import { AccountLayout } from './AccountLayout';

const addressSchema = z.object({
  fullName: z.string().trim().min(2, 'Recipient name is required').max(120),
  phone: z.string().trim().regex(/^[6-9][0-9]{9}$/, 'Enter a valid 10-digit Indian mobile number'),
  addressLine1: z.string().trim().min(5, 'Address line 1 must be at least 5 characters').max(255),
  addressLine2: z.string().trim().max(255).optional().or(z.literal('')),
  landmark: z.string().trim().max(150).optional().or(z.literal('')),
  city: z.string().trim().min(2, 'City is required').max(100),
  state: z.string().trim().min(2, 'State is required').max(100),
  postalCode: z.string().trim().regex(/^[1-9][0-9]{5}$/, 'Enter a valid 6-digit Indian PIN code'),
  addressType: z.enum(['HOME', 'WORK', 'OTHER']),
  isDefault: z.boolean().optional(),
});

type AddressFormValues = z.infer<typeof addressSchema>;

const EMPTY_FORM: AddressFormValues = {
  fullName: '',
  phone: '',
  addressLine1: '',
  addressLine2: '',
  landmark: '',
  city: '',
  state: '',
  postalCode: '',
  addressType: 'HOME',
  isDefault: false,
};

export function AddressManagementPage() {
  const queryClient = useQueryClient();
  const [formOpen, setFormOpen] = useState(false);
  const [editingAddress, setEditingAddress] = useState<Address | null>(null);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [errorBanner, setErrorBanner] = useState<string | null>(null);

  const addressesQuery = useQuery({
    queryKey: ['account', 'addresses'],
    queryFn: fetchMyAddresses,
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<AddressFormValues>({
    resolver: zodResolver(addressSchema),
    defaultValues: EMPTY_FORM,
  });

  const invalidateAddresses = () => {
    queryClient.invalidateQueries({ queryKey: ['account', 'addresses'] });
  };

  const saveMutation = useMutation({
    mutationFn: (payload: { id?: number; data: AddressRequest }) =>
      payload.id ? updateAddress(payload.id, payload.data) : createAddress(payload.data),
    onSuccess: (_, variables) => {
      invalidateAddresses();
      setFormOpen(false);
      setEditingAddress(null);
      reset(EMPTY_FORM);
      setErrorBanner(null);
      setFeedback(variables.id ? 'Address updated successfully.' : 'New delivery address added.');
    },
    onError: (err) => {
      setErrorBanner(parseApiError(err, 'Could not save address.').message);
    },
  });

  const defaultMutation = useMutation({
    mutationFn: setDefaultAddress,
    onSuccess: () => {
      invalidateAddresses();
      setErrorBanner(null);
      setFeedback('Default delivery address updated.');
    },
    onError: (err) => {
      setErrorBanner(parseApiError(err, 'Could not update default address.').message);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: deleteAddress,
    onSuccess: () => {
      invalidateAddresses();
      setErrorBanner(null);
      setFeedback('Address deleted successfully.');
    },
    onError: (err) => {
      setErrorBanner(parseApiError(err, 'Could not delete address.').message);
    },
  });

  const openCreateForm = () => {
    setEditingAddress(null);
    reset(EMPTY_FORM);
    setFormOpen(true);
    setErrorBanner(null);
  };

  const openEditForm = (address: Address) => {
    setEditingAddress(address);
    reset({
      fullName: address.fullName,
      phone: address.phone,
      addressLine1: address.addressLine1,
      addressLine2: address.addressLine2 || '',
      landmark: address.landmark || '',
      city: address.city,
      state: address.state,
      postalCode: address.postalCode,
      addressType: address.addressType,
      isDefault: address.isDefault,
    });
    setFormOpen(true);
    setErrorBanner(null);
  };

  const onSubmit = (values: AddressFormValues) => {
    saveMutation.mutate({
      id: editingAddress?.id,
      data: {
        ...values,
        addressLine2: values.addressLine2 || undefined,
        landmark: values.landmark || undefined,
      },
    });
  };

  const addresses = addressesQuery.data ?? [];

  return (
    <AccountLayout
      title="Saved Delivery Addresses"
      subtitle="Add, edit, and manage your shipping addresses across India."
      breadcrumbLabel="Saved Addresses"
    >
      <div className="space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <p className="text-xs font-semibold text-shopzy-muted">
            {addresses.length} saved {addresses.length === 1 ? 'address' : 'addresses'}
          </p>
          <Button type="button" size="sm" onClick={openCreateForm}>
            <Plus className="h-4 w-4" aria-hidden="true" />
            <span>Add New Address</span>
          </Button>
        </div>

        {feedback && (
          <div
            role="status"
            className="rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-xs font-medium text-emerald-800"
          >
            {feedback}
          </div>
        )}

        {errorBanner && (
          <div
            role="alert"
            className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-xs font-medium text-rose-700"
          >
            {errorBanner}
          </div>
        )}

        {formOpen && (
          <form
            onSubmit={handleSubmit(onSubmit)}
            className="space-y-4 rounded-3xl border border-shopzy-lilac bg-shopzy-white p-6 shadow-card"
            noValidate
          >
            <div className="flex items-center justify-between">
              <h2 className="text-base font-extrabold text-shopzy-ink">
                {editingAddress ? 'Edit Delivery Address' : 'Add New Delivery Address'}
              </h2>
              <button
                type="button"
                onClick={() => {
                  setFormOpen(false);
                  setEditingAddress(null);
                }}
                className="text-xs font-semibold text-shopzy-muted hover:text-shopzy-ink"
              >
                Cancel
              </button>
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <Input
                label="Recipient Full Name"
                placeholder="Aarav Mehta"
                error={errors.fullName?.message}
                {...register('fullName')}
              />
              <Input
                label="Mobile Number"
                type="tel"
                placeholder="9876543210"
                error={errors.phone?.message}
                {...register('phone')}
              />
            </div>

            <Input
              label="Address Line 1 (Flat / House / Street)"
              placeholder="Flat 402, Lotus Residency, MG Road"
              error={errors.addressLine1?.message}
              {...register('addressLine1')}
            />

            <div className="grid gap-4 sm:grid-cols-2">
              <Input
                label="Address Line 2 (Optional)"
                placeholder="Indiranagar"
                error={errors.addressLine2?.message}
                {...register('addressLine2')}
              />
              <Input
                label="Landmark (Optional)"
                placeholder="Near Metro Station"
                error={errors.landmark?.message}
                {...register('landmark')}
              />
            </div>

            <div className="grid gap-4 sm:grid-cols-3">
              <Input
                label="City"
                placeholder="Bengaluru"
                error={errors.city?.message}
                {...register('city')}
              />
              <Input
                label="State"
                placeholder="Karnataka"
                error={errors.state?.message}
                {...register('state')}
              />
              <Input
                label="PIN Code"
                placeholder="560038"
                error={errors.postalCode?.message}
                {...register('postalCode')}
              />
            </div>

            <div className="grid gap-4 sm:grid-cols-2 sm:items-end">
              <Select
                label="Address Type"
                options={[
                  { label: 'Home', value: 'HOME' },
                  { label: 'Work', value: 'WORK' },
                  { label: 'Other', value: 'OTHER' },
                ]}
                error={errors.addressType?.message}
                {...register('addressType')}
              />

              <label className="flex items-center gap-2.5 rounded-xl border border-shopzy-border px-3.5 py-2.5 text-xs font-semibold text-shopzy-ink">
                <input
                  type="checkbox"
                  className="h-4 w-4 rounded border-shopzy-border text-shopzy-purple focus:ring-shopzy-purple"
                  {...register('isDefault')}
                />
                <span>Make this my default delivery address</span>
              </label>
            </div>

            <div className="flex flex-wrap gap-3 pt-2">
              <Button type="submit" disabled={saveMutation.isPending}>
                {saveMutation.isPending
                  ? 'Saving Address...'
                  : editingAddress
                  ? 'Update Address'
                  : 'Save Address'}
              </Button>
              <Button
                type="button"
                variant="outline"
                onClick={() => {
                  setFormOpen(false);
                  setEditingAddress(null);
                }}
              >
                Cancel
              </Button>
            </div>
          </form>
        )}

        {addressesQuery.isLoading ? (
          <LoadingState message="Loading saved delivery addresses..." />
        ) : addresses.length === 0 ? (
          <div className="rounded-3xl border border-dashed border-shopzy-border bg-shopzy-white p-8 text-center">
            <MapPin className="mx-auto h-8 w-8 text-shopzy-purple" aria-hidden="true" />
            <h2 className="mt-3 text-base font-extrabold text-shopzy-ink">No addresses saved yet</h2>
            <p className="mt-1 text-xs text-shopzy-muted">
              Add a home or work delivery address to speed up your future checkout.
            </p>
          </div>
        ) : (
          <div className="grid gap-4 md:grid-cols-2">
            {addresses.map((address) => (
              <div
                key={address.id}
                className={`flex flex-col justify-between rounded-3xl border bg-shopzy-white p-5 shadow-card ${
                  address.isDefault ? 'border-shopzy-purple ring-1 ring-shopzy-lavender' : 'border-shopzy-border'
                }`}
              >
                <div>
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <span className="rounded-full bg-shopzy-bg px-2.5 py-0.5 text-[10px] font-bold uppercase text-shopzy-ink">
                      {address.addressType}
                    </span>
                    {address.isDefault && (
                      <span className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-2.5 py-0.5 text-[10px] font-bold text-shopzy-purple">
                        <CheckCircle2 className="h-3 w-3" aria-hidden="true" />
                        <span>Default</span>
                      </span>
                    )}
                  </div>

                  <p className="mt-3 text-sm font-extrabold text-shopzy-ink">{address.fullName}</p>
                  <p className="mt-1 text-xs text-shopzy-muted">
                    {address.addressLine1}
                    {address.addressLine2 ? `, ${address.addressLine2}` : ''}
                  </p>
                  {address.landmark && (
                    <p className="text-xs text-shopzy-muted">Landmark: {address.landmark}</p>
                  )}
                  <p className="text-xs text-shopzy-muted">
                    {address.city}, {address.state} – {address.postalCode}
                  </p>
                  <p className="mt-2 text-xs font-semibold text-shopzy-ink">Mobile: {address.phone}</p>
                </div>

                <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-shopzy-border pt-3">
                  <Button
                    type="button"
                    size="sm"
                    variant="outline"
                    onClick={() => openEditForm(address)}
                  >
                    <Edit3 className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Edit</span>
                  </Button>

                  {!address.isDefault && (
                    <Button
                      type="button"
                      size="sm"
                      variant="secondary"
                      disabled={defaultMutation.isPending}
                      onClick={() => defaultMutation.mutate(address.id)}
                    >
                      Set Default
                    </Button>
                  )}

                  <Button
                    type="button"
                    size="sm"
                    variant="ghost"
                    disabled={deleteMutation.isPending}
                    onClick={() => deleteMutation.mutate(address.id)}
                    className="ml-auto text-rose-600 hover:bg-rose-50"
                  >
                    <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Delete</span>
                  </Button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </AccountLayout>
  );
}
