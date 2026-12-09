import { ShoppingBag } from 'lucide-react';

interface BrandMarkProps {
  compact?: boolean;
}

export function BrandMark({ compact = false }: BrandMarkProps) {
  return (
    <div className="inline-flex items-center gap-2.5">
      <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-shopzy-purple text-white shadow-sm">
        <ShoppingBag className="h-5 w-5" aria-hidden="true" />
      </div>
      <div className="flex flex-col leading-none">
        <span className="text-lg font-extrabold tracking-tight text-shopzy-ink">
          SHOPZY
        </span>
        {!compact && (
          <span className="mt-0.5 text-[11px] font-medium text-shopzy-muted">
            Everything You Need, All in One Place.
          </span>
        )}
      </div>
    </div>
  );
}
