import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { AuthProvider } from '../context/AuthContext';
import { PreviewUiProvider } from '../context/PreviewUiContext';
import { AppRoutes } from './AppRoutes';
import * as catalogService from '../services/catalogService';
import * as healthService from '../services/healthService';
import type { CategoryDto, PagedResponse, ProductDetailDto, ProductSummaryDto } from '../types/catalog';

const mockCategories: CategoryDto[] = [
  {
    id: 1,
    name: 'Electronics',
    slug: 'electronics',
    description: 'Gadgets and audio',
    imageUrl: null,
    iconName: 'laptop',
    productCount: 24,
    subcategories: [
      { id: 10, name: 'Smartphones', slug: 'smartphones', description: null, productCount: 5 },
      { id: 11, name: 'Headphones', slug: 'headphones', description: null, productCount: 5 },
    ],
  },
];

const mockProduct: ProductSummaryDto = {
  id: 10,
  sku: 'ELEC-AUD-001',
  name: 'Sony WH-1000XM5 Wireless Noise Cancelling Headphones',
  slug: 'sony-wh-1000xm5-wireless-anc-headphones',
  brandName: 'Sony',
  brandSlug: 'sony',
  categoryName: 'Headphones',
  categorySlug: 'headphones',
  parentCategoryName: 'Electronics',
  parentCategorySlug: 'electronics',
  price: 26990,
  originalPrice: 34990,
  discountPercent: 23,
  ratingAverage: 4.8,
  reviewCount: 1842,
  stockQuantity: 18,
  inStock: true,
  badgeLabel: 'Deal of the Day',
  primaryImageUrl: 'https://example.com/xm5.jpg',
  dealOfDay: true,
  trending: true,
  newArrival: false,
};

const mockPagedProducts: PagedResponse<ProductSummaryDto> = {
  content: [mockProduct],
  page: 0,
  size: 12,
  totalElements: 1,
  totalPages: 1,
  first: true,
  last: true,
};

const mockDetail: ProductDetailDto = {
  ...mockProduct,
  shortDescription: 'Dual-processor ANC headphones.',
  description: 'Studio-grade noise cancelling wireless headphones.',
  specifications: { Driver: '30mm Carbon Fiber' },
  warrantyInfo: '1 Year Sony Warranty',
  returnPolicy: '10-day replacement',
  images: [
    { id: 1, imageUrl: 'https://example.com/xm5-1.jpg', altText: 'Front', sortOrder: 0, primary: true },
    { id: 2, imageUrl: 'https://example.com/xm5-2.jpg', altText: 'Side', sortOrder: 1, primary: false },
  ],
  variants: [
    { id: 1, variantSku: 'ELEC-AUD-001-BLK', color: 'Midnight Black', size: null, priceOverride: null, stockQuantity: 10 },
  ],
};

function setupCatalogMocks() {
  vi.spyOn(catalogService, 'fetchCategories').mockResolvedValue(mockCategories);
  vi.spyOn(catalogService, 'fetchCategoryBySlug').mockResolvedValue(mockCategories[0]);
  vi.spyOn(catalogService, 'fetchBrands').mockResolvedValue([
    { id: 1, name: 'Sony', slug: 'sony', tagline: 'Studio Audio', logoUrl: null, productCount: 4 },
  ]);
  vi.spyOn(catalogService, 'fetchProducts').mockResolvedValue(mockPagedProducts);
  vi.spyOn(catalogService, 'fetchProductBySlug').mockResolvedValue(mockDetail);
  vi.spyOn(catalogService, 'fetchRelatedProducts').mockResolvedValue([]);
  vi.spyOn(catalogService, 'fetchSearchSuggestions').mockResolvedValue([]);
}

function renderRoute(initialEntry: string) {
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

describe('AppRoutes (Phase 3 API-Backed)', () => {
  beforeEach(() => {
    setupCatalogMocks();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('renders SHOPZY homepage with API-backed categories and products', async () => {
    renderRoute('/');
    expect(screen.getByRole('heading', { name: /Everything You Need/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(screen.getAllByText('Sony WH-1000XM5 Wireless Noise Cancelling Headphones').length).toBeGreaterThan(0);
    });
  });

  it('renders category and product detail pages from backend APIs', async () => {
    renderRoute('/category/electronics');
    await waitFor(() => {
      expect(screen.getByRole('heading', { name: 'Electronics' })).toBeInTheDocument();
    });

    renderRoute('/product/sony-wh-1000xm5-wireless-anc-headphones');
    await waitFor(() => {
      expect(
        screen.getByRole('heading', {
          name: 'Sony WH-1000XM5 Wireless Noise Cancelling Headphones',
        })
      ).toBeInTheDocument();
    });
  });

  it('preserves Phase 1 /system-status route', async () => {
    vi.spyOn(healthService, 'fetchSystemHealth').mockResolvedValue({
      success: true,
      message: 'OK',
      timestamp: '2026-12-08T07:00:00Z',
      correlationId: 'corr-1',
      data: {
        status: 'UP',
        application: 'SHOPZY',
        tagline: 'Everything You Need, All in One Place.',
        environment: 'dev',
        databaseStatus: 'UP',
        databaseProduct: 'MySQL',
        version: '0.1.0-phase1',
        timestamp: '2026-12-08T07:00:00Z',
      },
    });

    renderRoute('/system-status');
    expect(screen.getByText('SHOPZY Platform Architecture')).toBeInTheDocument();
  });

  it('renders 404 page on unknown routes', () => {
    renderRoute('/unknown-route');
    expect(screen.getByText('Page Not Found')).toBeInTheDocument();
  });
});
