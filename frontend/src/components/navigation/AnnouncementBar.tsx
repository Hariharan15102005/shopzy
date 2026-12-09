import { useState } from 'react';
import { Link } from 'react-router-dom';
import { ChevronLeft, ChevronRight, Sparkles, X } from 'lucide-react';
import { ANNOUNCEMENTS } from '../../data/storefrontConfig';

export function AnnouncementBar() {
  const [index, setIndex] = useState(0);
  const [dismissed, setDismissed] = useState(false);

  if (dismissed) {
    return null;
  }

  const current = ANNOUNCEMENTS[index];

  const prev = () => setIndex((i) => (i - 1 + ANNOUNCEMENTS.length) % ANNOUNCEMENTS.length);
  const next = () => setIndex((i) => (i + 1) % ANNOUNCEMENTS.length);

  return (
    <div className="bg-shopzy-purple text-white">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-2 px-3 py-1.5 text-xs sm:px-6">
        <button
          type="button"
          onClick={prev}
          aria-label="Previous announcement"
          className="rounded p-0.5 text-white/80 transition hover:bg-white/10 hover:text-white"
        >
          <ChevronLeft className="h-3.5 w-3.5" aria-hidden="true" />
        </button>

        <div className="flex flex-wrap items-center justify-center gap-x-2 gap-y-0.5 text-center">
          <Sparkles className="hidden h-3.5 w-3.5 text-shopzy-lavender sm:inline" aria-hidden="true" />
          <span className="font-medium">{current.text}</span>
          <Link
            to={current.to}
            className="font-bold underline decoration-shopzy-lavender underline-offset-2 hover:text-shopzy-lavender"
          >
            {current.linkLabel}
          </Link>
        </div>

        <div className="flex items-center gap-1">
          <button
            type="button"
            onClick={next}
            aria-label="Next announcement"
            className="rounded p-0.5 text-white/80 transition hover:bg-white/10 hover:text-white"
          >
            <ChevronRight className="h-3.5 w-3.5" aria-hidden="true" />
          </button>
          <button
            type="button"
            onClick={() => setDismissed(true)}
            aria-label="Dismiss announcement bar"
            className="rounded p-0.5 text-white/80 transition hover:bg-white/10 hover:text-white"
          >
            <X className="h-3.5 w-3.5" aria-hidden="true" />
          </button>
        </div>
      </div>
    </div>
  );
}
