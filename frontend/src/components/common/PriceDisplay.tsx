import { calculateDiscountPercent, formatInr } from '../../utils/currency';

interface PriceDisplayProps {
  price: number;
  originalPrice?: number;
  size?: 'sm' | 'md' | 'lg';
}

export function PriceDisplay({ price, originalPrice, size = 'md' }: PriceDisplayProps) {
  const discount = originalPrice ? calculateDiscountPercent(price, originalPrice) : 0;

  const priceClass =
    size === 'lg'
      ? 'text-2xl font-extrabold text-shopzy-ink'
      : size === 'sm'
      ? 'text-base font-bold text-shopzy-ink'
      : 'text-lg font-extrabold text-shopzy-ink';

  return (
    <div className="flex flex-wrap items-baseline gap-2">
      <span className={priceClass}>{formatInr(price)}</span>
      {originalPrice && originalPrice > price && (
        <span className="text-xs text-shopzy-muted line-through">
          {formatInr(originalPrice)}
        </span>
      )}
      {discount > 0 && (
        <span className="rounded-md bg-shopzy-lavender px-1.5 py-0.5 text-[11px] font-bold text-shopzy-purple">
          {discount}% OFF
        </span>
      )}
    </div>
  );
}
