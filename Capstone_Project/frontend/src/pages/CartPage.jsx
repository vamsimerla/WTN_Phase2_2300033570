import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShoppingBag, Trash2, ArrowRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useStore } from '../context/StoreContext';
import { formatCurrency, resolveImage } from '../utils/format';

export default function CartPage() {
  const { user } = useAuth();
  const { cart, updateCartQty, removeFromCart } = useStore();
  const navigate = useNavigate();

  const subtotal = Number(cart.subtotal || 0);
  const tax = Math.round(subtotal * 0.18 * 100) / 100;
  const shipping = subtotal >= 5000 || subtotal === 0 ? 0 : 199;
  const total = subtotal + tax + shipping;

  if (!user) {
    return (
      <div className="container section">
        <div className="empty-state">
          <ShoppingBag size={36} color="#1b3b2f" style={{ margin: '0 auto' }} />
          <h3>Sign in to view your bag</h3>
          <p>Your NovaCart shopping bag is saved across sessions inside our CartService microservice.</p>
          <Link to="/login" className="btn btn-primary">Sign In</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container section-tight">
      <div className="section-header" style={{ marginBottom: 24 }}>
        <div>
          <span className="eyebrow">Your Selection</span>
          <h1 className="section-title">Shopping Bag</h1>
        </div>
      </div>

      {cart.items.length === 0 ? (
        <div className="empty-state">
          <ShoppingBag size={36} color="#1b3b2f" style={{ margin: '0 auto' }} />
          <h3>Your bag is currently empty</h3>
          <p>Explore our curated collection of home, tech, kitchen, and wellness essentials.</p>
          <Link to="/shop" className="btn btn-primary">Explore Collection</Link>
        </div>
      ) : (
        <div className="grid" style={{ gridTemplateColumns: 'minmax(0, 1.7fr) minmax(300px, 1fr)', gap: 32, alignItems: 'start' }}>
          <div className="panel" style={{ padding: 0, overflow: 'hidden' }}>
            {cart.items.map((item, idx) => (
              <div
                key={item.productId}
                style={{
                  display: 'flex', gap: 18, padding: 20, alignItems: 'center',
                  borderBottom: idx < cart.items.length - 1 ? '1px solid var(--border)' : 'none',
                  flexWrap: 'wrap',
                }}
              >
                <img
                  src={resolveImage(item.imageUrl, idx)}
                  alt={item.productName}
                  style={{ width: 88, height: 88, borderRadius: 6, objectFit: 'cover', border: '1px solid var(--border)' }}
                />
                <div style={{ flex: '1 1 200px' }}>
                  <Link to={`/products/${item.productId}`} style={{ fontFamily: 'var(--font-display)', fontSize: 22, fontWeight: 600, color: 'var(--forest)' }}>
                    {item.productName}
                  </Link>
                  <div style={{ fontSize: 12, color: 'var(--ink-subtle)' }}>SKU: {item.productSku}</div>
                  <div style={{ fontSize: 14, fontWeight: 600, marginTop: 4 }}>{formatCurrency(item.unitPrice)}</div>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', border: '1px solid var(--border-strong)', borderRadius: 4, background: '#fff' }}>
                  <button type="button" className="btn btn-ghost btn-sm" aria-label="Decrease quantity" onClick={() => updateCartQty(item.productId, item.quantity - 1)}>−</button>
                  <span style={{ padding: '0 12px', fontWeight: 600 }}>{item.quantity}</span>
                  <button type="button" className="btn btn-ghost btn-sm" aria-label="Increase quantity" onClick={() => updateCartQty(item.productId, item.quantity + 1)}>+</button>
                </div>
                <div style={{ minWidth: 96, textAlign: 'right', fontWeight: 600 }}>
                  {formatCurrency(Number(item.unitPrice) * item.quantity)}
                </div>
                <button type="button" className="icon-btn" aria-label={`Remove ${item.productName}`} onClick={() => removeFromCart(item.productId)}>
                  <Trash2 size={16} color="#9f3628" />
                </button>
              </div>
            ))}
          </div>

          <aside className="panel">
            <h3 style={{ fontSize: 26, color: 'var(--forest)', marginBottom: 18 }}>Order Summary</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10, fontSize: 14, marginBottom: 20 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}><span>Subtotal ({cart.totalQuantity} items)</span><span>{formatCurrency(subtotal)}</span></div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}><span>Estimated GST (18%)</span><span>{formatCurrency(tax)}</span></div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}><span>Shipping</span><span>{shipping === 0 ? 'Complimentary' : formatCurrency(shipping)}</span></div>
              <hr style={{ border: 'none', borderTop: '1px solid var(--border)', margin: '6px 0' }} />
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 18, fontWeight: 600, color: 'var(--forest)' }}>
                <span>Total</span><span>{formatCurrency(total)}</span>
              </div>
            </div>
            <button type="button" className="btn btn-primary btn-block btn-lg" onClick={() => navigate('/checkout')}>
              Proceed to Checkout <ArrowRight size={16} />
            </button>
            <p style={{ fontSize: 12, color: 'var(--ink-subtle)', marginTop: 12, textAlign: 'center' }}>
              Academic demo: checkout uses simulated payment only.
            </p>
          </aside>
        </div>
      )}
    </div>
  );
}
