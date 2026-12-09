import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { AuthProvider } from '../../context/AuthContext';
import { PreviewUiProvider } from '../../context/PreviewUiContext';
import { AppRoutes } from '../../routes/AppRoutes';
import * as catalogService from '../../services/catalogService';

function renderStore(initialEntry = '/') {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={queryClient}>
      <AuthProvider skipBootstrap>
        <PreviewUiProvider>
          <MemoryRouter initialEntries={[initialEntry]}>
            <AppRoutes />
          </MemoryRouter>
        </PreviewUiProvider>
      </AuthProvider>
    </QueryClientProvider>
  );
}

describe('Phase 3 Navigation & Backend Search', () => {
  beforeEach(() => {
    vi.spyOn(catalogService, 'fetchCategories').mockResolvedValue([
      {
        id: 1,
        name: 'Electronics',
        slug: 'electronics',
        description: 'Tech',
        imageUrl: null,
        iconName: 'laptop',
        productCount: 10,
        subcategories: [
          { id: 11, name: 'Smartphones', slug: 'smartphones', description: null, productCount: 5 },
        ],
      },
    ]);
    vi.spyOn(catalogService, 'fetchBrands').mockResolvedValue([]);
    vi.spyOn(catalogService, 'fetchProducts').mockResolvedValue({
      content: [
        {
          id: 5,
          sku: 'ELEC-LPT-001',
          name: 'Apple MacBook Air 13-inch M3 (8GB, 256GB SSD)',
          slug: 'apple-macbook-air-13-m3-256gb',
          brandName: 'Apple',
          brandSlug: 'apple',
          categoryName: 'Laptops',
          categorySlug: 'laptops',
          parentCategoryName: 'Electronics',
          parentCategorySlug: 'electronics',
          price: 99900,
          originalPrice: 114900,
          discountPercent: 13,
          ratingAverage: 4.9,
          reviewCount: 924,
          stockQuantity: 14,
          inStock: true,
          badgeLabel: 'Best Seller',
          primaryImageUrl: 'https://example.com/mba.jpg',
          dealOfDay: false,
          trending: true,
          newArrival: false,
        },
      ],
      page: 0,
      size: 12,
      totalElements: 1,
      totalPages: 1,
      first: true,
      last: true,
    });
    vi.spyOn(catalogService, 'fetchSearchSuggestions').mockResolvedValue([]);
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('opens desktop mega menu with API-backed categories', async () => {
    const user = userEvent.setup();
    renderStore('/');

    await user.click(screen.getByRole('button', { name: /All Categories/i }));

    expect(screen.getByRole('region', { name: /All Categories Mega Menu/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(screen.getByText('Smartphones')).toBeInTheDocument();
    });
  });

  it('opens mobile navigation drawer via hamburger button', async () => {
    const user = userEvent.setup();
    renderStore('/');

    await user.click(screen.getByRole('button', { name: /Open menu/i }));
    expect(screen.getByRole('dialog', { name: /Mobile Navigation/i })).toBeInTheDocument();
  });

  it('queries backend search API via search bar submission', async () => {
    const user = userEvent.setup();
    renderStore('/');

    const searchInput = screen.getByLabelText('Search SHOPZY');
    await user.type(searchInput, 'MacBook');
    await user.click(screen.getByRole('button', { name: 'Search' }));

    expect(screen.getByRole('heading', { name: 'Search Results for "MacBook"' })).toBeInTheDocument();
    await waitFor(() => {
      expect(
        screen.getAllByText('Apple MacBook Air 13-inch M3 (8GB, 256GB SSD)').length
      ).toBeGreaterThan(0);
    });
  });
});
