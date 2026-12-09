import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { KeyRound } from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { requestPasswordReset } from '../../services/authService';
import type { ForgotPasswordResponse } from '../../types/auth';
import { parseApiError } from '../../utils/error';

const forgotSchema = z.object({
  email: z.string().trim().email('Enter a valid email address'),
});

type ForgotFormValues = z.infer<typeof forgotSchema>;

export function ForgotPasswordPage() {
  const navigate = useNavigate();
  const [submittedEmail, setSubmittedEmail] = useState<string>('');
  const [resetResult, setResetResult] = useState<ForgotPasswordResponse | null>(null);
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<ForgotFormValues>({
    resolver: zodResolver(forgotSchema),
  });

  const onSubmit = async (values: ForgotFormValues) => {
    setServerError(null);
    try {
      const response = await requestPasswordReset(values);
      setSubmittedEmail(values.email);
      setResetResult(response);
    } catch (err) {
      setServerError(parseApiError(err, 'Unable to process password reset request.').message);
    }
  };

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: 'Forgot Password' }]} />

      <div className="mx-auto max-w-md rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-8">
        <div className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-shopzy-lavender text-shopzy-purple">
            <KeyRound className="h-5 w-5" aria-hidden="true" />
          </div>
          <div>
            <h1 className="text-xl font-extrabold text-shopzy-ink">Forgot Your Password?</h1>
            <p className="text-xs text-shopzy-muted">Request a 6-digit verification code to reset your password</p>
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

        {resetResult && (
          <div className="mt-4 space-y-3 rounded-2xl border border-shopzy-lilac bg-shopzy-lavender/50 p-4 text-xs text-shopzy-ink">
            <p className="font-semibold">{resetResult.notice}</p>
            {!resetResult.emailProviderConfigured && resetResult.devResetCode && (
              <div className="rounded-xl border border-shopzy-purple/30 bg-shopzy-white p-3">
                <p className="text-[11px] font-bold uppercase tracking-wider text-shopzy-muted">
                  Development Verification Code
                </p>
                <p className="mt-1 font-mono text-lg font-extrabold tracking-widest text-shopzy-purple">
                  {resetResult.devResetCode}
                </p>
              </div>
            )}
            <Button
              type="button"
              fullWidth
              onClick={() =>
                navigate('/reset-password', {
                  state: { email: submittedEmail },
                })
              }
            >
              Continue to Reset Password
            </Button>
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-4" noValidate>
          <Input
            label="Registered Email Address"
            type="email"
            autoComplete="email"
            placeholder="you@example.com"
            error={errors.email?.message}
            {...register('email')}
          />

          <Button type="submit" fullWidth disabled={isSubmitting}>
            {isSubmitting ? 'Generating Reset Code...' : 'Send Reset Code'}
          </Button>
        </form>

        <div className="mt-5 flex flex-wrap items-center justify-between gap-2 border-t border-shopzy-border pt-4 text-xs">
          <Link to="/login" className="font-semibold text-shopzy-purple hover:underline">
            Back to Sign In
          </Link>
          <Link to="/reset-password" className="font-semibold text-shopzy-purple hover:underline">
            Already have a code?
          </Link>
        </div>
      </div>
    </div>
  );
}
