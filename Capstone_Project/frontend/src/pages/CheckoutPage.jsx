import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShieldCheck, Lock } from 'lucide-react';
import { orderApi, userApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useStore } from '../context/StoreContext';
import { formatCurrency } from '../utils/format';

export default function CheckoutPage() {
  const { user } = useAuth();
  const { cart, refreshCart, notify } = useStore();
  const navigate = useNavigate();
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    shippingRecipient: user?.fullName || '',
    shippingPhone: '+91 98765 43210',
    shippingLine1: '',
    shippingLine2: '',
    shippingCity: 'Hyderabad',
    shippingState: 'Telangana',
    shippingPostalCode: '500034',
    paymentMethod: 'SIMULATED_CARD',
    paymentDetails: 'VISA **** 4242',
    notes: '',
  });

  useEffect(() => {
    if (!user?.id) return;
    userApi.getAddresses(user.id).then((list) => {
      if (list.length > 0) {
        const a = list[0];
        setForm((f) => ({
          ...f,
          shippingRecipient: a.recipientName,
          shippingPhone: a.phone,
          shippingLine1: a.line1,
          shippingLine2: a.line2 || '',
          shippingCity: a.city,
          shippingState: a.state,
          shippingPostalCode: a.postalCode,
        }));
      }
    }).catch(() => {});
  }, [user?.id]);

  const subtotal = Number(cart.subtotal || 0);
  const tax = Math.round(subtotal * 0.18 * 100) / 100;
  const shipping = subtotal >= 5000 || subtotal === 0 ? 0 : 199;
  const total = subtotal + tax + shipping;

  const placeOrder = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const order = await orderApi.place({
        authUserId: user.id,
        customerName: user.fullName,
        customerEmail: user.email,
        ...form,
        shippingCountry: 'India',
        items: cart.items.map((i) => ({
          productId: i.productId,
          productName: i.productName,
          productSku: i.productSku,
          imageUrl: i.imageUrl,
          unitPrice: Number(i.unitPrice),
          quantity: i.quantity,
        })),
      });
      await refreshCart();
      notify(`Order ${order.orderNumber} placed!`);
      navigate(`/order-confirmation/${order.id}`, { state: { order } });
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  if (cart.items.length === 0) {
    return (
      <div className="container section">
        <div className="empty-state">
          <h3>Your bag is empty</h3>
          <p>Add products before proceeding to simulated checkout.</p>
          <Link to="/shop" className="btn btn-primary">Shop Collection</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container section-tight">
      <div className="section-header" style={{ marginBottom: 24 }}>
        <div>
          <span className="eyebrow">Academic Demonstration Checkout</span>
          <h1 className="section-title">Checkout</h1>
        </div>
      </div>

      <div className="alert alert-info" style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
        <ShieldCheck size={18} />
        <span><strong>Simulated Payment Mode:</strong> No real money is charged. Enter details ending in <code>0000</code> to test a simulated payment decline.</span>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <form onSubmit={placeOrder} className="grid" style={{ gridTemplateColumns: 'minmax(0, 1.6fr) minmax(300px, 1fr)', gap: 32, alignItems: 'start' }}>
        <div className="panel">
          <h3 style={{ fontSize: 24, color: 'var(--forest)', marginBottom: 16 }}>Shipping Address</h3>
          <div className="form-row">
            <div className="field"><label>Recipient Name</label><input className="input" required value={form.shippingRecipient} onChange={(e) => setForm({ ...form, shippingRecipient: e.target.value })} /></div>
            <div className="field"><label>Phone Number</label><input className="input" required value={form.shippingPhone} onChange={(e) => setForm({ ...form, shippingPhone: e.target.value })} /></div>
          </div>
          <div className="field"><label>Address Line 1</label><input className="input" required value={form.shippingLine1} onChange={(e) => setForm({ ...form, shippingLine1: e.target.value })} placeholder="House / Flat, Street" /></div>
          <div className="field"><label>Address Line 2 (optional)</label><input className="input" value={form.shippingLine2} onChange={(e) => setForm({ ...form, shippingLine2: e.target.value })} /></div>
          <div className="form-row">
            <div className="field"><label>City</label><input className="input" required value={form.shippingCity} onChange={(e) => setForm({ ...form, shippingCity: e.target.value })} /></div>
            <div className="field"><label>State</label><input className="input" required value={form.shippingState} onChange={(e) => setForm({ ...form, shippingState: e.target.value })} /></div>
          </div>
          <div className="field"><label>Postal Code</label><input className="input" required value={form.shippingPostalCode} onChange={(e) => setForm({ ...form, shippingPostalCode: e.target.value })} /></div>

          <h3 style={{ fontSize: 24, color: 'var(--forest)', margin: '24px 0 14px' }}>Simulated Payment</h3>
          <div className="field">
            <label>Payment Method</label>
            <select className="select" value={form.paymentMethod} onChange={(e) => setForm({ ...form, paymentMethod: e.target.value })}>
              <option value="SIMULATED_CARD">Simulated Credit / Debit Card</option>
              <option value="SIMULATED_UPI">Simulated UPI</option>
              <option value="SIMULATED_NET_BANKING">Simulated Net Banking</option>
              <option value="CASH_ON_DELIVERY">Cash on Delivery</option>
            </select>
          </div>
          <div className="field">
            <label>Mock Card / UPI Reference (non-real)</label>
            <input className="input" value={form.paymentDetails} onChange={(e) => setForm({ ...form, paymentDetails: e.target.value })} placeholder="VISA **** 4242 or demo@upi-sim" />
          </div>
          <div className="field">
            <label>Delivery Notes (optional)</label>
            <textarea className="textarea" value={form.notes} onChange={(e) => setForm({ ...form, notes: e.target.value })} />
          </div>
        </div>

        <aside className="panel">
          <h3 style={{ fontSize: 24, color: 'var(--forest)', marginBottom: 14 }}>Order Summary</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginBottom: 16 }}>
            {cart.items.map((i) => (
              <div key={i.productId} style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13 }}>
                <span>{i.productName} × {i.quantity}</span>
                <span>{formatCurrency(Number(i.unitPrice) * i.quantity)}</span>
              </div>
            ))}
          </div>
          <hr style={{ border: 'none', borderTop: '1px solid var(--border)', margin: '12px 0' }} />
          <div style={{ display: 'flex', flexDirection: 'column', gap: 8, fontSize: 14 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}><span>Subtotal</span><span>{formatCurrency(subtotal)}</span></div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}><span>GST (18%)</span><span>{formatCurrency(tax)}</span></div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}><span>Shipping</span><span>{shipping === 0 ? 'Complimentary' : formatCurrency(shipping)}</span></div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 19, fontWeight: 600, color: 'var(--forest)', marginTop: 8 }}>
              <span>Total</span><span>{formatCurrency(total)}</span>
            </div>
          </div>
          <button type="submit" className="btn btn-primary btn-block btn-lg" disabled={submitting} style={{ marginTop: 20 }}>
            <Lock size={15} /> {submitting ? 'Placing Order...' : 'Complete Simulated Order'}
          </button>
        </aside>
      </form>
    </div>
  );
}
