import type { ReactNode } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { Activity, Layers } from 'lucide-react';
import { BrandMark } from '../common/BrandMark';

interface Phase1ShellProps {
  children: ReactNode;
}

export function Phase1Shell({ children }: Phase1ShellProps) {
  const location = useLocation();

  return (
    <div className="flex min-h-screen flex-col bg-shopzy-bg text-shopzy-ink">
      <header className="border-b border-shopzy-border bg-shopzy-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3.5 sm:px-6">
          <Link to="/" className="focus:outline-none">
            <BrandMark />
          </Link>

          <nav aria-label="Phase 1 Navigation" className="flex items-center gap-2 sm:gap-3">
            <Link
              to="/"
              className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-sm font-medium transition-colors ${
                location.pathname === '/'
                  ? 'bg-shopzy-lavender text-shopzy-purple'
                  : 'text-shopzy-muted hover:bg-shopzy-bg hover:text-shopzy-ink'
              }`}
            >
              <Layers className="h-4 w-4" aria-hidden="true" />
              <span>Architecture</span>
            </Link>
            <Link
              to="/system-status"
              className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-sm font-medium transition-colors ${
                location.pathname === '/system-status'
                  ? 'bg-shopzy-lavender text-shopzy-purple'
                  : 'text-shopzy-muted hover:bg-shopzy-bg hover:text-shopzy-ink'
              }`}
            >
              <Activity className="h-4 w-4" aria-hidden="true" />
              <span>System Status</span>
            </Link>
          </nav>
        </div>
      </header>

      <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8 sm:px-6">{children}</main>

      <footer className="border-t border-shopzy-border bg-shopzy-white">
        <div className="mx-auto flex max-w-6xl flex-col items-start justify-between gap-2 px-4 py-4 text-xs text-shopzy-muted sm:flex-row sm:items-center sm:px-6">
          <span>SHOPZY E-Commerce Platform — Phase 1 Foundation</span>
          <span>React + TypeScript + Spring Boot 3 + MySQL 8</span>
        </div>
      </footer>
    </div>
  );
}
