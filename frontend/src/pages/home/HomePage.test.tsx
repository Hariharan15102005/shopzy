import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { AuthProvider } from '../../context/AuthContext';
import { PreviewUiProvider } from '../../context/PreviewUiContext';
import { AppRoutes } from '../../routes/AppRoutes';
import * as catalogService from '../../services/catalogService';

function renderHome() {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={queryClient}>
      <AuthProvider skipBootstrap>
        <PreviewUiProvider>
          <MemoryRouter initialEntries={['/']}>
            <AppRoutes />
          </MemoryRouter>
        </PreviewUiProvider>
      </AuthProvider>
    </QueryClientProvider>
  );
}

describe('HomePage Phase 3 API Integration', () => {
  beforeEach(() => {
    vi.spyOn(catalogService, 'fetchCategories').mockResolvedValue([]);
    vi.spyOn(catalogService, 'fetchBrands').mockResolvedValue([]);
    vi.spyOn(catalogService, 'fetchProducts').mockResolvedValue({
      content: [
        {
          id: 1,
          sku: 'ELEC-PHN-001',
          name: 'Apple iPhone 15 (128GB, Black)',
          slug: 'apple-iphone-15-128gb-black',
          brandName: 'Apple',
          brandSlug: 'apple',
          categoryName: 'Smartphones',
          categorySlug: 'smartphones',
          parentCategoryName: 'Electronics',
          parentCategorySlug: 'electronics',
          price: 69900,
          originalPrice: 79900,
          discountPercent: 13,
          ratingAverage: 4.85,
          reviewCount: 1420,
          stockQuantity: 24,
          inStock: true,
          badgeLabel: 'Best Seller',
          primaryImageUrl: 'https://example.com/iphone15.jpg',
          dealOfDay: true,
          trending: true,
          newArrival: false,
        },
      ],
      page: 0,
      size: 4,
      totalElements: 1,
      totalPages: 1,
      first: true,
      last: true,
    });
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('loads products from API, updates preview cart badge, and validates newsletter', async () => {
    const user = userEvent.setup();
    renderHome();

    await waitFor(() => {
      expect(screen.getAllByRole('button', { name: /Add to Cart/i }).length).toBeGreaterThan(0);
    });

    const addButtons = screen.getAllByRole('button', { name: /Add to Cart/i });
    await user.click(addButtons[0]);

    expect(screen.getByLabelText('Shopping Cart (1 items)')).toBeInTheDocument();

    const newsletterInput = screen.getByLabelText('Email address for newsletter');
    await user.type(newsletterInput, 'shopper@example.com');
    await user.click(screen.getByRole('button', { name: 'Subscribe' }));

    expect(screen.getByText(/Subscribed in UI Preview \(shopper@example.com\)/i)).toBeInTheDocument();
  });
});
