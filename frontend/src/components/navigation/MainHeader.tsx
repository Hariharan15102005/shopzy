import { useState, useRef, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ChevronDown,
  Heart,
  LogOut,
  MapPin,
  Menu,
  Package,
  ShoppingCart,
  User,
} from 'lucide-react';
import { BrandMark } from '../common/BrandMark';
import { SearchBar } from './SearchBar';
import { DELIVERY_LOCATIONS } from '../../data/storefrontConfig';
import { useAuth } from '../../context/AuthContext';
import { usePreviewUi } from '../../context/PreviewUiContext';

interface MainHeaderProps {
  onOpenMobileMenu: () => void;
}

export function MainHeader({ onOpenMobileMenu }: MainHeaderProps) {
  const { deliveryLocation, setDeliveryLocation, totalCartCount, wishlistIds } = usePreviewUi();
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const navigate = useNavigate();
  const [locationMenuOpen, setLocationMenuOpen] = useState(false);
  const [accountMenuOpen, setAccountMenuOpen] = useState(false);
  const locationRef = useRef<HTMLDivElement>(null);
  const accountRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (locationRef.current && !locationRef.current.contains(event.target as Node)) {
        setLocationMenuOpen(false);
      }
      if (accountRef.current && !accountRef.current.contains(event.target as Node)) {
        setAccountMenuOpen(false);
      }
    }
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleOutsideClickSafe(handleClickOutside));
  }, []);

  return (
    <div className="border-b border-shopzy-border bg-shopzy-white">
      <div className="mx-auto max-w-7xl px-3 py-3 sm:px-6">
        <div className="flex flex-wrap items-center justify-between gap-3 lg:flex-nowrap lg:gap-5">
          <div className="flex items-center gap-2.5">
            <button
              type="button"
              onClick={onOpenMobileMenu}
              aria-label="Open menu"
              className="inline-flex h-10 w-10 items-center justify-center rounded-xl border border-shopzy-border text-shopzy-ink transition hover:bg-shopzy-bg lg:hidden"
            >
              <Menu className="h-5 w-5" aria-hidden="true" />
            </button>

            <Link to="/" className="focus:outline-none">
              <BrandMark />
            </Link>
          </div>

          {/* Delivery Location Selector (Desktop/Tablet) */}
          <div ref={locationRef} className="relative hidden md:block">
            <button
              type="button"
              onClick={() => setLocationMenuOpen((v) => !v)}
              aria-expanded={locationMenuOpen}
              className="flex items-center gap-2 rounded-xl border border-transparent px-2.5 py-1.5 text-left transition hover:border-shopzy-border hover:bg-shopzy-bg"
            >
              <MapPin className="h-4 w-4 shrink-0 text-shopzy-purple" aria-hidden="true" />
              <div className="leading-tight">
                <p className="text-[10px] font-medium text-shopzy-muted">Deliver to</p>
                <p className="flex items-center gap-1 text-xs font-bold text-shopzy-ink">
                  <span>
                    {deliveryLocation.city} {deliveryLocation.pincode}
                  </span>
                  <ChevronDown className="h-3 w-3 text-shopzy-muted" aria-hidden="true" />
                </p>
              </div>
            </button>

            {locationMenuOpen && (
              <div className="absolute left-0 top-full z-40 mt-2 w-60 rounded-2xl border border-shopzy-border bg-shopzy-white p-2 shadow-card-hover">
                <p className="px-2.5 py-1.5 text-[11px] font-bold uppercase tracking-wider text-shopzy-muted">
                  Choose Delivery City
                </p>
                {DELIVERY_LOCATIONS.map((loc) => (
                  <button
                    key={loc.pincode}
                    type="button"
                    onClick={() => {
                      setDeliveryLocation(loc);
                      setLocationMenuOpen(false);
                    }}
                    className={`flex w-full items-center justify-between rounded-xl px-3 py-2 text-xs font-semibold transition ${
                      deliveryLocation.pincode === loc.pincode
                        ? 'bg-shopzy-lavender text-shopzy-purple'
                        : 'text-shopzy-ink hover:bg-shopzy-bg'
                    }`}
                  >
                    <span>{loc.city}</span>
                    <span className="font-mono text-shopzy-muted">{loc.pincode}</span>
                  </button>
                ))}
              </div>
            )}
          </div>

          {/* Search Bar */}
          <div className="order-last w-full lg:order-none lg:max-w-2xl lg:flex-1">
            <SearchBar />
          </div>

          {/* Right Utility Actions */}
          <div className="flex items-center gap-1.5 sm:gap-2.5">
            {/* Account Dropdown */}
            <div ref={accountRef} className="relative">
              <button
                type="button"
                onClick={() => setAccountMenuOpen((v) => !v)}
                aria-expanded={accountMenuOpen}
                className="flex items-center gap-1.5 rounded-xl px-2.5 py-2 text-xs font-semibold text-shopzy-ink transition hover:bg-shopzy-bg"
              >
                <User className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
                <span className="hidden sm:inline">
                  {isAuthenticated && user ? user.fullName.split(' ')[0] : 'Account'}
                </span>
                <ChevronDown className="hidden h-3 w-3 text-shopzy-muted sm:inline" aria-hidden="true" />
              </button>

              {accountMenuOpen && (
                <div className="absolute right-0 top-full z-40 mt-2 w-60 rounded-2xl border border-shopzy-border bg-shopzy-white p-2 shadow-card-hover">
                  {isAuthenticated && user ? (
                    <div className="border-b border-shopzy-border px-3 py-2">
                      <p className="truncate text-xs font-extrabold text-shopzy-ink">{user.fullName}</p>
                      <p className="truncate text-[11px] text-shopzy-muted">{user.email}</p>
                    </div>
                  ) : (
                    <div className="border-b border-shopzy-border px-3 py-2">
                      <Link
                        to="/login"
                        onClick={() => setAccountMenuOpen(false)}
                        className="block w-full rounded-xl bg-shopzy-purple py-2 text-center text-xs font-bold text-white transition hover:bg-shopzy-lilac"
                      >
                        Sign In
                      </Link>
                      <p className="mt-1.5 text-center text-[11px] text-shopzy-muted">
                        New customer?{' '}
                        <Link
                          to="/register"
                          onClick={() => setAccountMenuOpen(false)}
                          className="font-semibold text-shopzy-purple hover:underline"
                        >
                          Create account
                        </Link>
                      </p>
                    </div>
                  )}

                  <div className="mt-1 space-y-0.5 text-xs font-medium">
                    <Link
                      to="/account"
                      onClick={() => setAccountMenuOpen(false)}
                      className="block rounded-xl px-3 py-2 text-shopzy-ink hover:bg-shopzy-bg"
                    >
                      My Profile &amp; Account
                    </Link>
                    {isAuthenticated && (
                      <>
                        <Link
                          to="/account/addresses"
                          onClick={() => setAccountMenuOpen(false)}
                          className="block rounded-xl px-3 py-2 text-shopzy-ink hover:bg-shopzy-bg"
                        >
                          Saved Addresses
                        </Link>
                        <Link
                          to="/account/security"
                          onClick={() => setAccountMenuOpen(false)}
                          className="block rounded-xl px-3 py-2 text-shopzy-ink hover:bg-shopzy-bg"
                        >
                          Security Settings
                        </Link>
                      </>
                    )}
                    <Link
                      to="/orders"
                      onClick={() => setAccountMenuOpen(false)}
                      className="block rounded-xl px-3 py-2 text-shopzy-ink hover:bg-shopzy-bg"
                    >
                      My Orders
                    </Link>
                    <Link
                      to="/wishlist"
                      onClick={() => setAccountMenuOpen(false)}
                      className="block rounded-xl px-3 py-2 text-shopzy-ink hover:bg-shopzy-bg"
                    >
                      Saved Wishlist
                    </Link>
                    {isAdmin && (
                      <Link
                        to="/admin"
                        onClick={() => setAccountMenuOpen(false)}
                        className="block rounded-xl px-3 py-2 text-shopzy-purple hover:bg-shopzy-lavender/50"
                      >
                        Admin Console
                      </Link>
                    )}
                    {isAuthenticated && (
                      <button
                        type="button"
                        onClick={async () => {
                          setAccountMenuOpen(false);
                          await logout();
                          navigate('/login');
                        }}
                        className="flex w-full items-center gap-2 rounded-xl px-3 py-2 text-left text-rose-600 hover:bg-rose-50"
                      >
                        <LogOut className="h-3.5 w-3.5" aria-hidden="true" />
                        <span>Sign Out</span>
                      </button>
                    )}
                  </div>
                </div>
              )}
            </div>

            <Link
              to="/orders"
              className="hidden items-center gap-1.5 rounded-xl px-2.5 py-2 text-xs font-semibold text-shopzy-ink transition hover:bg-shopzy-bg md:inline-flex"
            >
              <Package className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>Orders</span>
            </Link>

            <Link
              to="/wishlist"
              aria-label={`Wishlist (${wishlistIds.length} items)`}
              className="relative inline-flex items-center gap-1.5 rounded-xl px-2.5 py-2 text-xs font-semibold text-shopzy-ink transition hover:bg-shopzy-bg"
            >
              <Heart className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span className="hidden sm:inline">Wishlist</span>
              {wishlistIds.length > 0 && (
                <span className="flex h-4 min-w-4 items-center justify-center rounded-full bg-shopzy-lavender px-1 text-[10px] font-bold text-shopzy-purple">
                  {wishlistIds.length}
                </span>
              )}
            </Link>

            <Link
              to="/cart"
              aria-label={`Shopping Cart (${totalCartCount} items)`}
              className="relative inline-flex items-center gap-2 rounded-xl bg-shopzy-lavender/70 px-3 py-2 text-xs font-bold text-shopzy-purple transition hover:bg-shopzy-lavender"
            >
              <ShoppingCart className="h-4 w-4" aria-hidden="true" />
              <span className="hidden sm:inline">Cart</span>
              <span className="flex h-5 min-w-5 items-center justify-center rounded-full bg-shopzy-purple px-1.5 text-[11px] font-extrabold text-white">
                {totalCartCount}
              </span>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}

function handleOutsideClickSafe(fn: (event: MouseEvent) => void) {
  return fn;
}
