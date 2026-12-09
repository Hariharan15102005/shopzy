import { Info, X } from 'lucide-react';
import { usePreviewUi } from '../../context/PreviewUiContext';

export function PreviewToast() {
  const { toastMessage, dismissToast } = usePreviewUi();

  if (!toastMessage) {
    return null;
  }

  return (
    <div
      role="status"
      aria-live="polite"
      className="fixed bottom-4 right-4 z-50 flex max-w-sm items-start gap-3 rounded-2xl border border-shopzy-lilac bg-shopzy-white p-4 shadow-card-hover"
    >
      <div className="mt-0.5 flex h-7 w-7 shrink-0 items-center justify-center rounded-lg bg-shopzy-lavender text-shopzy-purple">
        <Info className="h-4 w-4" aria-hidden="true" />
      </div>
      <p className="text-xs leading-relaxed text-shopzy-ink">{toastMessage}</p>
      <button
        type="button"
        onClick={dismissToast}
        aria-label="Dismiss notification"
        className="rounded-lg p-1 text-shopzy-muted transition hover:bg-shopzy-bg hover:text-shopzy-ink"
      >
        <X className="h-4 w-4" aria-hidden="true" />
      </button>
    </div>
  );
}
