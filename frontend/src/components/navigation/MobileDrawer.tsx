import { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ChevronDown,
  Heart,
  MapPin,
  Package,
  ShoppingCart,
  User,
  X,
} from 'lucide-react';
import { DELIVERY_LOCATIONS } from '../../data/storefrontConfig';
import { useAuth } from '../../context/AuthContext';
import { useCategories } from '../../hooks/useCatalog';
import { usePreviewUi } from '../../context/PreviewUiContext';
import { BrandMark } from '../common/BrandMark';

interface MobileDrawerProps {
  open: boolean;
  onClose: () => void;
}

export function MobileDrawer({ open, onClose }: MobileDrawerProps) {
  const { deliveryLocation, setDeliveryLocation, totalCartCount, wishlistIds } = usePreviewUi();
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const { data: categories = [] } = useCategories();
  const [expandedCat, setExpandedCat] = useState<number | null>(null);

  if (!open) {
    return null;
  }

  return (
    <div
      className="fixed inset-0 z-50 flex lg:hidden"
      role="dialog"
      aria-modal="true"
      aria-label="Mobile Navigation"
    >
      <div className="fixed inset-0 bg-shopzy-ink/40 backdrop-blur-xs" onClick={onClose} />

      <div className="relative z-10 flex h-full w-80 max-w-[85vw] flex-col bg-shopzy-white shadow-xl">
        <div className="flex items-center justify-between border-b border-shopzy-border px-4 py-3.5">
          <BrandMark compact />
          <button
            type="button"
            onClick={onClose}
            aria-label="Close navigation menu"
            className="rounded-lg p-1.5 text-shopzy-muted hover:bg-shopzy-bg hover:text-shopzy-ink"
          >
            <X className="h-5 w-5" aria-hidden="true" />
          </button>
        </div>

        <div className="flex-1 space-y-5 overflow-y-auto px-4 py-4">
          <div className="rounded-xl border border-shopzy-border bg-shopzy-bg p-3">
            <div className="flex items-center gap-2 text-xs font-semibold text-shopzy-muted">
              <MapPin className="h-3.5 w-3.5 text-shopzy-purple" aria-hidden="true" />
              <span>Deliver to</span>
            </div>
            <select
              aria-label="Select delivery city"
              value={deliveryLocation.pincode}
              onChange={(e) => {
                const found = DELIVERY_LOCATIONS.find((d) => d.pincode === e.target.value);
                if (found) setDeliveryLocation(found);
              }}
              className="mt-1.5 w-full rounded-lg border border-shopzy-border bg-shopzy-white px-2.5 py-1.5 text-sm font-semibold text-shopzy-ink"
            >
              {DELIVERY_LOCATIONS.map((loc) => (
                <option key={loc.pincode} value={loc.pincode}>
                  {loc.city} ({loc.pincode})
                </option>
              ))}
            </select>
          </div>

          <div className="grid grid-cols-2 gap-2 text-xs font-semibold">
            {isAuthenticated && user ? (
              <Link
                to="/account"
                onClick={onClose}
                className="flex items-center gap-2 rounded-xl border border-shopzy-border px-3 py-2.5 text-shopzy-ink hover:border-shopzy-lilac"
              >
                <User className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
                <span className="truncate">{user.fullName.split(' ')[0]}</span>
              </Link>
            ) : (
              <Link
                to="/login"
                onClick={onClose}
                className="flex items-center gap-2 rounded-xl border border-shopzy-border px-3 py-2.5 text-shopzy-ink hover:border-shopzy-lilac"
              >
                <User className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
                <span>Sign In</span>
              </Link>
            )}
            <Link
              to="/orders"
              onClick={onClose}
              className="flex items-center gap-2 rounded-xl border border-shopzy-border px-3 py-2.5 text-shopzy-ink hover:border-shopzy-lilac"
            >
              <Package className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>Orders</span>
            </Link>
            <Link
              to="/wishlist"
              onClick={onClose}
              className="flex items-center gap-2 rounded-xl border border-shopzy-border px-3 py-2.5 text-shopzy-ink hover:border-shopzy-lilac"
            >
              <Heart className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>Wishlist ({wishlistIds.length})</span>
            </Link>
            <Link
              to="/cart"
              onClick={onClose}
              className="flex items-center gap-2 rounded-xl border border-shopzy-border px-3 py-2.5 text-shopzy-ink hover:border-shopzy-lilac"
            >
              <ShoppingCart className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>Cart ({totalCartCount})</span>
            </Link>
          </div>

          <div>
            <p className="mb-2 text-[11px] font-bold uppercase tracking-wider text-shopzy-muted">
              Browse Categories
            </p>
            <div className="space-y-1.5">
              {categories.map((category) => {
                const isOpen = expandedCat === category.id;
                return (
                  <div
                    key={category.id}
                    className="overflow-hidden rounded-xl border border-shopzy-border"
                  >
                    <button
                      type="button"
                      onClick={() => setExpandedCat(isOpen ? null : category.id)}
                      className="flex w-full items-center justify-between bg-shopzy-bg px-3 py-2.5 text-left text-sm font-semibold text-shopzy-ink"
                    >
                      <span>{category.name}</span>
                      <ChevronDown
                        className={`h-4 w-4 transition-transform ${isOpen ? 'rotate-180' : ''}`}
                        aria-hidden="true"
                      />
                    </button>
                    {isOpen && (
                      <div className="space-y-1 bg-shopzy-white px-3 py-2">
                        <Link
                          to={`/category/${category.slug}`}
                          onClick={onClose}
                          className="block rounded-lg px-2 py-1 text-xs font-bold text-shopzy-purple hover:bg-shopzy-lavender/50"
                        >
                          All {category.name}
                        </Link>
                        {category.subcategories.map((sub) => (
                          <Link
                            key={sub.slug}
                            to={`/category/${category.slug}?sub=${sub.slug}`}
                            onClick={onClose}
                            className="block rounded-lg px-2 py-1 text-xs text-shopzy-muted hover:bg-shopzy-bg hover:text-shopzy-ink"
                          >
                            {sub.name}
                          </Link>
                        ))}
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          </div>

          <div className="space-y-1 border-t border-shopzy-border pt-3 text-sm font-medium">
            <Link to="/deals" onClick={onClose} className="block rounded-lg px-2 py-1.5 hover:bg-shopzy-bg">
              Today&apos;s Deals
            </Link>
            <Link to="/best-sellers" onClick={onClose} className="block rounded-lg px-2 py-1.5 hover:bg-shopzy-bg">
              Best Sellers
            </Link>
            <Link to="/new-arrivals" onClick={onClose} className="block rounded-lg px-2 py-1.5 hover:bg-shopzy-bg">
              New Arrivals
            </Link>
            <Link to="/customer-service" onClick={onClose} className="block rounded-lg px-2 py-1.5 hover:bg-shopzy-bg">
              Customer Service
            </Link>
            {isAdmin && (
              <Link to="/admin" onClick={onClose} className="block rounded-lg px-2 py-1.5 text-shopzy-purple hover:bg-shopzy-bg">
                Admin Console
              </Link>
            )}
            {isAuthenticated && (
              <button
                type="button"
                onClick={async () => {
                  onClose();
                  await logout();
                }}
                className="block w-full rounded-lg px-2 py-1.5 text-left text-rose-600 hover:bg-rose-50"
              >
                Sign Out
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
