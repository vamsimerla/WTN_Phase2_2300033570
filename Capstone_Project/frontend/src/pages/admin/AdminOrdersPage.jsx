import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { orderApi } from '../../api/client';
import { useStore } from '../../context/StoreContext';
import { formatCurrency, formatDate, statusBadgeClass } from '../../utils/format';

const STATUSES = ['PLACED', 'PACKED', 'SHIPPED', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'];

export default function AdminOrdersPage() {
  const { notify } = useStore();
  const [orders, setOrders] = useState([]);

  const load = () => { orderApi.listAll().then(setOrders).catch(() => {}); };
  useEffect(() => { load(); }, []);

  const changeStatus = async (orderId, status) => {
    try {
      await orderApi.updateStatus(orderId, {
        status,
        location: 'NovaExpress Central Hub',
        description: `Order updated by admin to ${status.replace('_', ' ')}`,
      });
      notify(`Order status changed to ${status}`);
      load();
    } catch (err) { notify(err.message, 'error'); }
  };

  return (
    <div className="container section-tight">
      <Link to="/admin" className="btn btn-ghost btn-sm" style={{ marginBottom: 14 }}><ArrowLeft size={15} /> Admin Dashboard</Link>
      <h1 className="section-title" style={{ marginBottom: 22 }}>Order Management</h1>

      <div className="table-wrap">
        <table>
          <thead><tr><th>Order #</th><th>Customer</th><th>Date</th><th>Total</th><th>Payment</th><th>Status</th><th>Update</th></tr></thead>
          <tbody>
            {orders.map((o) => (
              <tr key={o.id}>
                <td><strong>{o.orderNumber}</strong></td>
                <td>{o.customerName}<br /><span style={{ fontSize: 12, color: 'var(--ink-subtle)' }}>{o.customerEmail}</span></td>
                <td>{formatDate(o.createdAt)}</td>
                <td>{formatCurrency(o.totalAmount)}</td>
                <td><span className={statusBadgeClass(o.paymentStatus)}>{o.paymentStatus}</span></td>
                <td><span className={statusBadgeClass(o.status)}>{o.status}</span></td>
                <td>
                  <select className="select" style={{ padding: '6px 10px', width: 'auto' }} value={o.status} onChange={(e) => changeStatus(o.id, e.target.value)}>
                    {STATUSES.map((st) => <option key={st} value={st}>{st}</option>)}
                  </select>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
