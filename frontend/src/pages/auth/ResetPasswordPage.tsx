import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { ShieldCheck } from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { resetPasswordWithCode } from '../../services/authService';
import { parseApiError } from '../../utils/error';

const resetSchema = z
  .object({
    email: z.string().trim().email('Enter a valid email address'),
    resetCode: z
      .string()
      .trim()
      .min(6, 'Enter the 6-digit verification code')
      .max(12, 'Invalid verification code'),
    newPassword: z
      .string()
      .min(8, 'New password must be at least 8 characters')
      .max(100, 'Password must be at most 100 characters'),
    confirmPassword: z.string().min(1, 'Please confirm your new password'),
  })
  .refine((data) => data.newPassword === data.confirmPassword, {
    message: 'Passwords do not match',
    path: ['confirmPassword'],
  });

type ResetFormValues = z.infer<typeof resetSchema>;

export function ResetPasswordPage() {
  const location = useLocation();
  const navigate = useNavigate();
  const locationState = location.state as { email?: string } | null;
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<ResetFormValues>({
    resolver: zodResolver(resetSchema),
    defaultValues: {
      email: locationState?.email || '',
    },
  });

  const onSubmit = async (values: ResetFormValues) => {
    setServerError(null);
    try {
      const message = await resetPasswordWithCode(values);
      navigate('/login', {
        replace: true,
        state: { notice: message || 'Password updated successfully. Please sign in.' },
      });
    } catch (err) {
      setServerError(parseApiError(err, 'Failed to reset password.').message);
    }
  };

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: 'Forgot Password', to: '/forgot-password' }, { label: 'Reset Password' }]} />

      <div className="mx-auto max-w-md rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-8">
        <div className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-shopzy-lavender text-shopzy-purple">
            <ShieldCheck className="h-5 w-5" aria-hidden="true" />
          </div>
          <div>
            <h1 className="text-xl font-extrabold text-shopzy-ink">Reset Your Password</h1>
            <p className="text-xs text-shopzy-muted">Enter your verification code and choose a new password</p>
          </div>
        </div>

        {serverError && (
          <div
            role="alert"
            className="mt-4 rounded-xl border border-rose-200 bg-rose-50 p-3 text-xs font-medium text-rose-700"
          >
            {serverError}
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-4" noValidate>
          <Input
            label="Email Address"
            type="email"
            autoComplete="email"
            placeholder="you@example.com"
            error={errors.email?.message}
            {...register('email')}
          />

          <Input
            label="6-Digit Verification Code"
            inputMode="numeric"
            placeholder="123456"
            error={errors.resetCode?.message}
            {...register('resetCode')}
          />

          <Input
            label="New Password"
            type="password"
            autoComplete="new-password"
            placeholder="Minimum 8 characters"
            error={errors.newPassword?.message}
            {...register('newPassword')}
          />

          <Input
            label="Confirm New Password"
            type="password"
            autoComplete="new-password"
            placeholder="Re-enter new password"
            error={errors.confirmPassword?.message}
            {...register('confirmPassword')}
          />

          <Button type="submit" fullWidth disabled={isSubmitting}>
            {isSubmitting ? 'Updating Password...' : 'Update Password'}
          </Button>
        </form>

        <div className="mt-5 flex items-center justify-between border-t border-shopzy-border pt-4 text-xs">
          <Link to="/forgot-password" className="font-semibold text-shopzy-purple hover:underline">
            Request new code
          </Link>
          <Link to="/login" className="font-semibold text-shopzy-purple hover:underline">
            Back to Sign In
          </Link>
        </div>
      </div>
    </div>
  );
}
