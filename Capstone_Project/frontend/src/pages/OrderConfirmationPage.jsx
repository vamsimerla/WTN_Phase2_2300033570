import React, { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { CheckCircle2, AlertTriangle } from 'lucide-react';
import { orderApi } from '../api/client';
import { formatCurrency } from '../utils/format';

export default function OrderConfirmationPage() {
  const { id } = useParams();
  const location = useLocation();
  const [order, setOrder] = useState(location.state?.order || null);

  useEffect(() => {
    if (!order && id) {
      orderApi.getById(id).then(setOrder).catch(() => {});
    }
  }, [id, order]);

  if (!order) return <div className="container section"><div className="skeleton" style={{ height: 260 }} /></div>;

  const failed = order.paymentStatus === 'FAILED' || order.status === 'PAYMENT_FAILED';

  return (
    <div className="container section">
      <div className="panel" style={{ maxWidth: 680, margin: '0 auto', padding: 40, textAlign: 'center' }}>
        {failed ? (
          <AlertTriangle size={52} color="#9f3628" style={{ margin: '0 auto 14px' }} />
        ) : (
          <CheckCircle2 size={52} color="#21573f" style={{ margin: '0 auto 14px' }} />
        )}
        <span className="eyebrow">{failed ? 'Payment Declined (Simulated)' : 'Order Confirmed'}</span>
        <h1 style={{ fontSize: 38, color: 'var(--forest)', marginBottom: 10 }}>
          {failed ? 'We could not process payment' : 'Thank you for your order'}
        </h1>
        <p style={{ color: 'var(--ink-muted)', marginBottom: 24 }}>
          Order <strong>{order.orderNumber}</strong> · Reference: <code>{order.paymentReference || 'N/A'}</code>
        </p>

        <div style={{ textAlign: 'left', borderTop: '1px solid var(--border)', borderBottom: '1px solid var(--border)', padding: '18px 0', marginBottom: 24 }}>
          {order.items?.map((item) => (
            <div key={item.id || item.productId} style={{ display: 'flex', justifyContent: 'space-between', padding: '6px 0', fontSize: 14 }}>
              <span>{item.productName} × {item.quantity}</span>
              <strong>{formatCurrency(item.lineTotal)}</strong>
            </div>
          ))}
          <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 12, fontSize: 18, fontWeight: 600, color: 'var(--forest)' }}>
            <span>Total</span><span>{formatCurrency(order.totalAmount)}</span>
          </div>
        </div>

        <div style={{ display: 'flex', justifyContent: 'center', gap: 12, flexWrap: 'wrap' }}>
          <Link to="/orders" className="btn btn-primary">Track Order Status</Link>
          <Link to="/shop" className="btn btn-outline">Continue Shopping</Link>
        </div>
      </div>
    </div>
  );
}
