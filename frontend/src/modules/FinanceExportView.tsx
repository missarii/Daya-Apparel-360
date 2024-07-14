import React, { useState } from 'react';
import { Account, Invoice, OrderCosting, PackingList, SalesOrder, Shipment } from '../types/erp';
import { StatusBadge } from '../components/StatusBadge';
import { apiFetch } from '../services/api';

interface FinanceProps {
  userRole: string;
  salesOrders: SalesOrder[];
  costings: OrderCosting[];
  invoices: Invoice[];
  accounts: Account[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const FinanceView: React.FC<FinanceProps> = ({ userRole, salesOrders, costings, invoices, accounts, onNotify, onRefresh }) => {
  const canEdit = ['ACCOUNTANT', 'ERP_ADMIN'].includes(userRole);
  const [orderId, setOrderId] = useState<number>(salesOrders[0]?.id || 1);
  const [fabricCost, setFabricCost] = useState(25000);
  const [accessoriesCost, setAccessoriesCost] = useState(5000);
  const [laborCost, setLaborCost] = useState(12000);
  const [overheadCost, setOverheadCost] = useState(4000);
  const [packagingCost, setPackagingCost] = useState(1500);
  const [exportCost, setExportCost] = useState(1500);

  const calcCosting = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch(`/costing/sales-orders/${orderId}/calculate`, {
        method: 'POST',
        body: JSON.stringify({
          goodProducedQty: 10000,
          fabricCost, accessoriesCost, laborCost, overheadCost, packagingCost, exportCost,
        }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const issueArInvoice = async () => {
    const so = salesOrders.find((o) => o.id === orderId) || salesOrders[0];
    if (!so) return;
    try {
      const res = await apiFetch('/invoices', {
        method: 'POST',
        body: JSON.stringify({
          invoiceType: 'CUSTOMER_AR',
          salesOrderId: so.id,
          partyName: 'Northbridge Apparel UK Ltd',
          totalAmount: so.totalAmount,
        }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const payInvoice = async (inv: Invoice) => {
    try {
      const res = await apiFetch('/payments', {
        method: 'POST',
        body: JSON.stringify({ invoiceId: inv.id, amount: inv.totalAmount - inv.paidAmount }),
      });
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
          <span>View-only financial visibility for role <strong>{userRole}</strong>. Costing, invoicing &amp; payment posting require Accountant or ERP Admin.</span>
        </div>
      )}
      <div className="card">
        <div className="card-header">
          <h3 className="card-title">6-Bucket Garment Costing &amp; Margin Calculator</h3>
          {canEdit && <button className="btn btn-success btn-sm" onClick={issueArInvoice}>Issue Customer AR Invoice</button>}
        </div>
        {canEdit && (
          <form onSubmit={calcCosting} className="form-row" style={{ marginBottom: 14 }}>
            <div className="field">
              <label>Sales Order</label>
              <select value={orderId} onChange={(e) => setOrderId(Number(e.target.value))}>
                {salesOrders.map((o) => <option key={o.id} value={o.id}>{o.orderNumber} (${o.totalAmount.toLocaleString()})</option>)}
              </select>
            </div>
            <div className="field"><label>Fabric ($)</label><input type="number" value={fabricCost} onChange={(e) => setFabricCost(Number(e.target.value))} /></div>
            <div className="field"><label>Accessories ($)</label><input type="number" value={accessoriesCost} onChange={(e) => setAccessoriesCost(Number(e.target.value))} /></div>
            <div className="field"><label>Labor ($)</label><input type="number" value={laborCost} onChange={(e) => setLaborCost(Number(e.target.value))} /></div>
            <div className="field"><label>Overhead ($)</label><input type="number" value={overheadCost} onChange={(e) => setOverheadCost(Number(e.target.value))} /></div>
            <div className="field"><label>Packaging ($)</label><input type="number" value={packagingCost} onChange={(e) => setPackagingCost(Number(e.target.value))} /></div>
            <div className="field"><label>Export ($)</label><input type="number" value={exportCost} onChange={(e) => setExportCost(Number(e.target.value))} /></div>
            <button className="btn btn-primary" type="submit">Calculate Costing</button>
          </form>
        )}

        <table>
          <thead><tr><th>Order</th><th>Total Cost</th><th>Cost/Garment</th><th>Revenue</th><th>Gross Profit</th><th>Margin %</th></tr></thead>
          <tbody>
            {costings.map((c) => (
              <tr key={c.id}>
                <td><strong>{c.orderNumber}</strong></td>
                <td>${c.totalCost.toLocaleString()}</td>
                <td>${c.costPerGarment}</td>
                <td>${c.salesRevenue.toLocaleString()}</td>
                <td style={{ color: '#15803d', fontWeight: 700 }}>${c.grossProfit.toLocaleString()}</td>
                <td><StatusBadge status={`${c.grossMarginPct}%`} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="grid-2">
        <div className="card">
          <div className="card-header"><h3 className="card-title">Invoices &amp; Payments (AR / AP)</h3></div>
          <table>
            <thead><tr><th>Invoice #</th><th>Type</th><th>Party</th><th>Total</th><th>Paid</th><th>Status</th>{canEdit && <th>Action</th>}</tr></thead>
            <tbody>
              {invoices.map((inv) => (
                <tr key={inv.id}>
                  <td><strong>{inv.invoiceNumber}</strong></td>
                  <td>{inv.invoiceType}</td>
                  <td>{inv.partyName}</td>
                  <td>${inv.totalAmount.toLocaleString()}</td>
                  <td>${inv.paidAmount.toLocaleString()}</td>
                  <td><StatusBadge status={inv.status} /></td>
                  {canEdit && <td>{inv.status !== 'PAID' && <button className="btn btn-success btn-sm" onClick={() => payInvoice(inv)}>Record Payment</button>}</td>}
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="card-title">Chart of Accounts</h3></div>
          <table>
            <thead><tr><th>Code</th><th>Account Name</th><th>Type</th><th>Balance</th></tr></thead>
            <tbody>
              {accounts.map((a) => (
                <tr key={a.id}>
                  <td><code>{a.accountCode}</code></td>
                  <td>{a.accountName}</td>
                  <td>{a.accountType}</td>
                  <td>${a.balance.toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

interface ExportProps {
  userRole: string;
  salesOrders: SalesOrder[];
  packingLists: PackingList[];
  shipments: Shipment[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const ExportView: React.FC<ExportProps> = ({ userRole, salesOrders, packingLists, shipments, onNotify, onRefresh }) => {
  const canBook = ['WAREHOUSE_OFFICER', 'SALES_MANAGER', 'ERP_ADMIN'].includes(userRole);
  const canDispatch = ['WAREHOUSE_OFFICER', 'ERP_ADMIN'].includes(userRole);
  const [orderId, setOrderId] = useState<number>(salesOrders[0]?.id || 1);
  const [cartonCount, setCartonCount] = useState(250);
  const [totalGarments, setTotalGarments] = useState(10000);
  const [container, setContainer] = useState('MSCU-908412-7');
  const [vessel, setVessel] = useState('MV Horizon Express V.204');
  const [port, setPort] = useState('Felixstowe, UK');

  const createPacking = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch('/packing-lists', {
        method: 'POST',
        body: JSON.stringify({ salesOrderId: orderId, totalGarments, cartonCount }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const bookShipment = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch('/shipments', {
        method: 'POST',
        body: JSON.stringify({
          salesOrderId: orderId,
          packingListId: packingLists[0]?.id || null,
          containerNumber: container,
          vesselOrFlight: vessel,
          destinationPort: port,
        }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const dispatch = async (id: number) => {
    try {
      const res = await apiFetch(`/shipments/${id}/dispatch`, { method: 'POST' });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  return (
    <div>
      {!canDispatch && (
        <div className="toast" style={{ background: '#eff6ff', color: '#1d4ed8', border: '1px solid #bfdbfe' }}>
          <span>Role <strong>{userRole}</strong>: Final container dispatch requires Warehouse Officer or ERP Admin{canBook ? ' (packing list & shipment booking enabled)' : ''}.</span>
        </div>
      )}
      <div className="grid-2">
        <div className="card">
          <div className="card-header"><h3 className="card-title">1. Generate Export Packing List</h3></div>
          {canBook && (
            <form onSubmit={createPacking} className="form-row" style={{ marginBottom: 14 }}>
              <div className="field">
                <label>Sales Order</label>
                <select value={orderId} onChange={(e) => setOrderId(Number(e.target.value))}>
                  {salesOrders.map((o) => <option key={o.id} value={o.id}>{o.orderNumber}</option>)}
                </select>
              </div>
              <div className="field"><label>Total Garments</label><input type="number" value={totalGarments} onChange={(e) => setTotalGarments(Number(e.target.value))} /></div>
              <div className="field"><label>Cartons</label><input type="number" value={cartonCount} onChange={(e) => setCartonCount(Number(e.target.value))} /></div>
              <button className="btn btn-primary" type="submit">Create Packing List</button>
            </form>
          )}
          <table>
            <thead><tr><th>Packing List #</th><th>Garments</th><th>Cartons</th><th>Gross/Net (kg)</th><th>CBM</th></tr></thead>
            <tbody>
              {packingLists.map((pl) => (
                <tr key={pl.id}>
                  <td><strong>{pl.packingListNumber}</strong></td>
                  <td>{pl.totalGarments.toLocaleString()}</td>
                  <td>{pl.cartonCount}</td>
                  <td>{pl.grossWeightKg} / {pl.netWeightKg}</td>
                  <td>{pl.volumeCbm}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="card-title">2. Book &amp; Dispatch FOB Export Shipment</h3></div>
          {canBook && (
            <form onSubmit={bookShipment} className="form-row" style={{ marginBottom: 14 }}>
              <div className="field"><label>Container #</label><input value={container} onChange={(e) => setContainer(e.target.value)} /></div>
              <div className="field"><label>Vessel</label><input value={vessel} onChange={(e) => setVessel(e.target.value)} /></div>
              <div className="field"><label>Destination Port</label><input value={port} onChange={(e) => setPort(e.target.value)} /></div>
              <button className="btn btn-primary" type="submit">Book Shipment</button>
            </form>
          )}
          <table>
            <thead><tr><th>Shipment #</th><th>Container</th><th>Port</th><th>On-Time</th><th>Status</th>{canDispatch && <th>Action</th>}</tr></thead>
            <tbody>
              {shipments.map((s) => (
                <tr key={s.id}>
                  <td><strong>{s.shipmentNumber}</strong></td>
                  <td>{s.containerNumber}</td>
                  <td>{s.destinationPort}</td>
                  <td>{s.onTime === undefined || s.onTime === null ? '—' : s.onTime ? 'YES' : 'LATE'}</td>
                  <td><StatusBadge status={s.status} /></td>
                  {canDispatch && (
                    <td>
                      {s.status === 'BOOKED' && (
                        <button className="btn btn-success btn-sm" onClick={() => dispatch(s.id)}>Dispatch Shipment</button>
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
