import type { ReactNode } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import {
  Heart,
  LayoutDashboard,
  LogOut,
  MapPin,
  Package,
  Shield,
  UserCheck,
} from 'lucide-react';
import { Breadcrumbs } from '../../components/common/Breadcrumbs';
import { useAuth } from '../../context/AuthContext';

interface AccountLayoutProps {
  title: string;
  subtitle: string;
  breadcrumbLabel: string;
  children: ReactNode;
}

const navItems = [
  { to: '/account', label: 'Account Dashboard', icon: LayoutDashboard, end: true },
  { to: '/account/profile', label: 'Personal Information', icon: UserCheck, end: false },
  { to: '/account/addresses', label: 'Saved Addresses', icon: MapPin, end: false },
  { to: '/account/security', label: 'Security Settings', icon: Shield, end: false },
];

export function AccountLayout({ title, subtitle, breadcrumbLabel, children }: AccountLayoutProps) {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <div className="space-y-6">
      <Breadcrumbs
        items={
          breadcrumbLabel === 'My Account'
            ? [{ label: 'My Account' }]
            : [{ label: 'My Account', to: '/account' }, { label: breadcrumbLabel }]
        }
      />

      <div className="grid gap-6 lg:grid-cols-[260px_1fr]">
        <aside className="h-fit rounded-3xl border border-shopzy-border bg-shopzy-white p-4 shadow-card">
          <div className="border-b border-shopzy-border px-2 pb-4">
            <p className="text-sm font-extrabold text-shopzy-ink">{user?.fullName}</p>
            <p className="truncate text-xs text-shopzy-muted">{user?.email}</p>
            <div className="mt-2 flex flex-wrap gap-1.5">
              {user?.roles.map((role) => (
                <span
                  key={role}
                  className="rounded-full bg-shopzy-lavender px-2.5 py-0.5 text-[10px] font-bold text-shopzy-purple"
                >
                  {role.replace('ROLE_', '')}
                </span>
              ))}
            </div>
          </div>

          <nav aria-label="Account sections" className="mt-3 space-y-1">
            {navItems.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.end}
                  className={({ isActive }) =>
                    `flex items-center gap-2.5 rounded-xl px-3 py-2.5 text-xs font-semibold transition ${
                      isActive
                        ? 'bg-shopzy-lavender text-shopzy-purple'
                        : 'text-shopzy-ink hover:bg-shopzy-bg'
                    }`
                  }
                >
                  <Icon className="h-4 w-4 shrink-0" aria-hidden="true" />
                  <span>{item.label}</span>
                </NavLink>
              );
            })}
          </nav>

          <div className="mt-4 space-y-1 border-t border-shopzy-border pt-3 text-xs font-semibold">
            <Link
              to="/orders"
              className="flex items-center gap-2.5 rounded-xl px-3 py-2 text-shopzy-ink hover:bg-shopzy-bg"
            >
              <Package className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>My Orders</span>
            </Link>
            <Link
              to="/wishlist"
              className="flex items-center gap-2.5 rounded-xl px-3 py-2 text-shopzy-ink hover:bg-shopzy-bg"
            >
              <Heart className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>Saved Wishlist</span>
            </Link>
            {isAdmin && (
              <Link
                to="/admin"
                className="flex items-center gap-2.5 rounded-xl px-3 py-2 text-shopzy-purple hover:bg-shopzy-lavender/60"
              >
                <Shield className="h-4 w-4" aria-hidden="true" />
                <span>Admin Console</span>
              </Link>
            )}
            <button
              type="button"
              onClick={handleLogout}
              className="flex w-full items-center gap-2.5 rounded-xl px-3 py-2 text-left text-rose-600 transition hover:bg-rose-50"
            >
              <LogOut className="h-4 w-4" aria-hidden="true" />
              <span>Sign Out</span>
            </button>
          </div>
        </aside>

        <section className="space-y-6">
          <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-6 shadow-card">
            <h1 className="text-2xl font-extrabold text-shopzy-ink">{title}</h1>
            <p className="mt-1 text-sm text-shopzy-muted">{subtitle}</p>
          </div>
          {children}
        </section>
      </div>
    </div>
  );
}
