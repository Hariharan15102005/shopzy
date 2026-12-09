import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { SystemStatusHomePage } from './SystemStatusHomePage';
import * as healthService from '../../services/healthService';

function renderWithProviders() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
    },
  });

  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter>
        <SystemStatusHomePage />
      </MemoryRouter>
    </QueryClientProvider>
  );
}

describe('SystemStatusHomePage', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('displays live backend and MySQL status when /api/v1/health succeeds', async () => {
    vi.spyOn(healthService, 'fetchSystemHealth').mockResolvedValue({
      success: true,
      message: 'SHOPZY backend and database are healthy',
      timestamp: '2026-12-08T07:00:00Z',
      correlationId: 'test-corr-123',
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

    renderWithProviders();

    expect(screen.getByText('SHOPZY Platform Architecture')).toBeInTheDocument();

    await waitFor(() => {
      expect(screen.getByText('SHOPZY backend and database are healthy')).toBeInTheDocument();
    });

    expect(screen.getByText('Engine: MySQL')).toBeInTheDocument();
    expect(screen.getByText('test-corr-123')).toBeInTheDocument();
  });

  it('displays error banner when backend is unreachable', async () => {
    vi.spyOn(healthService, 'fetchSystemHealth').mockRejectedValue(
      new Error('Network Error')
    );

    renderWithProviders();

    await waitFor(() => {
      expect(screen.getByText('UNREACHABLE')).toBeInTheDocument();
    });
    expect(screen.getByText('Network Error')).toBeInTheDocument();
  });
});
