import { Link, useParams } from 'react-router-dom';
import { Compass, ShieldAlert } from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';

interface RouteScaffoldProps {
  title: string;
  phaseTarget: string;
  description: string;
  highlights: string[];
}

export function RouteScaffoldPage({
  title,
  phaseTarget,
  description,
  highlights,
}: RouteScaffoldProps) {
  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: title }]} />

      <section className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-8">
        <div className="inline-flex items-center gap-2 rounded-full bg-shopzy-lavender px-3 py-1 text-xs font-bold text-shopzy-purple">
          <Compass className="h-3.5 w-3.5" aria-hidden="true" />
          <span>{phaseTarget}</span>
        </div>
        <h1 className="mt-3 text-2xl font-extrabold text-shopzy-ink sm:text-3xl">{title}</h1>
        <p className="mt-2 max-w-2xl text-sm leading-relaxed text-shopzy-muted">{description}</p>

        <ul className="mt-5 grid gap-2.5 sm:grid-cols-2">
          {highlights.map((item) => (
            <li
              key={item}
              className="rounded-xl border border-shopzy-border bg-shopzy-bg px-4 py-3 text-xs font-semibold text-shopzy-ink"
            >
              {item}
            </li>
          ))}
        </ul>

        <div className="mt-6 flex flex-wrap gap-3">
          <Link
            to="/catalog"
            className="rounded-xl bg-shopzy-purple px-4 py-2.5 text-xs font-bold text-white transition hover:bg-shopzy-lilac"
          >
            Browse Catalog Preview
          </Link>
          <Link
            to="/"
            className="rounded-xl border border-shopzy-border bg-shopzy-white px-4 py-2.5 text-xs font-bold text-shopzy-ink transition hover:border-shopzy-lilac"
          >
            Return Home
          </Link>
        </div>
      </section>
    </div>
  );
}

const INFO_TOPICS: Record<string, { title: string; body: string }> = {
  'about-us': {
    title: 'About SHOPZY',
    body: 'SHOPZY is an original full-stack e-commerce platform built with Java 21, Spring Boot 3, MySQL 8, React, and TypeScript.',
  },
  careers: {
    title: 'Careers at SHOPZY',
    body: 'We craft clean, reliable commerce technology focused on performance, security, and delightful shopping ergonomics.',
  },
  'contact-us': {
    title: 'Contact SHOPZY Support',
    body: 'Support channels and ticket tracking will connect alongside the customer notification centre in later phases.',
  },
  faqs: {
    title: 'Frequently Asked Questions',
    body: 'Orders above ₹499 qualify for free standard shipping. Returns are supported within 10 days on eligible categories.',
  },
  'shipping-policy': {
    title: 'Shipping Policy',
    body: 'Standard delivery across major Indian cities takes 2–4 business days with real-time shipment tracking planned in Phase 6.',
  },
  'return-policy': {
    title: 'Return Policy',
    body: 'Eligible products can be requested for return within 10 days of delivery in original condition and packaging.',
  },
  'refund-policy': {
    title: 'Refund Policy',
    body: 'Approved refunds are processed back to the original payment method or recorded against Cash on Delivery orders.',
  },
  'privacy-policy': {
    title: 'Privacy Policy',
    body: 'SHOPZY enforces BCrypt password hashing, stateless JWT security, and strict customer resource ownership checks.',
  },
  terms: {
    title: 'Terms & Conditions',
    body: 'All prices are displayed in INR. Server-side validation governs cart totals, coupon eligibility, and inventory availability.',
  },
  'cookie-policy': {
    title: 'Cookie Policy',
    body: 'Essential session and preference mechanisms are kept minimal and security-conscious.',
  },
  social: {
    title: 'SHOPZY Social Channels',
    body: 'Official social media integrations for Instagram, LinkedIn, YouTube, and Facebook are referenced here without external tracking scripts.',
  },
};

export function InfoTopicPage() {
  const { topic } = useParams<{ topic: string }>();
  const entry = (topic && INFO_TOPICS[topic]) || {
    title: 'SHOPZY Customer Information',
    body: 'Help articles, shipping policies, and platform guides are accessible from this route.',
  };

  return (
    <div className="space-y-6">
      <Breadcrumbs items={[{ label: 'Information' }, { label: entry.title }]} />
      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card sm:p-8">
        <div className="flex items-center gap-2 text-xs font-bold text-shopzy-purple">
          <ShieldAlert className="h-4 w-4" aria-hidden="true" />
          <span>SHOPZY Information Centre</span>
        </div>
        <h1 className="mt-2 text-2xl font-extrabold text-shopzy-ink">{entry.title}</h1>
        <p className="mt-3 max-w-2xl text-sm leading-relaxed text-shopzy-muted">{entry.body}</p>
        <div className="mt-6">
          <Link
            to="/customer-service"
            className="inline-flex rounded-xl bg-shopzy-lavender px-4 py-2 text-xs font-bold text-shopzy-purple hover:bg-shopzy-lilac/30"
          >
            Visit Customer Service Hub
          </Link>
        </div>
      </div>
    </div>
  );
}
