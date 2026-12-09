import { Link } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';

export function PromoBanners() {
  return (
    <section className="grid gap-4 md:grid-cols-2">
      <div className="flex flex-col justify-between rounded-2xl border border-shopzy-border bg-shopzy-lavender/70 p-6 sm:p-7">
        <div className="space-y-2">
          <span className="inline-block rounded-full bg-shopzy-white px-3 py-1 text-[11px] font-bold uppercase tracking-wider text-shopzy-purple">
            Work &amp; Study Tech
          </span>
          <h3 className="text-xl font-extrabold text-shopzy-ink sm:text-2xl">
            Upgrade Your Desk &amp; Audio Setup
          </h3>
          <p className="text-sm text-shopzy-muted">
            Save on MacBook Air M3, Sony ANC headphones, and Logitech MX peripherals.
          </p>
        </div>
        <Link
          to="/category/electronics"
          className="mt-5 inline-flex items-center gap-1.5 self-start rounded-xl bg-shopzy-purple px-4 py-2 text-xs font-bold text-white transition hover:bg-shopzy-lilac"
        >
          <span>Shop Electronics</span>
          <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
        </Link>
      </div>

      <div className="flex flex-col justify-between rounded-2xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-7">
        <div className="space-y-2">
          <span className="inline-block rounded-full bg-shopzy-lavender px-3 py-1 text-[11px] font-bold uppercase tracking-wider text-shopzy-purple">
            Home &amp; Wellness
          </span>
          <h3 className="text-xl font-extrabold text-shopzy-ink sm:text-2xl">
            Everyday Kitchen &amp; Fitness Picks
          </h3>
          <p className="text-sm text-shopzy-muted">
            Trusted cookware, warm lighting, yoga mats, and activewear curated for daily comfort.
          </p>
        </div>
        <Link
          to="/category/home-kitchen"
          className="mt-5 inline-flex items-center gap-1.5 self-start rounded-xl border border-shopzy-purple px-4 py-2 text-xs font-bold text-shopzy-purple transition hover:bg-shopzy-lavender/60"
        >
          <span>Shop Home &amp; Kitchen</span>
          <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
        </Link>
      </div>
    </section>
  );
}
