import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { CheckCircle2, Mail } from 'lucide-react';
import { Button } from '../../../components/common/Button';
import { Input } from '../../../components/common/Input';

const newsletterSchema = z.object({
  email: z.string().trim().email('Please enter a valid email address'),
});

type NewsletterFormValues = z.infer<typeof newsletterSchema>;

export function NewsletterSection() {
  const [subscribedEmail, setSubscribedEmail] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<NewsletterFormValues>({
    resolver: zodResolver(newsletterSchema),
  });

  const onSubmit = (values: NewsletterFormValues) => {
    setSubscribedEmail(values.email);
    reset();
  };

  return (
    <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-8">
      <div className="grid items-center gap-6 lg:grid-cols-12">
        <div className="space-y-2 lg:col-span-7">
          <div className="inline-flex items-center gap-1.5 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-bold text-shopzy-purple">
            <Mail className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Weekly Deals Digest</span>
          </div>
          <h2 className="text-xl font-extrabold text-shopzy-ink sm:text-2xl">
            Get Early Access to Seasonal Drops &amp; Flash Offers
          </h2>
          <p className="text-sm text-shopzy-muted">
            Curated product launches and price-drop alerts directly in your inbox. Zero spam.
          </p>
        </div>

        <div className="lg:col-span-5">
          {subscribedEmail ? (
            <div className="flex items-start gap-3 rounded-2xl border border-emerald-200 bg-emerald-50 p-4 text-xs text-emerald-800">
              <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-emerald-600" aria-hidden="true" />
              <div>
                <p className="font-bold">Subscribed in UI Preview ({subscribedEmail})</p>
                <p className="mt-0.5">
                  Newsletter persistence &amp; notification preferences connect to the backend in a
                  later phase.
                </p>
              </div>
            </div>
          ) : (
            <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-2.5 sm:flex-row sm:items-start">
              <div className="flex-1">
                <Input
                  type="email"
                  aria-label="Email address for newsletter"
                  placeholder="you@example.com"
                  error={errors.email?.message}
                  {...register('email')}
                />
              </div>
              <Button type="submit" size="md" className="shrink-0">
                Subscribe
              </Button>
            </form>
          )}
        </div>
      </div>
    </section>
  );
}
