import React, { useState } from 'react';
import {
  InventoryBalance, Item, MaterialBatch, PurchaseOrder, PurchaseRequisition, StockMovement, Supplier, Warehouse,
} from '../types/erp';
import { StatusBadge } from '../components/StatusBadge';
import { apiFetch } from '../services/api';

interface PurchasingProps {
  userRole: string;
  suppliers: Supplier[];
  items: Item[];
  balances: InventoryBalance[];
  requisitions: PurchaseRequisition[];
  purchaseOrders: PurchaseOrder[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const PurchasingView: React.FC<PurchasingProps> = ({
  userRole, suppliers, items, balances, requisitions, purchaseOrders, onNotify, onRefresh,
}) => {
  const canEdit = ['PROCUREMENT_OFFICER', 'ERP_ADMIN'].includes(userRole);
  const procurableItems = items.filter((i) => ['FABRIC', 'ACCESSORY', 'PACKAGING'].includes(i.itemType));

  const [supplierId, setSupplierId] = useState<number>(suppliers[0]?.id || 1);
  const [itemId, setItemId] = useState<number>(procurableItems[0]?.id || items[0]?.id || 1);
  const [orderedQty, setOrderedQty] = useState(1000);
  const [unitPrice, setUnitPrice] = useState(1.67);

  const [supCode, setSupCode] = useState('SUP-TRM-07');
  const [supName, setSupName] = useState('Pacific Zippers & Trims Ltd');
  const [supCountry, setSupCountry] = useState('Vietnam');
  const [supLead, setSupLead] = useState(12);

  const convertPr = async (id: number) => {
    try {
      const res = await apiFetch(`/purchase-requisitions/${id}/convert-to-po`, {
        method: 'POST',
        body: JSON.stringify({ supplierId: suppliers[0]?.id || 1 }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const approvePo = async (id: number) => {
    try {
      const res = await apiFetch(`/purchase-orders/${id}/approve`, { method: 'POST' });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const createPo = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch('/purchase-orders', {
        method: 'POST',
        body: JSON.stringify({ supplierId, itemId, orderedQty, unitPrice }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const createSupplier = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch('/suppliers', {
        method: 'POST',
        body: JSON.stringify({ supplierCode: supCode, supplierName: supName, country: supCountry, leadTimeDays: supLead }),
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
          <span>View-only incoming PO visibility for role <strong>{userRole}</strong>. PR conversion and PO approval require Procurement Officer or ERP Admin.</span>
        </div>
      )}

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">MRP Purchase Requisitions (Auto-Calculated Shortages)</h3>
          <span className="badge badge-amber">{requisitions.filter((r) => r.status === 'OPEN').length} Open PRs</span>
        </div>
        {requisitions.length === 0 ? (
          <p style={{ fontSize: 13, color: '#64748b' }}>No shortage requisitions yet.</p>
        ) : (
          <table>
            <thead><tr><th>PR #</th><th>Item</th><th>Required</th><th>Available Snapshot</th><th>Shortage</th><th>Status</th>{canEdit && <th>Action</th>}</tr></thead>
            <tbody>
              {requisitions.map((r) => {
                const it = items.find((i) => i.id === r.itemId);
                return (
                  <tr key={r.id}>
                    <td><strong>{r.reqNumber}</strong></td>
                    <td>{it?.itemName || `Item #${r.itemId}`}</td>
                    <td>{r.requiredQty.toLocaleString()} {it?.uom}</td>
                    <td>{r.availableQtySnapshot.toLocaleString()} {it?.uom}</td>
                    <td style={{ color: '#b91c1c', fontWeight: 700 }}>{r.shortageQty.toLocaleString()} {it?.uom}</td>
                    <td><StatusBadge status={r.status} /></td>
                    {canEdit && (
                      <td>
                        {r.status === 'OPEN' && (
                          <button className="btn btn-primary btn-sm" onClick={() => convertPr(r.id)}>Convert to PO</button>
                        )}
                      </td>
                    )}
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Purchase Orders</h3>
          <span className="badge badge-blue">{purchaseOrders.length} POs</span>
        </div>
        {canEdit && (
          <form onSubmit={createPo} className="form-row" style={{ marginBottom: 14 }}>
            <div className="field">
              <label>Supplier</label>
              <select value={supplierId} onChange={(e) => setSupplierId(Number(e.target.value))}>
                {suppliers.map((s) => <option key={s.id} value={s.id}>{s.supplierName}</option>)}
              </select>
            </div>
            <div className="field">
              <label>Procurable Material</label>
              <select value={itemId} onChange={(e) => setItemId(Number(e.target.value))}>
                {procurableItems.map((i) => <option key={i.id} value={i.id}>{i.itemCode} — {i.itemName}</option>)}
              </select>
            </div>
            <div className="field"><label>Qty</label><input type="number" min={1} value={orderedQty} onChange={(e) => setOrderedQty(Number(e.target.value))} /></div>
            <div className="field"><label>Unit Cost ($)</label><input type="number" step="0.01" min={0.01} value={unitPrice} onChange={(e) => setUnitPrice(Number(e.target.value))} /></div>
            <button className="btn btn-primary" type="submit">Create PO</button>
          </form>
        )}
        <table>
          <thead><tr><th>PO #</th><th>Supplier</th><th>Material</th><th>Ordered</th><th>Received</th><th>Total</th><th>ETA</th><th>Status</th>{canEdit && <th>Action</th>}</tr></thead>
          <tbody>
            {purchaseOrders.map((po) => {
              const sup = suppliers.find((s) => s.id === po.supplierId);
              const it = items.find((i) => i.id === po.itemId);
              return (
                <tr key={po.id}>
                  <td><strong>{po.poNumber}</strong></td>
                  <td>{sup?.supplierName}</td>
                  <td>{it?.itemName}</td>
                  <td>{po.orderedQty.toLocaleString()}</td>
                  <td>{po.receivedQty.toLocaleString()}</td>
                  <td>${po.totalAmount.toLocaleString()}</td>
                  <td>{po.expectedDeliveryDate}</td>
                  <td><StatusBadge status={po.status} /></td>
                  {canEdit && (
                    <td>
                      {po.status === 'PENDING_APPROVAL' && (
                        <button className="btn btn-success btn-sm" onClick={() => approvePo(po.id)}>Approve PO</button>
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
            <h3 className="card-title">Procurable Material Catalog (Fabrics, Trims &amp; Packaging)</h3>
            <span className="badge badge-green">Procurement Scope</span>
          </div>
          <table>
            <thead><tr><th>Code</th><th>Material</th><th>Type</th><th>On-Hand</th><th>Reorder</th><th>Std Cost</th></tr></thead>
            <tbody>
              {procurableItems.map((it) => {
                const onHand = balances.filter((b) => b.itemId === it.id).reduce((acc, b) => acc + b.onHandQty, 0);
                const low = onHand <= it.reorderLevel;
                return (
                  <tr key={it.id}>
                    <td><code>{it.itemCode}</code></td>
                    <td><strong>{it.itemName}</strong></td>
                    <td><span className="badge badge-slate">{it.itemType}</span></td>
                    <td style={{ color: low ? '#b91c1c' : '#15803d', fontWeight: 700 }}>{onHand.toLocaleString()} {it.uom}</td>
                    <td>{it.reorderLevel.toLocaleString()}</td>
                    <td>${it.standardCost}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>

        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Approved Suppliers Directory</h3>
            <span className="badge badge-blue">{suppliers.length} Suppliers</span>
          </div>
          {canEdit && (
            <form onSubmit={createSupplier} className="form-row" style={{ marginBottom: 14 }}>
              <div className="field"><label>Code</label><input value={supCode} onChange={(e) => setSupCode(e.target.value)} required /></div>
              <div className="field"><label>Name</label><input value={supName} onChange={(e) => setSupName(e.target.value)} required /></div>
              <div className="field"><label>Country</label><input value={supCountry} onChange={(e) => setSupCountry(e.target.value)} required /></div>
              <div className="field"><label>Lead Days</label><input type="number" min={1} value={supLead} onChange={(e) => setSupLead(Number(e.target.value))} /></div>
              <button className="btn btn-primary btn-sm" type="submit">Onboard</button>
            </form>
          )}
          <table>
            <thead><tr><th>Code</th><th>Supplier Name</th><th>Country</th><th>Lead Time</th><th>Status</th></tr></thead>
            <tbody>
              {suppliers.map((s) => (
                <tr key={s.id}>
                  <td><code>{s.supplierCode}</code></td>
                  <td><strong>{s.supplierName}</strong></td>
                  <td>{s.country}</td>
                  <td>{s.leadTimeDays} days</td>
                  <td><StatusBadge status={s.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

interface InventoryProps {
  userRole: string;
  items: Item[];
  warehouses: Warehouse[];
  balances: InventoryBalance[];
  batches: MaterialBatch[];
  movements: StockMovement[];
  purchaseOrders: PurchaseOrder[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const InventoryView: React.FC<InventoryProps> = ({
  userRole, items, warehouses, balances, batches, movements, purchaseOrders, onNotify, onRefresh,
}) => {
  const canReceive = ['WAREHOUSE_OFFICER', 'ERP_ADMIN'].includes(userRole);
  const canIssue = ['WAREHOUSE_OFFICER', 'PRODUCTION_MANAGER', 'ERP_ADMIN'].includes(userRole);

  const roleAllowedItemTypes: Record<string, string[]> = {
    SALES_MANAGER: ['FINISHED_GOOD'],
    PROCUREMENT_OFFICER: ['FABRIC', 'ACCESSORY', 'PACKAGING'],
    PRODUCTION_MANAGER: ['FABRIC', 'ACCESSORY', 'FINISHED_GOOD'],
    QUALITY_INSPECTOR: ['FABRIC', 'FINISHED_GOOD'],
  };
  const allowedTypes = roleAllowedItemTypes[userRole] || ['FABRIC', 'ACCESSORY', 'PACKAGING', 'FINISHED_GOOD'];

  const defaultWhFilter = userRole === 'SALES_MANAGER' ? 'WH-FG-01' : 'ALL';
  const [whFilter, setWhFilter] = useState<string>(defaultWhFilter);
  const [typeFilter, setTypeFilter] = useState<string>('ALL');

  const approvedPos = purchaseOrders.filter((p) => p.status === 'APPROVED' || p.status === 'PARTIALLY_RECEIVED');
  const [selectedPoId, setSelectedPoId] = useState<number>(approvedPos[0]?.id || 0);
  const [recvQty, setRecvQty] = useState<number>(3000);

  const [issueItemId, setIssueItemId] = useState<number>(items[0]?.id || 1);
  const [issueQty, setIssueQty] = useState<number>(100);
  const [issueRef, setIssueRef] = useState<string>('PRO-FLOOR-ISSUE');

  const postReceipt = async (poId: number, qty: number) => {
    try {
      const res = await apiFetch('/goods-receipts', {
        method: 'POST',
        body: JSON.stringify({ purchaseOrderId: poId, warehouseId: 1, receivedQty: qty }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const postIssue = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch('/inventory/issues', {
        method: 'POST',
        body: JSON.stringify({ warehouseId: 1, itemId: issueItemId, quantity: issueQty, referenceNumber: issueRef }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const filteredBalances = balances.filter((b) => {
    const wh = warehouses.find((w) => w.id === b.warehouseId);
    const it = items.find((i) => i.id === b.itemId);
    if (!it) return false;
    if (!allowedTypes.includes(it.itemType)) return false;
    if (whFilter !== 'ALL' && wh?.warehouseCode !== whFilter) return false;
    if (typeFilter !== 'ALL' && it.itemType !== typeFilter) return false;
    return true;
  });

  const scopedBatches = batches.filter((bt) => {
    const it = items.find((i) => i.id === bt.itemId);
    return it ? allowedTypes.includes(it.itemType) : true;
  });

  const scopedMovements = movements.filter((m) => {
    const it = items.find((i) => i.id === m.itemId);
    return it ? allowedTypes.includes(it.itemType) : true;
  });

  return (
    <div>
      {!canReceive && (
        <div className="toast" style={{ background: '#eff6ff', color: '#1d4ed8', border: '1px solid #bfdbfe' }}>
          <span>
            Role-scoped inventory view for <strong>{userRole}</strong> — showing {allowedTypes.join(', ')} items.
            Goods Receipt posting requires Warehouse Officer or ERP Admin.
          </span>
        </div>
      )}
      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Warehouse Inventory Balances (Available = On-Hand − Reserved)</h3>
          <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
            <button className={`tab-btn ${whFilter === 'ALL' ? 'active' : ''}`} onClick={() => setWhFilter('ALL')}>All Warehouses</button>
            {warehouses.map((w) => (
              <button
                key={w.id}
                className={`tab-btn ${whFilter === w.warehouseCode ? 'active' : ''}`}
                onClick={() => setWhFilter(w.warehouseCode)}
              >
                {w.warehouseCode}
              </button>
            ))}
          </div>
        </div>
        <div className="tabs">
          {['ALL', ...allowedTypes].map((t) => (
            <button key={t} className={`tab-btn ${typeFilter === t ? 'active' : ''}`} onClick={() => setTypeFilter(t)}>
              {t}
            </button>
          ))}
        </div>
        <table>
          <thead><tr><th>Code</th><th>Material / Garment</th><th>Type</th><th>Warehouse</th><th>UOM</th><th>On-Hand</th><th>Reserved</th><th>Available</th><th>Avg Cost</th></tr></thead>
          <tbody>
            {filteredBalances.map((b) => {
              const it = items.find((i) => i.id === b.itemId);
              const wh = warehouses.find((w) => w.id === b.warehouseId);
              return (
                <tr key={b.id}>
                  <td><code>{it?.itemCode}</code></td>
                  <td><strong>{it?.itemName}</strong></td>
                  <td><span className="badge badge-slate">{it?.itemType}</span></td>
                  <td><span className="badge badge-blue">{wh?.warehouseCode || `WH-${b.warehouseId}`}</span></td>
                  <td>{it?.uom}</td>
                  <td>{b.onHandQty.toLocaleString()}</td>
                  <td style={{ color: '#b45309' }}>{b.reservedQty.toLocaleString()}</td>
                  <td style={{ color: b.availableQty > 0 ? '#15803d' : '#b91c1c', fontWeight: 700 }}>{b.availableQty.toLocaleString()}</td>
                  <td>${b.avgUnitCost}</td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      {canReceive && (
        <div className="card">
          <div className="card-header"><h3 className="card-title">Goods Receipt (Receive Approved POs &amp; Generate Roll/Batch Barcodes)</h3></div>
          {approvedPos.length === 0 ? (
            <p style={{ fontSize: 13, color: '#64748b' }}>No approved POs awaiting receipt. Approve a PO under Purchasing &amp; SCM first.</p>
          ) : (
            <div className="form-row">
              <div className="field">
                <label>Approved PO</label>
                <select value={selectedPoId || approvedPos[0].id} onChange={(e) => setSelectedPoId(Number(e.target.value))}>
                  {approvedPos.map((po) => <option key={po.id} value={po.id}>{po.poNumber} — Remaining: {po.orderedQty - po.receivedQty}</option>)}
                </select>
              </div>
              <div className="field">
                <label>Quantity Received</label>
                <input type="number" min={1} value={recvQty} onChange={(e) => setRecvQty(Number(e.target.value))} />
              </div>
              <button
                className="btn btn-success"
                onClick={() => postReceipt(selectedPoId || approvedPos[0].id, recvQty)}
              >
                Post Goods Receipt
              </button>
            </div>
          )}
        </div>
      )}

      {canIssue && (
        <div className="card">
          <div className="card-header"><h3 className="card-title">Issue Raw Material / Trims to Production Floor</h3></div>
          <form onSubmit={postIssue} className="form-row">
            <div className="field">
              <label>Material (WH-RM-01)</label>
              <select value={issueItemId} onChange={(e) => setIssueItemId(Number(e.target.value))}>
                {items.filter((i) => i.itemType !== 'FINISHED_GOOD').map((i) => (
                  <option key={i.id} value={i.id}>{i.itemCode} — {i.itemName}</option>
                ))}
              </select>
            </div>
            <div className="field"><label>Qty to Issue</label><input type="number" min={1} value={issueQty} onChange={(e) => setIssueQty(Number(e.target.value))} /></div>
            <div className="field"><label>Reference #</label><input value={issueRef} onChange={(e) => setIssueRef(e.target.value)} required /></div>
            <button className="btn btn-primary" type="submit">Issue Material</button>
          </form>
        </div>
      )}

      <div className="grid-2">
        <div className="card">
          <div className="card-header"><h3 className="card-title">Material Batches &amp; Barcode Labels ({scopedBatches.length})</h3></div>
          <table>
            <thead><tr><th>Batch #</th><th>Barcode</th><th>Material</th><th>Qty</th><th>Bin</th></tr></thead>
            <tbody>
              {scopedBatches.map((bt) => (
                <tr key={bt.id}>
                  <td><strong>{bt.batchNumber}</strong></td>
                  <td><code>{bt.barcode}</code></td>
                  <td>{items.find((i) => i.id === bt.itemId)?.itemCode}</td>
                  <td>{bt.qtyReceived.toLocaleString()}</td>
                  <td>{bt.binLocation}</td>
                </tr>
              ))}
              {scopedBatches.length === 0 && <tr><td colSpan={5} style={{ color: '#64748b' }}>No batches in current role scope.</td></tr>}
            </tbody>
          </table>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="card-title">Immutable Stock Movement Ledger</h3></div>
          <table>
            <thead><tr><th>Type</th><th>Material</th><th>Delta</th><th>Ref #</th><th>By</th></tr></thead>
            <tbody>
              {scopedMovements.map((m) => (
                <tr key={m.id}>
                  <td><StatusBadge status={m.movementType} /></td>
                  <td>{items.find((i) => i.id === m.itemId)?.itemCode}</td>
                  <td style={{ color: m.quantityDelta >= 0 ? '#15803d' : '#b91c1c', fontWeight: 700 }}>
                    {m.quantityDelta >= 0 ? `+${m.quantityDelta.toLocaleString()}` : m.quantityDelta.toLocaleString()}
                  </td>
                  <td>{m.referenceNumber}</td>
                  <td>{m.createdBy}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
# frontend update on 2024-09-26
# frontend update on 2024-09-27
