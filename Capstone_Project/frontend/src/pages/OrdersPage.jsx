import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Package, MapPin } from 'lucide-react';
import { orderApi, deliveryApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { formatCurrency, formatDate, statusBadgeClass } from '../utils/format';

export default function OrdersPage() {
  const { user } = useAuth();
  const [orders, setOrders] = useState([]);
  const [trackingMap, setTrackingMap] = useState({});
  const [loading, setLoading] = useState(true);
  const [expandedId, setExpandedId] = useState(null);

  useEffect(() => {
    if (!user?.id) { setLoading(false); return; }
    orderApi.byUser(user.id)
      .then((list) => {
        setOrders(list);
        if (list.length > 0) loadTracking(list[0].id);
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [user?.id]);

  const loadTracking = (orderId) => {
    setExpandedId(orderId);
    if (trackingMap[orderId]) return;
    deliveryApi.byOrder(orderId)
      .then((shipment) => setTrackingMap((m) => ({ ...m, [orderId]: shipment })))
      .catch(() => {});
  };

  if (!user) {
    return (
      <div className="container section">
        <div className="empty-state">
          <Package size={36} color="#1b3b2f" style={{ margin: '0 auto' }} />
          <h3>Sign in to track your orders</h3>
          <p>View your order history, simulated payment receipts, and live NovaExpress tracking timelines.</p>
          <Link to="/login" className="btn btn-primary">Sign In</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container section-tight">
      <div className="section-header" style={{ marginBottom: 24 }}>
        <div>
          <span className="eyebrow">Order Tracking</span>
          <h1 className="section-title">Order History</h1>
        </div>
      </div>

      {loading ? <div className="skeleton" style={{ height: 220 }} /> : orders.length === 0 ? (
        <div className="empty-state">
          <Package size={36} color="#1b3b2f" style={{ margin: '0 auto' }} />
          <h3>No orders placed yet</h3>
          <p>Complete your first simulated checkout to see order confirmation and tracking events here.</p>
          <Link to="/shop" className="btn btn-primary">Explore Collection</Link>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
          {orders.map((order) => {
            const shipment = trackingMap[order.id];
            const isOpen = expandedId === order.id;
            return (
              <div key={order.id} className="panel">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
                  <div>
                    <strong style={{ fontSize: 18, color: 'var(--forest)', fontFamily: 'var(--font-display)' }}>{order.orderNumber}</strong>
                    <div style={{ fontSize: 12, color: 'var(--ink-subtle)' }}>Placed {formatDate(order.createdAt)} · {order.items?.length || 0} item(s) · {formatCurrency(order.totalAmount)}</div>
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
                    <span className={statusBadgeClass(order.paymentStatus)}>Payment: {order.paymentStatus}</span>
                    <span className={statusBadgeClass(order.status)}>{order.status}</span>
                    <button type="button" className="btn btn-outline btn-sm" onClick={() => isOpen ? setExpandedId(null) : loadTracking(order.id)}>
                      {isOpen ? 'Hide Tracking' : 'Track Order'}
                    </button>
                  </div>
                </div>

                {isOpen && (
                  <div style={{ marginTop: 20, paddingTop: 18, borderTop: '1px solid var(--border)' }} className="grid grid-2">
                    <div>
                      <h4 style={{ fontFamily: 'var(--font-sans)', fontSize: 12, letterSpacing: '0.08em', textTransform: 'uppercase', color: 'var(--ink-muted)', marginBottom: 10 }}>Items</h4>
                      {order.items?.map((i) => (
                        <div key={i.id} style={{ display: 'flex', justifyContent: 'space-between', fontSize: 14, padding: '4px 0' }}>
                          <span>{i.productName} × {i.quantity}</span>
                          <span>{formatCurrency(i.lineTotal)}</span>
                        </div>
                      ))}
                      <p style={{ fontSize: 13, color: 'var(--ink-muted)', marginTop: 14, display: 'flex', alignItems: 'center', gap: 6 }}>
                        <MapPin size={14} /> {order.shippingLine1}, {order.shippingCity}, {order.shippingState} {order.shippingPostalCode}
                      </p>
                    </div>
                    <div>
                      <h4 style={{ fontFamily: 'var(--font-sans)', fontSize: 12, letterSpacing: '0.08em', textTransform: 'uppercase', color: 'var(--ink-muted)', marginBottom: 10 }}>
                        Delivery Timeline {shipment ? `(${shipment.trackingNumber})` : ''}
                      </h4>
                      {shipment?.events?.length ? (
                        <div className="timeline">
                          {shipment.events.map((ev) => (
                            <div key={ev.id} className="timeline-step">
                              <div className="timeline-dot" />
                              <div>
                                <strong style={{ fontSize: 13, color: 'var(--forest)' }}>{ev.status}</strong>
                                <div style={{ fontSize: 12, color: 'var(--ink-muted)' }}>{ev.description} — {ev.location}</div>
                                <div style={{ fontSize: 11, color: 'var(--ink-subtle)' }}>{formatDate(ev.eventTime)}</div>
                              </div>
                            </div>
                          ))}
                        </div>
                      ) : (
                        <p style={{ fontSize: 13, color: 'var(--ink-muted)' }}>Shipment registered with NovaExpress Logistics. Tracking updates will appear shortly.</p>
                      )}
                    </div>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
