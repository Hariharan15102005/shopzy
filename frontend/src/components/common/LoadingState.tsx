export function LoadingState({ message = 'Loading SHOPZY...' }: { message?: string }) {
  return (
    <div
      className="flex flex-col items-center justify-center rounded-2xl border border-shopzy-border bg-shopzy-white p-10 text-center shadow-card"
      role="status"
      aria-live="polite"
    >
      <div className="h-9 w-9 animate-spin rounded-full border-4 border-shopzy-lavender border-t-shopzy-purple" />
      <p className="mt-3 text-sm font-medium text-shopzy-muted">{message}</p>
    </div>
  );
}

export function ProductGridSkeleton({ count = 4 }: { count?: number }) {
  return (
    <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4" aria-label="Loading products">
      {Array.from({ length: count }).map((_, index) => (
        <div
          key={index}
          className="animate-pulse rounded-2xl border border-shopzy-border bg-shopzy-white p-4 shadow-card"
        >
          <div className="aspect-[4/3] w-full rounded-xl bg-shopzy-lavender/50" />
          <div className="mt-3 h-3 w-1/3 rounded bg-shopzy-lavender/70" />
          <div className="mt-2 h-4 w-5/6 rounded bg-shopzy-border" />
          <div className="mt-2 h-4 w-2/3 rounded bg-shopzy-border" />
          <div className="mt-4 h-6 w-1/2 rounded bg-shopzy-lavender/60" />
          <div className="mt-4 h-9 w-full rounded-xl bg-shopzy-lavender/70" />
        </div>
      ))}
    </div>
  );
}
