import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, Pencil, Trash2 } from 'lucide-react';
import { catalogApi } from '../../api/client';
import { useStore } from '../../context/StoreContext';
import { formatCurrency } from '../../utils/format';

const EMPTY = {
  sku: '', name: '', shortDescription: '', description: '',
  price: '', compareAtPrice: '', imageUrl: '/images/ceramic-pour-over.jpg',
  categoryId: 1, brand: '', stockQuantity: 20, featured: false, active: true,
};

export default function AdminProductsPage() {
  const { notify } = useStore();
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);

  const load = () => {
    catalogApi.listProducts({ size: 50, activeOnly: false }).then((r) => setProducts(r.content || [])).catch(() => {});
    catalogApi.listCategories().then((cats) => {
      setCategories(cats);
      if (cats.length > 0 && !editingId) setForm((f) => ({ ...f, categoryId: f.categoryId || cats[0].id }));
    }).catch(() => {});
  };

  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    const payload = {
      ...form,
      price: Number(form.price),
      compareAtPrice: form.compareAtPrice ? Number(form.compareAtPrice) : null,
      categoryId: Number(form.categoryId),
      stockQuantity: Number(form.stockQuantity),
    };
    try {
      if (editingId) {
        await catalogApi.updateProduct(editingId, payload);
        notify('Product updated.');
      } else {
        await catalogApi.createProduct(payload);
        notify('Product created.');
      }
      setForm(EMPTY);
      setEditingId(null);
      load();
    } catch (err) { notify(err.message, 'error'); }
  };

  const edit = (p) => {
    setEditingId(p.id);
    setForm({
      sku: p.sku, name: p.name, shortDescription: p.shortDescription || '', description: p.description || '',
      price: p.price, compareAtPrice: p.compareAtPrice || '', imageUrl: p.imageUrl || '/images/ceramic-pour-over.jpg',
      categoryId: p.category?.id || 1, brand: p.brand || '', stockQuantity: p.stockQuantity ?? 0,
      featured: !!p.featured, active: p.active !== false,
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const remove = async (id) => {
    try {
      await catalogApi.deleteProduct(id);
      notify('Product deleted.');
      load();
    } catch (err) { notify(err.message, 'error'); }
  };

  return (
    <div className="container section-tight">
      <Link to="/admin" className="btn btn-ghost btn-sm" style={{ marginBottom: 14 }}><ArrowLeft size={15} /> Admin Dashboard</Link>
      <h1 className="section-title" style={{ marginBottom: 22 }}>Product Management</h1>

      <div className="panel" style={{ marginBottom: 28 }}>
        <h3 style={{ fontSize: 22, color: 'var(--forest)', marginBottom: 14 }}>{editingId ? 'Edit Product' : 'Add New Product'}</h3>
        <form onSubmit={submit}>
          <div className="form-row">
            <div className="field"><label>SKU</label><input className="input" required value={form.sku} onChange={(e) => setForm({ ...form, sku: e.target.value })} placeholder="NC-HL-005" /></div>
            <div className="field"><label>Product Name</label><input className="input" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></div>
          </div>
          <div className="form-row">
            <div className="field"><label>Brand</label><input className="input" value={form.brand} onChange={(e) => setForm({ ...form, brand: e.target.value })} /></div>
            <div className="field">
              <label>Category</label>
              <select className="select" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })}>
                {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </div>
          </div>
          <div className="form-row">
            <div className="field"><label>Price (INR)</label><input type="number" step="0.01" className="input" required value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} /></div>
            <div className="field"><label>Stock Quantity</label><input type="number" className="input" required value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })} /></div>
          </div>
          <div className="field"><label>Image URL (local /images/... or https://...)</label><input className="input" value={form.imageUrl} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} /></div>
          <div className="field"><label>Short Description</label><input className="input" value={form.shortDescription} onChange={(e) => setForm({ ...form, shortDescription: e.target.value })} /></div>
          <div style={{ display: 'flex', gap: 18, marginBottom: 16, fontSize: 14 }}>
            <label><input type="checkbox" checked={form.featured} onChange={(e) => setForm({ ...form, featured: e.target.checked })} /> Featured</label>
            <label><input type="checkbox" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} /> Active</label>
          </div>
          <div style={{ display: 'flex', gap: 10 }}>
            <button type="submit" className="btn btn-primary">{editingId ? 'Save Changes' : 'Create Product'}</button>
            {editingId && <button type="button" className="btn btn-outline" onClick={() => { setEditingId(null); setForm(EMPTY); }}>Cancel</button>}
          </div>
        </form>
      </div>

      <div className="table-wrap">
        <table>
          <thead><tr><th>SKU</th><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            {products.map((p) => (
              <tr key={p.id}>
                <td><code>{p.sku}</code></td>
                <td><strong>{p.name}</strong></td>
                <td>{p.category?.name}</td>
                <td>{formatCurrency(p.price)}</td>
                <td>{p.stockQuantity}</td>
                <td><span className={p.active ? 'pill pill-success' : 'pill pill-danger'}>{p.active ? 'Active' : 'Hidden'}</span></td>
                <td>
                  <div style={{ display: 'flex', gap: 6 }}>
                    <button type="button" className="icon-btn" aria-label={`Edit ${p.name}`} onClick={() => edit(p)}><Pencil size={15} /></button>
                    <button type="button" className="icon-btn" aria-label={`Delete ${p.name}`} onClick={() => remove(p.id)}><Trash2 size={15} color="#9f3628" /></button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
