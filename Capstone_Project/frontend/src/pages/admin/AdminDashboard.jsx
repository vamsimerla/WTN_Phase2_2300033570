import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Package, Layers, Warehouse, ShoppingCart } from 'lucide-react';
import { catalogApi, inventoryApi, orderApi } from '../../api/client';
import { formatCurrency } from '../../utils/format';

export default function AdminDashboard() {
  const [summary, setSummary] = useState({ totalOrders: 0, totalRevenue: 0, activeOrders: 0, deliveredOrders: 0 });
  const [productCount, setProductCount] = useState(0);
  const [lowStock, setLowStock] = useState([]);

  useEffect(() => {
    orderApi.adminSummary().then(setSummary).catch(() => {});
    catalogApi.listProducts({ size: 1, activeOnly: false }).then((r) => setProductCount(r.totalElements || 0)).catch(() => {});
    inventoryApi.lowStock().then(setLowStock).catch(() => {});
  }, []);

  return (
    <div className="container section-tight">
      <div className="section-header" style={{ marginBottom: 24 }}>
        <div>
          <span className="eyebrow">Operations Suite</span>
          <h1 className="section-title">Admin Dashboard</h1>
          <p className="section-subtitle">Manage catalog products, categories, warehouse stock, and customer fulfillment.</p>
        </div>
      </div>

      <div className="grid grid-4" style={{ marginBottom: 32 }}>
        <div className="kpi-card"><span>Total Revenue</span><strong>{formatCurrency(summary.totalRevenue)}</strong></div>
        <div className="kpi-card"><span>Total Orders</span><strong>{summary.totalOrders}</strong></div>
        <div className="kpi-card"><span>Active Shipments</span><strong>{summary.activeOrders}</strong></div>
        <div className="kpi-card"><span>Catalog Products</span><strong>{productCount}</strong></div>
      </div>

      <div className="grid grid-4" style={{ marginBottom: 32 }}>
        <Link to="/admin/products" className="panel" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <Package size={24} color="#1b3b2f" />
          <h3 style={{ fontSize: 22, color: 'var(--forest)' }}>Product Management</h3>
          <p style={{ margin: 0, fontSize: 13, color: 'var(--ink-muted)' }}>Create, edit, price, and feature products.</p>
        </Link>
        <Link to="/admin/categories" className="panel" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <Layers size={24} color="#1b3b2f" />
          <h3 style={{ fontSize: 22, color: 'var(--forest)' }}>Category Management</h3>
          <p style={{ margin: 0, fontSize: 13, color: 'var(--ink-muted)' }}>Organize collections and slugs.</p>
        </Link>
        <Link to="/admin/inventory" className="panel" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <Warehouse size={24} color="#1b3b2f" />
          <h3 style={{ fontSize: 22, color: 'var(--forest)' }}>Inventory Control</h3>
          <p style={{ margin: 0, fontSize: 13, color: 'var(--ink-muted)' }}>Restock SKUs and monitor low-stock alerts.</p>
        </Link>
        <Link to="/admin/orders" className="panel" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <ShoppingCart size={24} color="#1b3b2f" />
          <h3 style={{ fontSize: 22, color: 'var(--forest)' }}>Order Management</h3>
          <p style={{ margin: 0, fontSize: 13, color: 'var(--ink-muted)' }}>Update order &amp; delivery tracking status.</p>
        </Link>
      </div>

      <div className="panel">
        <h3 style={{ fontSize: 24, color: 'var(--forest)', marginBottom: 14 }}>Low Stock Alerts ({lowStock.length})</h3>
        {lowStock.length === 0 ? (
          <p style={{ color: 'var(--ink-muted)', fontSize: 14 }}>All inventory SKUs are comfortably stocked above threshold.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>SKU</th><th>Product</th><th>Available</th><th>Threshold</th><th>Warehouse</th></tr></thead>
              <tbody>
                {lowStock.map((item) => (
                  <tr key={item.id}>
                    <td><code>{item.sku}</code></td>
                    <td>{item.productName}</td>
                    <td><span className="pill pill-warning">{item.quantityAvailable}</span></td>
                    <td>{item.lowStockThreshold}</td>
                    <td>{item.warehouseLocation}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
