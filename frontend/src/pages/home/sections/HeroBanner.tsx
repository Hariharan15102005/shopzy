import { Link } from 'react-router-dom';
import { ArrowRight, ShieldCheck, Truck, Zap } from 'lucide-react';
import { ProductImage } from '../../../components/common/ProductImage';

export function HeroBanner() {
  return (
    <section className="overflow-hidden rounded-3xl border border-shopzy-border bg-shopzy-white shadow-card">
      <div className="grid items-center gap-8 p-6 sm:p-10 lg:grid-cols-12">
        <div className="space-y-5 lg:col-span-7">
          <div className="inline-flex items-center gap-2 rounded-full border border-shopzy-border bg-shopzy-lavender px-3.5 py-1 text-xs font-bold text-shopzy-purple">
            <Zap className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Curated Indian Marketplace · Up to 45% Off</span>
          </div>

          <h1 className="text-3xl font-extrabold leading-tight tracking-tight text-shopzy-ink sm:text-4xl lg:text-5xl">
            Everything You Need,{' '}
            <span className="text-shopzy-purple">All in One Place.</span>
          </h1>

          <p className="max-w-xl text-sm leading-relaxed text-shopzy-muted sm:text-base">
            Discover flagship electronics, handcrafted fashion, everyday kitchen appliances, and
            trusted essentials with transparent INR pricing and fast doorstep delivery.
          </p>

          <div className="flex flex-wrap items-center gap-3 pt-1">
            <Link
              to="/deals"
              className="inline-flex items-center gap-2 rounded-xl bg-shopzy-purple px-5 py-3 text-sm font-bold text-white shadow-sm transition hover:bg-shopzy-lilac"
            >
              <span>Explore Today&apos;s Deals</span>
              <ArrowRight className="h-4 w-4" aria-hidden="true" />
            </Link>
            <Link
              to="/catalog"
              className="inline-flex items-center gap-2 rounded-xl border border-shopzy-border bg-shopzy-bg px-5 py-3 text-sm font-bold text-shopzy-ink transition hover:border-shopzy-lilac hover:bg-shopzy-lavender/50"
            >
              <span>Browse All Categories</span>
            </Link>
          </div>

          <div className="grid grid-cols-2 gap-3 border-t border-shopzy-border pt-5 sm:grid-cols-3">
            <div className="flex items-center gap-2 text-xs font-semibold text-shopzy-ink">
              <Truck className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>Free Shipping ₹499+</span>
            </div>
            <div className="flex items-center gap-2 text-xs font-semibold text-shopzy-ink">
              <ShieldCheck className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>Verified Brands</span>
            </div>
            <div className="col-span-2 flex items-center gap-2 text-xs font-semibold text-shopzy-ink sm:col-span-1">
              <Zap className="h-4 w-4 text-shopzy-purple" aria-hidden="true" />
              <span>Easy 10-Day Returns</span>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-2 gap-3 lg:col-span-5">
          <Link
            to="/category/electronics"
            className="group relative overflow-hidden rounded-2xl border border-shopzy-border bg-shopzy-bg"
          >
            <ProductImage
              src="https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&auto=format&fit=crop&q=80"
              alt="Premium wireless audio gear"
              className="aspect-[4/5] w-full transition-transform duration-300 group-hover:scale-105"
            />
            <div className="absolute inset-x-2.5 bottom-2.5 rounded-xl bg-shopzy-white/95 px-3 py-2 backdrop-blur-xs">
              <p className="text-[11px] font-bold uppercase text-shopzy-purple">Electronics</p>
              <p className="text-xs font-bold text-shopzy-ink">Audio &amp; Laptops</p>
            </div>
          </Link>

          <div className="flex flex-col gap-3">
            <Link
              to="/category/fashion"
              className="group relative flex-1 overflow-hidden rounded-2xl border border-shopzy-border bg-shopzy-bg"
            >
              <ProductImage
                src="https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&auto=format&fit=crop&q=80"
                alt="Footwear and fashion picks"
                className="h-full w-full transition-transform duration-300 group-hover:scale-105"
              />
              <div className="absolute inset-x-2.5 bottom-2.5 rounded-xl bg-shopzy-white/95 px-3 py-1.5">
                <p className="text-xs font-bold text-shopzy-ink">Fashion &amp; Footwear</p>
              </div>
            </Link>
            <Link
              to="/category/home-kitchen"
              className="group relative flex-1 overflow-hidden rounded-2xl border border-shopzy-border bg-shopzy-bg"
            >
              <ProductImage
                src="https://images.unsplash.com/photo-1556911220-bff31c812dba?w=600&auto=format&fit=crop&q=80"
                alt="Modern home and kitchen essentials"
                className="h-full w-full transition-transform duration-300 group-hover:scale-105"
              />
              <div className="absolute inset-x-2.5 bottom-2.5 rounded-xl bg-shopzy-white/95 px-3 py-1.5">
                <p className="text-xs font-bold text-shopzy-ink">Home &amp; Kitchen</p>
              </div>
            </Link>
          </div>
        </div>
      </div>
    </section>
  );
}
