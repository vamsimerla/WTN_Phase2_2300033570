import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Search, SlidersHorizontal } from 'lucide-react';
import { catalogApi } from '../api/client';
import ProductCard from '../components/ProductCard';

export default function ShopPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [categories, setCategories] = useState([]);
  const [products, setProducts] = useState([]);
  const [pageInfo, setPageInfo] = useState({ totalElements: 0, totalPages: 1, number: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [q, setQ] = useState(searchParams.get('q') || '');
  const [category, setCategory] = useState(searchParams.get('category') || 'all');
  const [sort, setSort] = useState(searchParams.get('sort') || 'newest');
  const [page, setPage] = useState(0);

  useEffect(() => {
    catalogApi.listCategories().then(setCategories).catch(() => {});
  }, []);

  useEffect(() => {
    const paramCat = searchParams.get('category');
    if (paramCat) setCategory(paramCat);
  }, [searchParams]);

  useEffect(() => {
    setLoading(true);
    setError('');
    catalogApi
      .listProducts({
        q: q.trim() || undefined,
        category: category !== 'all' ? category : undefined,
        sort,
        page,
        size: 8,
      })
      .then((res) => {
        setProducts(res.content || []);
        setPageInfo({
          totalElements: res.totalElements || 0,
          totalPages: res.totalPages || 1,
          number: res.number || 0,
        });
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [q, category, sort, page]);

  const applyCategory = (slug) => {
    setCategory(slug);
    setPage(0);
    setSearchParams(slug === 'all' ? {} : { category: slug });
  };

  return (
    <div className="container section-tight">
      <div className="section-header" style={{ marginBottom: 24 }}>
        <div>
          <span className="eyebrow">The Collection</span>
          <h1 className="section-title">Shop NovaCart</h1>
          <p className="section-subtitle">
            {pageInfo.totalElements} thoughtfully curated items available across five disciplines.
          </p>
        </div>
      </div>

      <div className="panel" style={{ marginBottom: 28, display: 'flex', flexWrap: 'wrap', gap: 14, alignItems: 'center', justifyContent: 'space-between' }}>
        <div style={{ position: 'relative', flex: '1 1 260px' }}>
          <Search size={16} style={{ position: 'absolute', left: 12, top: '50%', transform: 'translateY(-50%)', color: 'var(--ink-subtle)' }} />
          <input
            type="search"
            className="input"
            style={{ paddingLeft: 38 }}
            placeholder="Search products, brands, or SKU..."
            aria-label="Search products"
            value={q}
            onChange={(e) => { setQ(e.target.value); setPage(0); }}
          />
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
          <SlidersHorizontal size={15} style={{ color: 'var(--ink-muted)' }} />
          <select
            className="select"
            style={{ width: 'auto', minWidth: 180 }}
            aria-label="Filter by category"
            value={category}
            onChange={(e) => applyCategory(e.target.value)}
          >
            <option value="all">All Categories</option>
            {categories.map((c) => (
              <option key={c.id} value={c.slug}>{c.name}</option>
            ))}
          </select>

          <select
            className="select"
            style={{ width: 'auto', minWidth: 170 }}
            aria-label="Sort products"
            value={sort}
            onChange={(e) => { setSort(e.target.value); setPage(0); }}
          >
            <option value="newest">Sort: Newest</option>
            <option value="price_asc">Price: Low to High</option>
            <option value="price_desc">Price: High to Low</option>
            <option value="rating">Top Rated</option>
            <option value="name">Name: A to Z</option>
          </select>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <div className="grid grid-4">
          {[0, 1, 2, 3, 4, 5, 6, 7].map((i) => <div key={i} className="skeleton" style={{ height: 360 }} />)}
        </div>
      ) : products.length === 0 ? (
        <div className="empty-state">
          <h3>No matching items found</h3>
          <p>Try clearing your search term or exploring another category collection.</p>
          <button type="button" className="btn btn-outline" onClick={() => { setQ(''); applyCategory('all'); }}>
            Reset Filters
          </button>
        </div>
      ) : (
        <>
          <div className="grid grid-4">
            {products.map((prod, idx) => <ProductCard key={prod.id} product={prod} index={idx} />)}
          </div>

          {pageInfo.totalPages > 1 && (
            <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', gap: 12, marginTop: 40 }}>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                disabled={page === 0}
                onClick={() => setPage((p) => p - 1)}
              >
                Previous
              </button>
              <span style={{ fontSize: 13, color: 'var(--ink-muted)' }}>
                Page {pageInfo.number + 1} of {pageInfo.totalPages}
              </span>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                disabled={pageInfo.number + 1 >= pageInfo.totalPages}
                onClick={() => setPage((p) => p + 1)}
              >
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
