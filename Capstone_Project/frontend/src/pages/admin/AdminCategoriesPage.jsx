import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, Trash2 } from 'lucide-react';
import { catalogApi } from '../../api/client';
import { useStore } from '../../context/StoreContext';

export default function AdminCategoriesPage() {
  const { notify } = useStore();
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({ name: '', slug: '', description: '', imageUrl: '/images/editorial-craft.jpg', active: true });

  const load = () => { catalogApi.listCategories().then(setCategories).catch(() => {}); };
  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    try {
      await catalogApi.createCategory(form);
      setForm({ name: '', slug: '', description: '', imageUrl: '/images/editorial-craft.jpg', active: true });
      notify('Category added.');
      load();
    } catch (err) { notify(err.message, 'error'); }
  };

  return (
    <div className="container section-tight">
      <Link to="/admin" className="btn btn-ghost btn-sm" style={{ marginBottom: 14 }}><ArrowLeft size={15} /> Admin Dashboard</Link>
      <h1 className="section-title" style={{ marginBottom: 22 }}>Category Management</h1>

      <div className="panel" style={{ marginBottom: 24 }}>
        <form onSubmit={submit}>
          <div className="form-row">
            <div className="field"><label>Category Name</label><input className="input" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></div>
            <div className="field"><label>Slug (optional)</label><input className="input" value={form.slug} onChange={(e) => setForm({ ...form, slug: e.target.value })} placeholder="auto-generated" /></div>
          </div>
          <div className="field"><label>Description</label><input className="input" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></div>
          <button type="submit" className="btn btn-primary">Add Category</button>
        </form>
      </div>

      <div className="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>Name</th><th>Slug</th><th>Description</th><th>Action</th></tr></thead>
          <tbody>
            {categories.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td>
                <td><strong>{c.name}</strong></td>
                <td><code>{c.slug}</code></td>
                <td>{c.description}</td>
                <td>
                  <button type="button" className="icon-btn" aria-label={`Delete ${c.name}`} onClick={() => catalogApi.deleteCategory(c.id).then(load).catch((err) => notify(err.message, 'error'))}>
                    <Trash2 size={15} color="#9f3628" />
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
