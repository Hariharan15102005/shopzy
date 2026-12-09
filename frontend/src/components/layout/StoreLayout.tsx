import { useState, type ReactNode } from 'react';
import { AnnouncementBar } from '../navigation/AnnouncementBar';
import { MainHeader } from '../navigation/MainHeader';
import { SecondaryNav } from '../navigation/SecondaryNav';
import { MobileDrawer } from '../navigation/MobileDrawer';
import { Footer } from '../navigation/Footer';
import { PreviewToast } from '../common/PreviewToast';

export function StoreLayout({ children }: { children: ReactNode }) {
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <div className="flex min-h-screen flex-col bg-shopzy-bg text-shopzy-ink">
      <AnnouncementBar />
      <header className="sticky top-0 z-30 shadow-xs">
        <MainHeader onOpenMobileMenu={() => setMobileOpen(true)} />
        <SecondaryNav />
      </header>

      <MobileDrawer open={mobileOpen} onClose={() => setMobileOpen(false)} />

      <main className="mx-auto w-full max-w-7xl flex-1 px-4 py-6 sm:px-6">{children}</main>

      <Footer />
      <PreviewToast />
    </div>
  );
}
