import { useState, type FormEvent } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Edit3, Plus, Search } from 'lucide-react';
import { Button } from '../../components/common/Button';
import { Input } from '../../components/common/Input';
import { LoadingState } from '../../components/common/LoadingState';
import { Select } from '../../components/common/Select';
import {
  createAdminBrand,
  createAdminCategory,
  createAdminProduct,
  fetchAdminBrands,
  fetchAdminCategories,
  fetchAdminProducts,
  toggleAdminProductStatus,
  updateAdminBrand,
  updateAdminCategory,
  updateAdminProduct,
} from '../../services/adminService';
import type { AdminBrandDto, AdminCategoryDto, AdminProductDto } from '../../types/admin';
import { formatInr } from '../../utils/currency';
import { parseApiError } from '../../utils/error';
import { AdminLayout } from './AdminLayout';

export function AdminProductsPage() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<AdminProductDto | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const [sku, setSku] = useState('');
  const [name, setName] = useState('');
  const [slug, setSlug] = useState('');
  const [brandId, setBrandId] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [price, setPrice] = useState('');
  const [originalPrice, setOriginalPrice] = useState('');
  const [stockQuantity, setStockQuantity] = useState('10');
  const [shortDescription, setShortDescription] = useState('');
  const [description, setDescription] = useState('');
  const [primaryImageUrl, setPrimaryImageUrl] = useState('https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600');

  const productsQuery = useQuery({
    queryKey: ['admin', 'products', search, page],
    queryFn: () => fetchAdminProducts({ q: search || undefined, page, size: 10 }),
  });

  const categoriesQuery = useQuery({
    queryKey: ['admin', 'categories'],
    queryFn: fetchAdminCategories,
  });

  const brandsQuery = useQuery({
    queryKey: ['admin', 'brands'],
    queryFn: fetchAdminBrands,
  });

  const saveMutation = useMutation({
    mutationFn: (payload: Record<string, unknown>) =>
      editing ? updateAdminProduct(editing.id, payload) : createAdminProduct(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'products'] });
      setFormOpen(false);
      setEditing(null);
      setErrorMsg(null);
    },
    onError: (err) => setErrorMsg(parseApiError(err, 'Could not save product.').message),
  });

  const toggleMutation = useMutation({
    mutationFn: ({ id, active }: { id: number; active: boolean }) =>
      toggleAdminProductStatus(id, active),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['admin', 'products'] }),
  });

  const openCreate = () => {
    setEditing(null);
    setSku('');
    setName('');
    setSlug('');
    setBrandId(String(brandsQuery.data?.[0]?.id ?? ''));
    setCategoryId(String(categoriesQuery.data?.[0]?.id ?? ''));
    setPrice('');
    setOriginalPrice('');
    setStockQuantity('15');
    setShortDescription('');
    setDescription('');
    setPrimaryImageUrl('https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600');
    setErrorMsg(null);
    setFormOpen(true);
  };

  const openEdit = (p: AdminProductDto) => {
    setEditing(p);
    setSku(p.sku);
    setName(p.name);
    setSlug(p.slug);
    setBrandId(String(p.brandId));
    setCategoryId(String(p.categoryId));
    setPrice(String(p.price));
    setOriginalPrice(String(p.originalPrice));
    setStockQuantity(String(p.stockQuantity));
    setShortDescription(p.shortDescription);
    setDescription(p.description);
    setPrimaryImageUrl(p.primaryImageUrl);
    setErrorMsg(null);
    setFormOpen(true);
  };

  const onSubmit = (e: FormEvent) => {
    e.preventDefault();
    saveMutation.mutate({
      sku,
      name,
      slug,
      brandId: Number(brandId),
      categoryId: Number(categoryId),
      shortDescription,
      description,
      price: Number(price),
      originalPrice: Number(originalPrice || price),
      stockQuantity: Number(stockQuantity),
      primaryImageUrl,
      active: editing ? editing.active : true,
    });
  };

  const data = productsQuery.data;

  return (
    <AdminLayout title="Products" subtitle="Create, edit, search, and manage storefront product status.">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="relative min-w-[240px] flex-1 max-w-md">
          <Search className="absolute left-3 top-3 h-4 w-4 text-shopzy-muted" aria-hidden="true" />
          <input
            type="search"
            aria-label="Search admin products"
            placeholder="Search by name, SKU, brand, category..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(0);
            }}
            className="w-full rounded-xl border border-shopzy-border bg-shopzy-white py-2.5 pl-9 pr-3 text-xs font-medium text-shopzy-ink focus:border-shopzy-purple focus:outline-none"
          />
        </div>
        <Button size="sm" onClick={openCreate}>
          <Plus className="h-4 w-4" aria-hidden="true" />
          <span>Add Product</span>
        </Button>
      </div>

      {formOpen && (
        <form
          onSubmit={onSubmit}
          className="space-y-4 rounded-3xl border border-shopzy-lilac bg-shopzy-white p-6 shadow-card"
        >
          <div className="flex items-center justify-between">
            <h2 className="text-base font-extrabold text-shopzy-ink">
              {editing ? `Edit Product (${editing.sku})` : 'Create New Product'}
            </h2>
            <button
              type="button"
              onClick={() => setFormOpen(false)}
              className="text-xs font-semibold text-shopzy-muted"
            >
              Cancel
            </button>
          </div>
          {errorMsg && (
            <p className="rounded-xl bg-rose-50 p-3 text-xs font-medium text-rose-700">{errorMsg}</p>
          )}
          <div className="grid gap-3 sm:grid-cols-3">
            <Input label="SKU" value={sku} onChange={(e) => setSku(e.target.value)} required />
            <Input label="Product Name" value={name} onChange={(e) => setName(e.target.value)} required />
            <Input label="Slug" value={slug} onChange={(e) => setSlug(e.target.value)} required />
          </div>
          <div className="grid gap-3 sm:grid-cols-4">
            <Select
              label="Brand"
              value={brandId}
              onChange={(e) => setBrandId(e.target.value)}
              options={(brandsQuery.data ?? []).map((b) => ({ label: b.name, value: String(b.id) }))}
            />
            <Select
              label="Category"
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              options={(categoriesQuery.data ?? []).map((c) => ({
                label: c.parentName ? `${c.parentName} › ${c.name}` : c.name,
                value: String(c.id),
              }))}
            />
            <Input label="Price (₹)" type="number" step="0.01" value={price} onChange={(e) => setPrice(e.target.value)} required />
            <Input label="MRP (₹)" type="number" step="0.01" value={originalPrice} onChange={(e) => setOriginalPrice(e.target.value)} required />
          </div>
          <div className="grid gap-3 sm:grid-cols-3">
            <Input label="Stock Qty" type="number" value={stockQuantity} onChange={(e) => setStockQuantity(e.target.value)} required />
            <Input label="Short Description" value={shortDescription} onChange={(e) => setShortDescription(e.target.value)} required />
            <Input label="Primary Image URL" value={primaryImageUrl} onChange={(e) => setPrimaryImageUrl(e.target.value)} required />
          </div>
          <Input label="Full Description" value={description} onChange={(e) => setDescription(e.target.value)} required />
          <div className="flex gap-2">
            <Button type="submit" size="sm" disabled={saveMutation.isPending}>
              {saveMutation.isPending ? 'Saving...' : editing ? 'Update Product' : 'Create Product'}
            </Button>
          </div>
        </form>
      )}

      {productsQuery.isLoading ? (
        <LoadingState message="Loading products..." />
      ) : (
        <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-shopzy-border text-shopzy-muted">
                <tr>
                  <th className="py-2.5">SKU</th>
                  <th className="py-2.5">Product</th>
                  <th className="py-2.5">Category</th>
                  <th className="py-2.5">Price</th>
                  <th className="py-2.5">Stock</th>
                  <th className="py-2.5">Status</th>
                  <th className="py-2.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-shopzy-border">
                {(data?.content ?? []).map((p) => (
                  <tr key={p.id}>
                    <td className="py-2.5 font-mono font-semibold text-shopzy-muted">{p.sku}</td>
                    <td className="py-2.5 font-bold text-shopzy-ink">{p.name}</td>
                    <td className="py-2.5">{p.categoryName}</td>
                    <td className="py-2.5 font-bold">{formatInr(Number(p.price))}</td>
                    <td className="py-2.5">{p.stockQuantity}</td>
                    <td className="py-2.5">
                      <span
                        className={`rounded-full px-2 py-0.5 text-[10px] font-bold ${
                          p.active ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'
                        }`}
                      >
                        {p.active ? 'ACTIVE' : 'INACTIVE'}
                      </span>
                    </td>
                    <td className="py-2.5 text-right space-x-2">
                      <button
                        type="button"
                        onClick={() => openEdit(p)}
                        className="inline-flex items-center gap-1 font-semibold text-shopzy-purple hover:underline"
                      >
                        <Edit3 className="h-3 w-3" /> Edit
                      </button>
                      <button
                        type="button"
                        onClick={() => toggleMutation.mutate({ id: p.id, active: !p.active })}
                        className="font-semibold text-shopzy-muted hover:text-shopzy-ink"
                      >
                        {p.active ? 'Deactivate' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {data && data.totalPages > 1 && (
            <div className="mt-4 flex items-center justify-between text-xs">
              <Button size="sm" variant="outline" disabled={data.first} onClick={() => setPage((p) => p - 1)}>
                Previous
              </Button>
              <span>Page {data.page + 1} of {data.totalPages} ({data.totalElements} products)</span>
              <Button size="sm" variant="outline" disabled={data.last} onClick={() => setPage((p) => p + 1)}>
                Next
              </Button>
            </div>
          )}
        </div>
      )}
    </AdminLayout>
  );
}

export function AdminCategoriesPage() {
  const queryClient = useQueryClient();
  const [name, setName] = useState('');
  const [slug, setSlug] = useState('');
  const [parentId, setParentId] = useState('');
  const [editing, setEditing] = useState<AdminCategoryDto | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const query = useQuery({ queryKey: ['admin', 'categories'], queryFn: fetchAdminCategories });

  const mutation = useMutation({
    mutationFn: (payload: Record<string, unknown>) =>
      editing ? updateAdminCategory(editing.id, payload) : createAdminCategory(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'categories'] });
      setEditing(null);
      setName('');
      setSlug('');
      setParentId('');
      setErrorMsg(null);
    },
    onError: (err) => setErrorMsg(parseApiError(err, 'Could not save category.').message),
  });

  const startEdit = (c: AdminCategoryDto) => {
    setEditing(c);
    setName(c.name);
    setSlug(c.slug);
    setParentId(c.parentId ? String(c.parentId) : '');
  };

  const onSubmit = (e: FormEvent) => {
    e.preventDefault();
    mutation.mutate({
      name,
      slug,
      parentId: parentId ? Number(parentId) : null,
      active: true,
      displayOrder: 0,
    });
  };

  const categories = query.data ?? [];

  return (
    <AdminLayout title="Categories" subtitle="Manage main departments and subcategories.">
      <form
        onSubmit={onSubmit}
        className="grid gap-3 rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card sm:grid-cols-4 sm:items-end"
      >
        <Input label="Category Name" value={name} onChange={(e) => setName(e.target.value)} required />
        <Input label="Slug" value={slug} onChange={(e) => setSlug(e.target.value)} required />
        <Select
          label="Parent Category"
          value={parentId}
          onChange={(e) => setParentId(e.target.value)}
          options={[
            { label: 'None (Root Category)', value: '' },
            ...categories.filter((c) => !c.parentId).map((c) => ({ label: c.name, value: String(c.id) })),
          ]}
        />
        <Button type="submit" size="md" disabled={mutation.isPending}>
          {editing ? 'Update Category' : 'Add Category'}
        </Button>
        {errorMsg && <p className="sm:col-span-4 text-xs text-rose-600">{errorMsg}</p>}
      </form>

      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card overflow-x-auto">
        <table className="w-full text-left text-xs">
          <thead className="border-b border-shopzy-border text-shopzy-muted">
            <tr>
              <th className="py-2">Name</th>
              <th className="py-2">Slug</th>
              <th className="py-2">Parent</th>
              <th className="py-2">Products</th>
              <th className="py-2 text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-shopzy-border">
            {categories.map((c) => (
              <tr key={c.id}>
                <td className="py-2 font-bold text-shopzy-ink">{c.name}</td>
                <td className="py-2 font-mono text-shopzy-muted">{c.slug}</td>
                <td className="py-2">{c.parentName ?? 'Root'}</td>
                <td className="py-2">{c.productCount}</td>
                <td className="py-2 text-right">
                  <button
                    type="button"
                    onClick={() => startEdit(c)}
                    className="font-semibold text-shopzy-purple hover:underline"
                  >
                    Edit
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </AdminLayout>
  );
}

export function AdminBrandsPage() {
  const queryClient = useQueryClient();
  const [name, setName] = useState('');
  const [slug, setSlug] = useState('');
  const [tagline, setTagline] = useState('');
  const [editing, setEditing] = useState<AdminBrandDto | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const query = useQuery({ queryKey: ['admin', 'brands'], queryFn: fetchAdminBrands });

  const mutation = useMutation({
    mutationFn: (payload: Record<string, unknown>) =>
      editing ? updateAdminBrand(editing.id, payload) : createAdminBrand(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin', 'brands'] });
      setEditing(null);
      setName('');
      setSlug('');
      setTagline('');
      setErrorMsg(null);
    },
    onError: (err) => setErrorMsg(parseApiError(err, 'Could not save brand.').message),
  });

  const onSubmit = (e: FormEvent) => {
    e.preventDefault();
    mutation.mutate({ name, slug, tagline, active: true });
  };

  return (
    <AdminLayout title="Brands" subtitle="Create and edit storefront brand partners.">
      <form
        onSubmit={onSubmit}
        className="grid gap-3 rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card sm:grid-cols-4 sm:items-end"
      >
        <Input label="Brand Name" value={name} onChange={(e) => setName(e.target.value)} required />
        <Input label="Slug" value={slug} onChange={(e) => setSlug(e.target.value)} required />
        <Input label="Tagline" value={tagline} onChange={(e) => setTagline(e.target.value)} />
        <Button type="submit" disabled={mutation.isPending}>
          {editing ? 'Update Brand' : 'Add Brand'}
        </Button>
        {errorMsg && <p className="sm:col-span-4 text-xs text-rose-600">{errorMsg}</p>}
      </form>

      <div className="rounded-3xl border border-shopzy-border bg-shopzy-white p-5 shadow-card overflow-x-auto">
        <table className="w-full text-left text-xs">
          <thead className="border-b border-shopzy-border text-shopzy-muted">
            <tr>
              <th className="py-2">Brand</th>
              <th className="py-2">Slug</th>
              <th className="py-2">Tagline</th>
              <th className="py-2">Products</th>
              <th className="py-2 text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-shopzy-border">
            {(query.data ?? []).map((b) => (
              <tr key={b.id}>
                <td className="py-2 font-bold text-shopzy-ink">{b.name}</td>
                <td className="py-2 font-mono text-shopzy-muted">{b.slug}</td>
                <td className="py-2 text-shopzy-muted">{b.tagline ?? '—'}</td>
                <td className="py-2">{b.productCount}</td>
                <td className="py-2 text-right">
                  <button
                    type="button"
                    onClick={() => {
                      setEditing(b);
                      setName(b.name);
                      setSlug(b.slug);
                      setTagline(b.tagline ?? '');
                    }}
                    className="font-semibold text-shopzy-purple hover:underline"
                  >
                    Edit
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </AdminLayout>
  );
}
