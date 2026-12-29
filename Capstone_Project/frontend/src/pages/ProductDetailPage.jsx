import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, Heart, ShoppingBag, Star, CheckCircle2 } from 'lucide-react';
import { catalogApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useStore } from '../context/StoreContext';
import { formatCurrency, formatDate, resolveImage, statusBadgeClass } from '../utils/format';

export default function ProductDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const { addToCart, toggleWishlist, wishlistIds, notify } = useStore();
  const [product, setProduct] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [qty, setQty] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [reviewForm, setReviewForm] = useState({ rating: 5, title: '', comment: '' });
  const [submitting, setSubmitting] = useState(false);

  const loadData = () => {
    setLoading(true);
    Promise.all([catalogApi.getProduct(id), catalogApi.getReviews(id)])
      .then(([p, r]) => {
        setProduct(p);
        setReviews(r);
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadData();
  }, [id]);

  const submitReview = async (e) => {
    e.preventDefault();
    if (!user) {
      notify('Please sign in to submit a review.', 'error');
      return;
    }
    setSubmitting(true);
    try {
      await catalogApi.addReview(id, {
        authUserId: user.id,
        reviewerName: user.fullName,
        rating: Number(reviewForm.rating),
        title: reviewForm.title,
        comment: reviewForm.comment,
      });
      setReviewForm({ rating: 5, title: '', comment: '' });
      notify('Thank you! Your review has been published.');
      loadData();
    } catch (err) {
      notify(err.message, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="container section-tight">
        <div className="grid grid-2">
          <div className="skeleton" style={{ height: 480 }} />
          <div className="skeleton" style={{ height: 480 }} />
        </div>
      </div>
    );
  }
  if (error || !product) {
    return (
      <div className="container section">
        <div className="empty-state">
          <h3>Product Not Found</h3>
          <p>{error || 'This item is no longer available.'}</p>
          <Link to="/shop" className="btn btn-primary">Back to Shop</Link>
        </div>
      </div>
    );
  }

  const wished = wishlistIds.includes(product.id);
  const inStock = (product.stockQuantity ?? 0) > 0;

  return (
    <div className="container section-tight">
      <Link to="/shop" className="btn btn-ghost btn-sm" style={{ marginBottom: 18 }}>
        <ArrowLeft size={15} /> Back to Collection
      </Link>

      <div className="grid grid-2" style={{ gap: 48, alignItems: 'start' }}>
        <div style={{ borderRadius: 'var(--radius-md)', overflow: 'hidden', border: '1px solid var(--border)', background: 'var(--ivory-deep)' }}>
          <img src={resolveImage(product.imageUrl, Number(product.id))} alt={product.name} style={{ width: '100%', aspectRatio: '1/1', objectFit: 'cover' }} />
        </div>

        <div>
          <span className="eyebrow">{product.brand} · {product.category?.name}</span>
          <h1 style={{ fontSize: 'clamp(2.2rem, 3.6vw, 3.2rem)', color: 'var(--forest)', marginBottom: 12 }}>
            {product.name}
          </h1>

          <div style={{ display: 'flex', alignItems: 'center', gap: 14, marginBottom: 20, flexWrap: 'wrap' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
              {[1, 2, 3, 4, 5].map((n) => (
                <Star key={n} size={15} fill={n <= Math.round(product.ratingAvg || 5) ? '#b89352' : 'none'} stroke="#b89352" />
              ))}
              <span style={{ fontSize: 13, marginLeft: 6, color: 'var(--ink-muted)' }}>
                {Number(product.ratingAvg || 0).toFixed(1)} ({product.reviewCount || 0} reviews)
              </span>
            </div>
            <span className={statusBadgeClass(inStock ? (product.stockQuantity <= 8 ? 'LOW_STOCK' : 'IN_STOCK') : 'OUT_OF_STOCK')}>
              {inStock ? `${product.stockQuantity} in stock` : 'Out of stock'}
            </span>
          </div>

          <div style={{ display: 'flex', alignItems: 'baseline', gap: 12, marginBottom: 22 }}>
            <span style={{ fontSize: 28, fontWeight: 600, color: 'var(--forest)' }}>{formatCurrency(product.price)}</span>
            {product.compareAtPrice && Number(product.compareAtPrice) > Number(product.price) && (
              <span style={{ fontSize: 17, color: 'var(--ink-subtle)', textDecoration: 'line-through' }}>
                {formatCurrency(product.compareAtPrice)}
              </span>
            )}
          </div>

          <p style={{ color: 'var(--ink-muted)', marginBottom: 24 }}>{product.description || product.shortDescription}</p>
          <p style={{ fontSize: 12, color: 'var(--ink-subtle)', marginBottom: 24 }}>SKU: {product.sku}</p>

          <div style={{ display: 'flex', gap: 12, alignItems: 'center', flexWrap: 'wrap' }}>
            <div style={{ display: 'flex', alignItems: 'center', border: '1px solid var(--border-strong)', borderRadius: 4, background: '#fff' }}>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => setQty((q) => Math.max(1, q - 1))}>−</button>
              <span style={{ padding: '0 14px', fontWeight: 600 }}>{qty}</span>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => setQty((q) => Math.min(product.stockQuantity || 10, q + 1))}>+</button>
            </div>
            <button
              type="button"
              className="btn btn-primary btn-lg"
              disabled={!inStock}
              onClick={() => addToCart(product, qty)}
              style={{ flex: '1 1 200px' }}
            >
              <ShoppingBag size={16} /> {inStock ? 'Add to Shopping Bag' : 'Currently Unavailable'}
            </button>
            <button
              type="button"
              className="btn btn-outline btn-lg"
              aria-label="Toggle wishlist"
              onClick={() => toggleWishlist(product)}
            >
              <Heart size={17} fill={wished ? 'currentColor' : 'none'} />
            </button>
          </div>
        </div>
      </div>

      {/* Reviews */}
      <section style={{ marginTop: 64, paddingTop: 40, borderTop: '1px solid var(--border)' }}>
        <div className="grid grid-2" style={{ gap: 40, alignItems: 'start' }}>
          <div>
            <span className="eyebrow">Verified Impressions</span>
            <h2 className="section-title" style={{ marginBottom: 20 }}>Customer Reviews ({reviews.length})</h2>
            {reviews.length === 0 ? (
              <p style={{ color: 'var(--ink-muted)' }}>No reviews yet. Be the first to share your thoughts.</p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
                {reviews.map((r) => (
                  <div key={r.id} className="panel" style={{ padding: 18 }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
                      <strong>{r.title || 'Customer Review'}</strong>
                      <span style={{ fontSize: 12, color: 'var(--ink-subtle)' }}>{formatDate(r.createdAt)}</span>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 8 }}>
                      {[1, 2, 3, 4, 5].map((n) => (
                        <Star key={n} size={13} fill={n <= r.rating ? '#b89352' : 'none'} stroke="#b89352" />
                      ))}
                      <span style={{ fontSize: 12, color: 'var(--success)', display: 'inline-flex', alignItems: 'center', gap: 4, marginLeft: 8 }}>
                        <CheckCircle2 size={13} /> {r.reviewerName}
                      </span>
                    </div>
                    <p style={{ margin: 0, color: 'var(--ink-muted)', fontSize: 14 }}>{r.comment}</p>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="panel">
            <h3 style={{ fontSize: 26, color: 'var(--forest)', marginBottom: 14 }}>Write a Review</h3>
            <form onSubmit={submitReview}>
              <div className="field">
                <label htmlFor="rating">Rating</label>
                <select id="rating" className="select" value={reviewForm.rating} onChange={(e) => setReviewForm({ ...reviewForm, rating: e.target.value })}>
                  <option value="5">5 — Exceptional</option>
                  <option value="4">4 — Very Good</option>
                  <option value="3">3 — Satisfactory</option>
                  <option value="2">2 — Needs Improvement</option>
                  <option value="1">1 — Poor</option>
                </select>
              </div>
              <div className="field">
                <label htmlFor="rtitle">Headline</label>
                <input id="rtitle" className="input" required value={reviewForm.title} onChange={(e) => setReviewForm({ ...reviewForm, title: e.target.value })} placeholder="Summarize your experience" />
              </div>
              <div className="field">
                <label htmlFor="rcomment">Review</label>
                <textarea id="rcomment" className="textarea" required value={reviewForm.comment} onChange={(e) => setReviewForm({ ...reviewForm, comment: e.target.value })} placeholder="What stood out about craftsmanship, fit, or performance?" />
              </div>
              <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
                {submitting ? 'Publishing...' : 'Submit Review'}
              </button>
            </form>
          </div>
        </div>
      </section>
    </div>
  );
}
