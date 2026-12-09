import { useState, type ReactNode } from 'react';
import { Link, NavLink } from 'react-router-dom';
import {
  Activity,
  Award,
  BarChart3,
  Boxes,
  FileSpreadsheet,
  FolderTree,
  LayoutDashboard,
  Megaphone,
  Menu,
  MessageSquare,
  Package,
  RotateCcw,
  ScrollText,
  Settings,
  ShieldCheck,
  ShoppingBag,
  Tag,
  Users,
  WalletCards,
  X,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

export const ADMIN_NAV_ITEMS = [
  { to: '/admin', label: 'Dashboard', icon: LayoutDashboard, end: true },
  { to: '/admin/products', label: 'Products', icon: Package, end: false },
  { to: '/admin/categories', label: 'Categories', icon: FolderTree, end: false },
  { to: '/admin/brands', label: 'Brands', icon: Award, end: false },
  { to: '/admin/inventory', label: 'Inventory', icon: Boxes, end: false },
  { to: '/admin/orders', label: 'Orders', icon: ShoppingBag, end: false },
  { to: '/admin/customers', label: 'Customers', icon: Users, end: false },
  { to: '/admin/reviews', label: 'Reviews', icon: MessageSquare, end: false },
  { to: '/admin/coupons', label: 'Coupons', icon: Tag, end: false },
  { to: '/admin/promotions', label: 'Promotions', icon: Megaphone, end: false },
  { to: '/admin/returns', label: 'Returns', icon: RotateCcw, end: false },
  { to: '/admin/refunds', label: 'Refunds', icon: WalletCards, end: false },
  { to: '/admin/reports', label: 'Reports', icon: FileSpreadsheet, end: false },
  { to: '/admin/analytics', label: 'Sales Analytics', icon: BarChart3, end: false },
  { to: '/admin/settings', label: 'Settings', icon: Settings, end: false },
  { to: '/admin/audit-logs', label: 'Audit Logs', icon: ScrollText, end: false },
] as const;

interface AdminLayoutProps {
  title: string;
  subtitle: string;
  actions?: ReactNode;
  children: ReactNode;
}

export function AdminLayout({ title, subtitle, actions, children }: AdminLayoutProps) {
  const { user } = useAuth();
  const [drawerOpen, setDrawerOpen] = useState(false);

  const navContent = (
    <nav aria-label="Admin sections" className="space-y-1">
      {ADMIN_NAV_ITEMS.map((item) => {
        const Icon = item.icon;
        return (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.end}
            onClick={() => setDrawerOpen(false)}
            className={({ isActive }) =>
              `flex items-center gap-2.5 rounded-xl px-3 py-2 text-xs font-semibold transition ${
                isActive
                  ? 'bg-shopzy-purple text-white shadow-xs'
                  : 'text-shopzy-ink hover:bg-shopzy-lavender/60 hover:text-shopzy-purple'
              }`
            }
          >
            <Icon className="h-4 w-4 shrink-0" aria-hidden="true" />
            <span>{item.label}</span>
          </NavLink>
        );
      })}
    </nav>
  );

  return (
    <div className="space-y-4">
      {/* Top Admin Status Header */}
      <div className="flex flex-wrap items-center justify-between gap-3 rounded-3xl border border-shopzy-border bg-shopzy-white px-5 py-4 shadow-card">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={() => setDrawerOpen(true)}
            aria-label="Open admin navigation"
            className="inline-flex h-9 w-9 items-center justify-center rounded-xl border border-shopzy-border text-shopzy-ink lg:hidden"
          >
            <Menu className="h-4 w-4" aria-hidden="true" />
          </button>
          <div>
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1 rounded-full bg-shopzy-lavender px-2.5 py-0.5 text-[11px] font-bold text-shopzy-purple">
                <ShieldCheck className="h-3.5 w-3.5" aria-hidden="true" />
                <span>ROLE_ADMIN Verified</span>
              </span>
              <span className="text-xs font-semibold text-shopzy-muted">{user?.email}</span>
            </div>
            <h1 className="mt-1 text-xl font-extrabold text-shopzy-ink sm:text-2xl">{title}</h1>
            <p className="text-xs text-shopzy-muted">{subtitle}</p>
          </div>
        </div>

        <div className="flex items-center gap-2 text-xs font-semibold">
          {actions}
          <Link
            to="/system-status"
            className="inline-flex items-center gap-1.5 rounded-xl border border-shopzy-border px-3 py-2 text-shopzy-ink hover:border-shopzy-lilac"
          >
            <Activity className="h-3.5 w-3.5 text-shopzy-purple" aria-hidden="true" />
            <span>Health</span>
          </Link>
          <Link
            to="/"
            className="rounded-xl bg-shopzy-lavender px-3 py-2 font-bold text-shopzy-purple hover:bg-shopzy-lilac/30"
          >
            Storefront
          </Link>
        </div>
      </div>

      {/* Mobile Sidebar Drawer */}
      {drawerOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden" role="dialog" aria-modal="true" aria-label="Admin Navigation Drawer">
          <div className="fixed inset-0 bg-shopzy-ink/40" onClick={() => setDrawerOpen(false)} />
          <div className="relative z-10 flex h-full w-72 flex-col bg-shopzy-white p-4 shadow-xl overflow-y-auto">
            <div className="mb-3 flex items-center justify-between border-b border-shopzy-border pb-3">
              <span className="text-sm font-extrabold text-shopzy-purple">SHOPZY Admin</span>
              <button
                type="button"
                aria-label="Close admin navigation"
                onClick={() => setDrawerOpen(false)}
                className="rounded-lg p-1 text-shopzy-muted hover:bg-shopzy-bg"
              >
                <X className="h-4 w-4" aria-hidden="true" />
              </button>
            </div>
            {navContent}
          </div>
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-[240px_1fr]">
        <aside className="hidden h-fit rounded-3xl border border-shopzy-border bg-shopzy-white p-3.5 shadow-card lg:block">
          <p className="mb-2 px-3 text-[11px] font-bold uppercase tracking-wider text-shopzy-muted">
            Admin Console
          </p>
          {navContent}
        </aside>

        <div className="min-w-0 space-y-6">{children}</div>
      </div>
    </div>
  );
}
