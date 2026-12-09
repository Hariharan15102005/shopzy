import { Quote } from 'lucide-react';
import { STORE_TESTIMONIALS } from '../../../data/storefrontConfig';
import { SectionHeading } from '../../../components/common/SectionHeading';
import { RatingStars } from '../../../components/common/RatingStars';

export function TestimonialsSection() {
  return (
    <section className="space-y-4">
      <SectionHeading
        eyebrow="Community Feedback"
        title="What Shoppers Love About SHOPZY"
        subtitle="Sample customer stories showcasing our verified review card layout"
      />

      <div className="grid gap-4 md:grid-cols-3">
        {STORE_TESTIMONIALS.map((review) => (
          <article
            key={review.id}
            className="flex flex-col justify-between rounded-2xl border border-shopzy-border bg-shopzy-white p-5 shadow-card"
          >
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <RatingStars rating={review.rating} />
                <Quote className="h-4 w-4 text-shopzy-lilac" aria-hidden="true" />
              </div>
              <h3 className="text-sm font-bold text-shopzy-ink">{review.title}</h3>
              <p className="text-xs leading-relaxed text-shopzy-muted">{review.comment}</p>
            </div>

            <div className="mt-4 border-t border-shopzy-border pt-3 text-xs">
              <p className="font-bold text-shopzy-ink">
                {review.customerName} · <span className="font-normal text-shopzy-muted">{review.city}</span>
              </p>
              <p className="mt-0.5 text-[11px] font-medium text-shopzy-purple">
                Purchased: {review.purchasedItem}
              </p>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
