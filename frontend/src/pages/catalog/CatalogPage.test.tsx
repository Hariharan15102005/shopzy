import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { AuthProvider } from '../../context/AuthContext';
import { PreviewUiProvider } from '../../context/PreviewUiContext';
import { CatalogPage } from './CatalogPage';
import * as catalogService from '../../services/catalogService';

describe('CatalogPage Backend Filters, Sorting & Pagination', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('passes filter, sort, and page parameters to fetchProducts', async () => {
    const user = userEvent.setup();
    vi.spyOn(catalogService, 'fetchCategories').mockResolvedValue([
      {
        id: 1,
        name: 'Electronics',
        slug: 'electronics',
        description: null,
        imageUrl: null,
        iconName: 'laptop',
        productCount: 25,
        subcategories: [],
      },
    ]);
    vi.spyOn(catalogService, 'fetchBrands').mockResolvedValue([
      { id: 1, name: 'Sony', slug: 'sony', tagline: null, logoUrl: null, productCount: 5 },
    ]);
    const fetchSpy = vi.spyOn(catalogService, 'fetchProducts').mockResolvedValue({
      content: [],
      page: 0,
      size: 12,
      totalElements: 0,
      totalPages: 0,
      first: true,
      last: true,
    });

    const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    render(
      <QueryClientProvider client={queryClient}>
        <AuthProvider skipBootstrap>
          <PreviewUiProvider>
            <MemoryRouter>
              <CatalogPage />
            </MemoryRouter>
          </PreviewUiProvider>
        </AuthProvider>
      </QueryClientProvider>
    );

    const electronicsBtn = await screen.findByRole('button', { name: /Electronics/i });
    await user.click(electronicsBtn);
    await user.selectOptions(screen.getByLabelText('Sort:'), 'price_asc');

    await waitFor(() => {
      const calls = fetchSpy.mock.calls;
      const lastCall = calls[calls.length - 1]?.[0];
      expect(lastCall?.category).toBe('electronics');
      expect(lastCall?.sort).toBe('price_asc');
    });
  });
});
