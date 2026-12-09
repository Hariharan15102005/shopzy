import { useEffect, useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { useAuth } from '../../context/AuthContext';
import { updateMyProfile } from '../../services/accountService';
import { parseApiError } from '../../utils/error';
import { AccountLayout } from './AccountLayout';

const profileSchema = z.object({
  fullName: z
    .string()
    .trim()
    .min(2, 'Full name must be between 2 and 120 characters')
    .max(120, 'Full name must be between 2 and 120 characters'),
  phone: z
    .string()
    .trim()
    .regex(/^[6-9][0-9]{9}$/, 'Enter a valid 10-digit Indian mobile number'),
});

type ProfileFormValues = z.infer<typeof profileSchema>;

export function ProfileInfoPage() {
  const { user, setUserProfile } = useAuth();
  const queryClient = useQueryClient();
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isDirty },
  } = useForm<ProfileFormValues>({
    resolver: zodResolver(profileSchema),
    defaultValues: {
      fullName: user?.fullName || '',
      phone: user?.phone || '',
    },
  });

  useEffect(() => {
    if (user) {
      reset({ fullName: user.fullName, phone: user.phone });
    }
  }, [user, reset]);

  const mutation = useMutation({
    mutationFn: updateMyProfile,
    onSuccess: (updated) => {
      setUserProfile(updated);
      queryClient.setQueryData(['account', 'profile'], updated);
      reset({ fullName: updated.fullName, phone: updated.phone });
      setStatusMessage('Personal information updated successfully.');
      setErrorMessage(null);
    },
    onError: (err) => {
      setStatusMessage(null);
      setErrorMessage(parseApiError(err, 'Could not update profile.').message);
    },
  });

  const onSubmit = (values: ProfileFormValues) => {
    setStatusMessage(null);
    setErrorMessage(null);
    mutation.mutate(values);
  };

  return (
    <AccountLayout
      title="Personal Information"
      subtitle="Keep your contact name and mobile number up to date for deliveries."
      breadcrumbLabel="Personal Information"
    >
      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
        {statusMessage && (
          <div
            role="status"
            className="mb-4 rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-xs font-medium text-emerald-800"
          >
            {statusMessage}
          </div>
        )}

        {errorMessage && (
          <div
            role="alert"
            className="mb-4 rounded-xl border border-rose-200 bg-rose-50 p-3 text-xs font-medium text-rose-700"
          >
            {errorMessage}
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="max-w-lg space-y-4" noValidate>
          <Input
            label="Email Address"
            type="email"
            value={user?.email || ''}
            disabled
            helperText="Account email is your primary login identity and cannot be changed here."
          />

          <Input
            label="Full Name"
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

          <div className="pt-2">
            <Button type="submit" disabled={mutation.isPending || !isDirty}>
              {mutation.isPending ? 'Saving Changes...' : 'Save Personal Information'}
            </Button>
          </div>
        </form>
      </div>
    </AccountLayout>
  );
}
