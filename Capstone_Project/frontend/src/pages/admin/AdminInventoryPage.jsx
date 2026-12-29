import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { inventoryApi } from '../../api/client';
import { useStore } from '../../context/StoreContext';
import { statusBadgeClass } from '../../utils/format';

export default function AdminInventoryPage() {
  const { notify } = useStore();
  const [items, setItems] = useState([]);
  const [draft, setDraft] = useState({});

  const load = () => { inventoryApi.listAll().then(setItems).catch(() => {}); };
  useEffect(() => { load(); }, []);

  const saveRow = async (item) => {
    const qty = draft[item.productId] ?? item.quantityAvailable;
    try {
      await inventoryApi.update(item.productId, {
        sku: item.sku,
        productName: item.productName,
        quantityAvailable: Number(qty),
        lowStockThreshold: item.lowStockThreshold,
        warehouseLocation: item.warehouseLocation,
      });
      notify(`Updated stock for ${item.productName}`);
      load();
    } catch (err) { notify(err.message, 'error'); }
  };

  return (
    <div className="container section-tight">
      <Link to="/admin" className="btn btn-ghost btn-sm" style={{ marginBottom: 14 }}><ArrowLeft size={15} /> Admin Dashboard</Link>
      <h1 className="section-title" style={{ marginBottom: 22 }}>Inventory Management</h1>

      <div className="table-wrap">
        <table>
          <thead><tr><th>SKU</th><th>Product</th><th>Warehouse</th><th>Reserved</th><th>Status</th><th>Available Qty</th><th>Save</th></tr></thead>
          <tbody>
            {items.map((item) => {
              const status = item.quantityAvailable <= 0 ? 'OUT_OF_STOCK' : item.quantityAvailable <= item.lowStockThreshold ? 'LOW_STOCK' : 'IN_STOCK';
              return (
                <tr key={item.id}>
                  <td><code>{item.sku}</code></td>
                  <td><strong>{item.productName}</strong></td>
                  <td>{item.warehouseLocation}</td>
                  <td>{item.quantityReserved}</td>
                  <td><span className={statusBadgeClass(status)}>{status.replace('_', ' ')}</span></td>
                  <td>
                    <input
                      type="number"
                      min="0"
                      className="input"
                      style={{ width: 90, padding: '6px 10px' }}
                      value={draft[item.productId] ?? item.quantityAvailable}
                      onChange={(e) => setDraft({ ...draft, [item.productId]: e.target.value })}
                    />
                  </td>
                  <td><button type="button" className="btn btn-primary btn-sm" onClick={() => saveRow(item)}>Update</button></td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
