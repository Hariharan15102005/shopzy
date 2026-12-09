import { Star } from 'lucide-react';

interface RatingStarsProps {
  rating: number;
  reviewCount?: number;
  size?: 'sm' | 'md';
}

export function RatingStars({ rating, reviewCount, size = 'sm' }: RatingStarsProps) {
  const starSize = size === 'sm' ? 'h-3.5 w-3.5' : 'h-4 w-4';
  const filledCount = Math.round(rating);

  return (
    <div className="inline-flex items-center gap-1.5">
      <div className="inline-flex items-center gap-0.5" aria-label={`Rated ${rating} out of 5`}>
        {[1, 2, 3, 4, 5].map((index) => (
          <Star
            key={index}
            className={`${starSize} ${
              index <= filledCount
                ? 'fill-amber-400 text-amber-400'
                : 'fill-shopzy-border text-shopzy-border'
            }`}
            aria-hidden="true"
          />
        ))}
      </div>
      <span className="text-xs font-semibold text-shopzy-ink">{rating.toFixed(1)}</span>
      {typeof reviewCount === 'number' && (
        <span className="text-xs text-shopzy-muted">({reviewCount.toLocaleString('en-IN')})</span>
      )}
    </div>
  );
}
