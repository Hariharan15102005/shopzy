import { Link } from 'react-router-dom';
import { CreditCard, ShieldCheck, Smartphone, Wallet } from 'lucide-react';
import { BrandMark } from '../common/BrandMark';

const FOOTER_COLUMNS = [
  {
    title: 'About',
    links: [
      { label: 'About Us', to: '/info/about-us' },
      { label: 'Careers', to: '/info/careers' },
      { label: 'Contact Us', to: '/info/contact-us' },
    ],
  },
  {
    title: 'Customer Service',
    links: [
      { label: 'Help Centre', to: '/customer-service' },
      { label: 'FAQs', to: '/info/faqs' },
      { label: 'Shipping Policy', to: '/info/shipping-policy' },
      { label: 'Return Policy', to: '/info/return-policy' },
      { label: 'Refund Policy', to: '/info/refund-policy' },
    ],
  },
  {
    title: 'Legal',
    links: [
      { label: 'Privacy Policy', to: '/info/privacy-policy' },
      { label: 'Terms & Conditions', to: '/info/terms' },
      { label: 'Cookie Policy', to: '/info/cookie-policy' },
    ],
  },
  {
    title: 'Shop',
    links: [
      { label: 'Best Sellers', to: '/best-sellers' },
      { label: "Today's Deals", to: '/deals' },
      { label: 'New Arrivals', to: '/new-arrivals' },
      { label: 'All Categories', to: '/catalog' },
    ],
  },
];

export function Footer() {
  return (
    <footer className="mt-16 border-t border-shopzy-border bg-shopzy-white">
      <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6">
        <div className="grid gap-8 sm:grid-cols-2 lg:grid-cols-6">
          <div className="space-y-3 lg:col-span-2">
            <BrandMark />
            <p className="max-w-xs text-xs leading-relaxed text-shopzy-muted">
              SHOPZY is a modern Indian online marketplace built for reliable everyday shopping
              across electronics, fashion, home essentials, beauty, books, and fitness.
            </p>
            <div className="inline-flex items-center gap-1.5 rounded-lg border border-shopzy-border bg-shopzy-bg px-3 py-1.5 text-[11px] font-medium text-shopzy-muted">
              <ShieldCheck className="h-3.5 w-3.5 text-shopzy-purple" aria-hidden="true" />
              <span>Phase 2 UI Foundation ·</span>
              <Link to="/system-status" className="font-bold text-shopzy-purple hover:underline">
                System Status
              </Link>
            </div>
          </div>

          {FOOTER_COLUMNS.map((col) => (
            <div key={col.title}>
              <h3 className="text-xs font-bold uppercase tracking-wider text-shopzy-ink">
                {col.title}
              </h3>
              <ul className="mt-3 space-y-2">
                {col.links.map((link) => (
                  <li key={link.to}>
                    <Link
                      to={link.to}
                      className="text-xs text-shopzy-muted transition hover:text-shopzy-purple"
                    >
                      {link.label}
                    </Link>
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>

        <div className="mt-10 flex flex-col items-start justify-between gap-4 border-t border-shopzy-border pt-6 sm:flex-row sm:items-center">
          <div className="flex flex-wrap items-center gap-3 text-xs text-shopzy-muted">
            <span>© {new Date().getFullYear()} SHOPZY. All rights reserved.</span>
            <span className="hidden sm:inline">·</span>
            <Link to="/info/social" className="hover:text-shopzy-purple">
              Instagram · LinkedIn · YouTube · Facebook
            </Link>
          </div>

          <div className="flex flex-wrap items-center gap-2 text-[11px] font-semibold text-shopzy-muted">
            <span className="inline-flex items-center gap-1 rounded-md border border-shopzy-border bg-shopzy-bg px-2.5 py-1">
              <Smartphone className="h-3.5 w-3.5 text-shopzy-purple" aria-hidden="true" />
              UPI Ready
            </span>
            <span className="inline-flex items-center gap-1 rounded-md border border-shopzy-border bg-shopzy-bg px-2.5 py-1">
              <CreditCard className="h-3.5 w-3.5 text-shopzy-purple" aria-hidden="true" />
              Cards
            </span>
            <span className="inline-flex items-center gap-1 rounded-md border border-shopzy-border bg-shopzy-bg px-2.5 py-1">
              <Wallet className="h-3.5 w-3.5 text-shopzy-purple" aria-hidden="true" />
              Cash on Delivery
            </span>
          </div>
        </div>
      </div>
    </footer>
  );
}
