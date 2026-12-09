import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { KeyRound, LogOut, ShieldCheck } from 'lucide-react';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { useAuth } from '../../context/AuthContext';
import { changeMyPassword } from '../../services/accountService';
import { parseApiError } from '../../utils/error';
import { AccountLayout } from './AccountLayout';

const changePasswordSchema = z
  .object({
    currentPassword: z.string().min(1, 'Current password is required'),
    newPassword: z
      .string()
      .min(8, 'New password must be at least 8 characters')
      .max(100, 'Password must be at most 100 characters'),
    confirmPassword: z.string().min(1, 'Please confirm your new password'),
  })
  .refine((data) => data.newPassword === data.confirmPassword, {
    message: 'New password and confirm password do not match',
    path: ['confirmPassword'],
  });

type ChangePasswordValues = z.infer<typeof changePasswordSchema>;

export function SecuritySettingsPage() {
  const { logout, logoutAll, clearLocalSession } = useAuth();
  const navigate = useNavigate();
  const [serverError, setServerError] = useState<string | null>(null);
  const [sessionBusy, setSessionBusy] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<ChangePasswordValues>({
    resolver: zodResolver(changePasswordSchema),
  });

  const onSubmit = async (values: ChangePasswordValues) => {
    setServerError(null);
    try {
      const message = await changeMyPassword(values);
      clearLocalSession();
      navigate('/login', {
        replace: true,
        state: {
          notice: message || 'Password updated successfully. Please sign in with your new password.',
        },
      });
    } catch (err) {
      setServerError(parseApiError(err, 'Could not change password.').message);
    }
  };

  const handleLogoutCurrent = async () => {
    setSessionBusy(true);
    try {
      await logout();
      navigate('/login', { replace: true });
    } finally {
      setSessionBusy(false);
    }
  };

  const handleLogoutAll = async () => {
    setSessionBusy(true);
    try {
      await logoutAll();
      navigate('/login', {
        replace: true,
        state: { notice: 'Signed out from all active devices.' },
      });
    } finally {
      setSessionBusy(false);
    }
  };

  return (
    <AccountLayout
      title="Security Settings"
      subtitle="Change your password and manage active refresh token sessions."
      breadcrumbLabel="Security Settings"
    >
      <div className="space-y-6">
        <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
          <div className="flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-shopzy-lavender text-shopzy-purple">
              <KeyRound className="h-5 w-5" aria-hidden="true" />
            </div>
            <div>
              <h2 className="text-base font-extrabold text-shopzy-ink">Change Password</h2>
              <p className="text-xs text-shopzy-muted">
                Updating your password automatically revokes all active refresh sessions.
              </p>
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

          <form onSubmit={handleSubmit(onSubmit)} className="mt-5 max-w-md space-y-4" noValidate>
            <Input
              label="Current Password"
              type="password"
              autoComplete="current-password"
              error={errors.currentPassword?.message}
              {...register('currentPassword')}
            />
            <Input
              label="New Password"
              type="password"
              autoComplete="new-password"
              error={errors.newPassword?.message}
              {...register('newPassword')}
            />
            <Input
              label="Confirm New Password"
              type="password"
              autoComplete="new-password"
              error={errors.confirmPassword?.message}
              {...register('confirmPassword')}
            />
            <Button type="submit" disabled={isSubmitting}>
              {isSubmitting ? 'Updating Password...' : 'Update Password'}
            </Button>
          </form>
        </div>

        <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
          <div className="flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-shopzy-lavender text-shopzy-purple">
              <ShieldCheck className="h-5 w-5" aria-hidden="true" />
            </div>
            <div>
              <h2 className="text-base font-extrabold text-shopzy-ink">Session Controls</h2>
              <p className="text-xs text-shopzy-muted">
                Refresh tokens are stored as SHA-256 hashes with HttpOnly rotation.
              </p>
            </div>
          </div>

          <div className="mt-5 flex flex-wrap gap-3">
            <Button
              type="button"
              variant="outline"
              disabled={sessionBusy}
              onClick={handleLogoutCurrent}
            >
              <LogOut className="h-4 w-4" aria-hidden="true" />
              <span>Sign Out This Device</span>
            </Button>
            <Button
              type="button"
              variant="danger"
              disabled={sessionBusy}
              onClick={handleLogoutAll}
            >
              <LogOut className="h-4 w-4" aria-hidden="true" />
              <span>Sign Out All Devices</span>
            </Button>
          </div>
        </div>
      </div>
    </AccountLayout>
  );
}
