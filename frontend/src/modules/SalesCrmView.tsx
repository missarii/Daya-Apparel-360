import React, { useState } from 'react';
import { Customer, InventoryBalance, Item, ProductStyle, Quotation, SalesOrder } from '../types/erp';
import { StatusBadge } from '../components/StatusBadge';
import { apiFetch } from '../services/api';

interface Props {
  userRole: string;
  customers: Customer[];
  styles: ProductStyle[];
  quotations: Quotation[];
  orders: SalesOrder[];
  items: Item[];
  balances: InventoryBalance[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const SalesCrmView: React.FC<Props> = ({
  userRole, customers, styles, quotations, orders, items, balances, onNotify, onRefresh,
}) => {
  const canEdit = ['SALES_MANAGER', 'ERP_ADMIN'].includes(userRole);
  const [custCode, setCustCode] = useState('CUST-EU-007');
  const [custName, setCustName] = useState('EuroWear Distribution BV');
  const [country, setCountry] = useState('Netherlands');
  const [customerId, setCustomerId] = useState<number>(customers[0]?.id || 1);
  const [styleId, setStyleId] = useState<number>(styles[0]?.id || 1);
  const [quantity, setQuantity] = useState(5000);
  const [unitPrice, setUnitPrice] = useState(7.25);
  const [deliveryDate, setDeliveryDate] = useState(new Date(Date.now() + 45 * 86400000).toISOString().slice(0, 10));

  const [qCustId, setQCustId] = useState<number>(customers[0]?.id || 1);
  const [qStyleId, setQStyleId] = useState<number>(styles[0]?.id || 1);
  const [qQty, setQQty] = useState(4000);
  const [qPrice, setQPrice] = useState(6.75);

  const finishedItems = items.filter((i) => i.itemType === 'FINISHED_GOOD');

  const createCustomer = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await apiFetch('/customers', {
        method: 'POST',
        body: JSON.stringify({ customerCode: custCode, customerName: custName, country }),
      });
      onNotify('Customer registered successfully');
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const createOrder = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch<SalesOrder>('/sales-orders', {
        method: 'POST',
        body: JSON.stringify({ customerId, productStyleId: styleId, quantity, unitPrice, requiredDeliveryDate: deliveryDate }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const createQuotation = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch<Quotation>('/quotations', {
        method: 'POST',
        body: JSON.stringify({ customerId: qCustId, productStyleId: qStyleId, quantity: qQty, quotedUnitPrice: qPrice }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const confirmOrder = async (id: number) => {
    try {
      const res = await apiFetch<{ generatedRequisitions: unknown[] }>(`/sales-orders/${id}/confirm`, { method: 'POST' });
      onNotify(`${res.message} (${res.data.generatedRequisitions.length} shortage PR generated)`);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const cancelOrder = async (id: number) => {
    try {
      const res = await apiFetch(`/sales-orders/${id}/cancel`, { method: 'POST', body: JSON.stringify({ reason: 'Cancelled via UI' }) });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const toggleCustomer = async (id: number) => {
    try {
      const res = await apiFetch(`/customers/${id}/status`, { method: 'PATCH' });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  return (
    <div>
      {!canEdit && (
        <div className="toast" style={{ background: '#eff6ff', color: '#1d4ed8', border: '1px solid #bfdbfe' }}>
          <span>View-only access for role <strong>{userRole}</strong>. Order creation and confirmation require Sales Manager or ERP Admin role.</span>
        </div>
      )}

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Sales Orders (Confirming triggers Auto-MRP &amp; Stock Reservation)</h3>
          <span className="badge badge-blue">{orders.length} Orders</span>
        </div>
        {canEdit && (
          <form onSubmit={createOrder} className="form-row" style={{ marginBottom: 16 }}>
            <div className="field">
              <label>Buyer</label>
              <select value={customerId} onChange={(e) => setCustomerId(Number(e.target.value))}>
                {customers.map((c) => <option key={c.id} value={c.id}>{c.customerName} ({c.status})</option>)}
              </select>
            </div>
            <div className="field">
              <label>Garment Style</label>
              <select value={styleId} onChange={(e) => setStyleId(Number(e.target.value))}>
                {styles.map((s) => <option key={s.id} value={s.id}>{s.styleCode} — {s.styleName}</option>)}
              </select>
            </div>
            <div className="field">
              <label>Quantity (pcs)</label>
              <input type="number" min={1} value={quantity} onChange={(e) => setQuantity(Number(e.target.value))} />
            </div>
            <div className="field">
              <label>Unit FOB ($)</label>
              <input type="number" step="0.01" min={0.1} value={unitPrice} onChange={(e) => setUnitPrice(Number(e.target.value))} />
            </div>
            <div className="field">
              <label>Delivery Date</label>
              <input type="date" value={deliveryDate} onChange={(e) => setDeliveryDate(e.target.value)} />
            </div>
            <button className="btn btn-primary" type="submit">Create Draft Order</button>
          </form>
        )}

        <table>
          <thead>
            <tr><th>Order #</th><th>Customer</th><th>Qty</th><th>Total</th><th>Delivery Date</th><th>Status</th>{canEdit && <th>Actions</th>}</tr>
          </thead>
          <tbody>
            {orders.map((o) => {
              const cust = customers.find((c) => c.id === o.customerId);
              const qty = o.lines.reduce((acc, l) => acc + l.quantity, 0);
              return (
                <tr key={o.id}>
                  <td><strong>{o.orderNumber}</strong></td>
                  <td>{cust?.customerName || `Customer #${o.customerId}`}</td>
                  <td>{qty.toLocaleString()} pcs</td>
                  <td>${o.totalAmount.toLocaleString()}</td>
                  <td>{o.requiredDeliveryDate}</td>
                  <td><StatusBadge status={o.status} /></td>
                  {canEdit && (
                    <td style={{ display: 'flex', gap: 6 }}>
                      {o.status === 'DRAFT' && (
                        <button className="btn btn-success btn-sm" onClick={() => confirmOrder(o.id)}>Confirm &amp; Run MRP</button>
                      )}
                      {(o.status === 'DRAFT' || o.status === 'CONFIRMED') && (
                        <button className="btn btn-danger btn-sm" onClick={() => cancelOrder(o.id)}>Cancel</button>
                      )}
                    </td>
                  )}
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">International Customers (CRM)</h3>
            <span className="badge badge-green">{customers.length} Buyers</span>
          </div>
          {canEdit && (
            <form onSubmit={createCustomer} className="form-row" style={{ marginBottom: 14 }}>
              <div className="field"><label>Code</label><input value={custCode} onChange={(e) => setCustCode(e.target.value)} required /></div>
              <div className="field"><label>Customer Name</label><input value={custName} onChange={(e) => setCustName(e.target.value)} required /></div>
              <div className="field"><label>Country</label><input value={country} onChange={(e) => setCountry(e.target.value)} required /></div>
              <button className="btn btn-primary" type="submit">Register</button>
            </form>
          )}
          <table>
            <thead><tr><th>Code</th><th>Name</th><th>Country</th><th>Terms</th><th>Status</th>{canEdit && <th>Action</th>}</tr></thead>
            <tbody>
              {customers.map((c) => (
                <tr key={c.id}>
                  <td><code>{c.customerCode}</code></td>
                  <td><strong>{c.customerName}</strong><br /><span style={{ fontSize: 11, color: '#64748b' }}>{c.contactName}</span></td>
                  <td>{c.country}</td>
                  <td>{c.paymentTerms}</td>
                  <td><StatusBadge status={c.status} /></td>
                  {canEdit && <td><button className="btn btn-outline btn-sm" onClick={() => toggleCustomer(c.id)}>Toggle</button></td>}
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Finished Garment Export Catalog &amp; Quotations</h3>
            <span className="badge badge-blue">Sales Catalog Scope</span>
          </div>
          <table>
            <thead><tr><th>SKU</th><th>Garment Item</th><th>FG Available</th><th>Std Cost</th></tr></thead>
            <tbody>
              {finishedItems.map((it) => {
                const avail = balances.filter((b) => b.itemId === it.id).reduce((acc, b) => acc + b.availableQty, 0);
                return (
                  <tr key={it.id}>
                    <td><code>{it.itemCode}</code></td>
                    <td><strong>{it.itemName}</strong></td>
                    <td style={{ color: avail > 0 ? '#15803d' : '#b91c1c', fontWeight: 700 }}>{avail.toLocaleString()} {it.uom}</td>
                    <td>${it.standardCost}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>

          <h4 style={{ margin: '16px 0 6px', fontSize: 13 }}>Garment Styles</h4>
          <table>
            <thead><tr><th>Style Code</th><th>Style Name</th><th>Category</th><th>SAM</th><th>Target FOB</th></tr></thead>
            <tbody>
              {styles.map((s) => (
                <tr key={s.id}>
                  <td><strong>{s.styleCode}</strong></td>
                  <td>{s.styleName}</td>
                  <td><span className="badge badge-slate">{s.category}</span></td>
                  <td>{s.standardSam} min</td>
                  <td>${s.targetFobPrice}</td>
                </tr>
              ))}
            </tbody>
          </table>

          <h4 style={{ margin: '16px 0 8px', fontSize: 13 }}>Buyer Quotations ({quotations.length})</h4>
          {canEdit && (
            <form onSubmit={createQuotation} className="form-row" style={{ marginBottom: 10 }}>
              <div className="field">
                <label>Buyer</label>
                <select value={qCustId} onChange={(e) => setQCustId(Number(e.target.value))}>
                  {customers.map((c) => <option key={c.id} value={c.id}>{c.customerName}</option>)}
                </select>
              </div>
              <div className="field">
                <label>Style</label>
                <select value={qStyleId} onChange={(e) => setQStyleId(Number(e.target.value))}>
                  {styles.map((s) => <option key={s.id} value={s.id}>{s.styleCode}</option>)}
                </select>
              </div>
              <div className="field"><label>Qty</label><input type="number" min={100} value={qQty} onChange={(e) => setQQty(Number(e.target.value))} /></div>
              <div className="field"><label>FOB ($)</label><input type="number" step="0.05" min={0.5} value={qPrice} onChange={(e) => setQPrice(Number(e.target.value))} /></div>
              <button className="btn btn-primary btn-sm" type="submit">Issue Quote</button>
            </form>
          )}
          <table>
            <thead><tr><th>Quote #</th><th>Buyer</th><th>Qty</th><th>FOB</th><th>Valid Until</th><th>Status</th></tr></thead>
            <tbody>
              {quotations.map((q) => {
                const cust = customers.find((c) => c.id === q.customerId);
                return (
                  <tr key={q.id}>
                    <td><strong>{q.quoteNumber}</strong></td>
                    <td>{cust?.customerName || `Buyer #${q.customerId}`}</td>
                    <td>{q.quantity.toLocaleString()}</td>
                    <td>${q.quotedUnitPrice}</td>
                    <td>{q.validUntil}</td>
                    <td><StatusBadge status={q.status} /></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
# frontend update on 2024-08-09
# frontend update on 2024-08-21
# frontend update on 2024-10-08
