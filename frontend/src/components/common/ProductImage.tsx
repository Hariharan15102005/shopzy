import { useState } from 'react';
import { Package } from 'lucide-react';

interface ProductImageProps {
  src: string;
  alt: string;
  className?: string;
}

export function ProductImage({ src, alt, className = '' }: ProductImageProps) {
  const [hasError, setHasError] = useState(false);

  if (hasError || !src) {
    return (
      <div
        className={`flex flex-col items-center justify-center bg-shopzy-lavender/50 text-shopzy-purple ${className}`}
        role="img"
        aria-label={alt}
      >
        <Package className="h-10 w-10 opacity-70" aria-hidden="true" />
        <span className="mt-2 px-3 text-center text-xs font-medium text-shopzy-muted line-clamp-2">
          {alt}
        </span>
      </div>
    );
  }

  return (
    <img
      src={src}
      alt={alt}
      loading="lazy"
      decoding="async"
      onError={() => setHasError(true)}
      className={`object-cover ${className}`}
    />
  );
}
