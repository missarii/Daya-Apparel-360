import React from 'react';
import {
  Customer,
  ErpUser,
  ExecutiveDashboard,
  InventoryBalance,
  Invoice,
  Item,
  MachineAsset,
  MaintenanceOrder,
  MaterialBatch,
  NcrRecord,
  PackingList,
  ProductStyle,
  ProductionOrder,
  PurchaseOrder,
  PurchaseRequisition,
  Quotation,
  RoleDashboard,
  SalesOrder,
  Shipment,
  StockMovement,
  Supplier,
  SupportTicket,
  Warehouse,
} from '../types/erp';
import { StatusBadge } from '../components/StatusBadge';
import {
  AlertTriangle,
  ArrowRight,
  CheckCircle2,
  Circle,
  ClipboardList,
  DollarSign,
  Factory,
  PackageCheck,
  ShieldCheck,
  ShoppingBag,
  ShoppingCart,
  Truck,
  Warehouse as WarehouseIcon,
} from 'lucide-react';

interface Props {
  user: ErpUser;
  dashboard: ExecutiveDashboard | null;
  roleDashboard: RoleDashboard | null;
  customers: Customer[];
  styles: ProductStyle[];
  quotations: Quotation[];
  orders: SalesOrder[];
  suppliers: Supplier[];
  items: Item[];
  balances: InventoryBalance[];
  warehouses: Warehouse[];
  batches: MaterialBatch[];
  movements: StockMovement[];
  requisitions: PurchaseRequisition[];
  purchaseOrders: PurchaseOrder[];
  productionOrders: ProductionOrder[];
  ncrs: NcrRecord[];
  invoices: Invoice[];
  assets: MachineAsset[];
  maintOrders: MaintenanceOrder[];
  packingLists: PackingList[];
  shipments: Shipment[];
  tickets: SupportTicket[];
  auditLogs: { id: number; username: string; action: string; entityName: string; details: string; createdAt: string }[];
  onNavigate: (tab: string) => void;
}

const BANNER_THEMES: Record<string, { bg: string; badge: string }> = {
  ERP_ADMIN: { bg: 'linear-gradient(135deg, #0f172a 0%, #1e3a8a 100%)', badge: 'System Administrator' },
  SALES_MANAGER: { bg: 'linear-gradient(135deg, #1e3a8a 0%, #2563eb 100%)', badge: 'Sales & Merchandising' },
  PROCUREMENT_OFFICER: { bg: 'linear-gradient(135deg, #065f46 0%, #059669 100%)', badge: 'Supply Chain & Purchasing' },
  WAREHOUSE_OFFICER: { bg: 'linear-gradient(135deg, #7c2d12 0%, #d97706 100%)', badge: 'Warehouse & Logistics' },
  PRODUCTION_MANAGER: { bg: 'linear-gradient(135deg, #312e81 0%, #4f46e5 100%)', badge: 'Manufacturing Operations' },
  QUALITY_INSPECTOR: { bg: 'linear-gradient(135deg, #7f1d1d 0%, #dc2626 100%)', badge: 'Quality Assurance' },
  ACCOUNTANT: { bg: 'linear-gradient(135deg, #134e4a 0%, #0d9488 100%)', badge: 'Finance & Costing' },
  EXECUTIVE: { bg: 'linear-gradient(135deg, #1e293b 0%, #334155 100%)', badge: 'Executive Board' },
};

export const DashboardView: React.FC<Props> = ({
  user,
  dashboard,
  roleDashboard,
  customers,
  styles,
  quotations,
  orders,
  suppliers,
  items,
  balances,
  warehouses,
  batches,
  movements,
  requisitions,
  purchaseOrders,
  productionOrders,
  ncrs,
  invoices,
  assets,
  maintOrders,
  packingLists,
  shipments,
  tickets,
  auditLogs,
  onNavigate,
}) => {
  const role = user.roleCode;
  const theme = BANNER_THEMES[role] || BANNER_THEMES.ERP_ADMIN;
  const metrics = roleDashboard?.roleMetrics;

  const getOnHandForItem = (itemId: number) =>
    balances.filter((b) => b.itemId === itemId).reduce((acc, b) => acc + b.onHandQty, 0);

  const getReservedForItem = (itemId: number) =>
    balances.filter((b) => b.itemId === itemId).reduce((acc, b) => acc + b.reservedQty, 0);

  const roleScopedItems: Item[] =
    roleDashboard?.roleItems && roleDashboard.roleItems.length > 0 ? roleDashboard.roleItems : items;

  const renderBanner = (actions: { label: string; tab: string }[]) => (
    <div className="role-banner" style={{ background: theme.bg }}>
      <div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 4 }}>
          <span
            style={{
              padding: '3px 9px',
              borderRadius: 999,
              fontSize: 11,
              fontWeight: 700,
              background: 'rgba(255,255,255,0.18)',
              color: '#fff',
            }}
          >
            {theme.badge} · {user.departmentCode}
          </span>
          <span style={{ fontSize: 12, color: 'rgba(255,255,255,0.8)' }}>
            Signed in as <strong>{user.fullName}</strong>
          </span>
        </div>
        <h2 style={{ margin: 0, fontSize: 21, fontWeight: 800, letterSpacing: '-0.3px' }}>
          {roleDashboard?.workspaceTitle || 'Daya Apparel 360 Workspace'}
        </h2>
        <p style={{ margin: '4px 0 0', fontSize: 13, color: 'rgba(255,255,255,0.85)' }}>
          {roleDashboard?.workspaceSubtitle}
        </p>
      </div>
      <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
        {actions.map((a) => (
          <button
            key={a.tab + a.label}
            className="btn"
            onClick={() => onNavigate(a.tab)}
            style={{
              background: 'rgba(255,255,255,0.95)',
              color: '#0f172a',
              border: 'none',
              padding: '8px 14px',
            }}
          >
            {a.label} <ArrowRight size={13} />
          </button>
        ))}
      </div>
    </div>
  );

  // =========================================================================
  // 1. SALES MANAGER DASHBOARD
  // =========================================================================
  if (role === 'SALES_MANAGER') {
    const activeOrders = orders.filter((o) => !['COMPLETED', 'CANCELLED'].includes(o.status));
    const draftOrders = orders.filter((o) => o.status === 'DRAFT');
    const finishedItems = roleScopedItems.filter((i) => i.itemType === 'FINISHED_GOOD');
    const fgWh = warehouses.find((w) => w.warehouseType === 'FINISHED_GOODS');

    return (
      <div>
        {renderBanner([
          { label: 'Manage Sales Orders', tab: 'sales' },
          { label: 'Finished Goods Stock', tab: 'inventory' },
          { label: 'Export & Shipments', tab: 'export' },
        ])}

        <div className="grid-4">
          <div className="kpi-card">
            <div className="kpi-label">Active Sales Pipeline</div>
            <div className="kpi-value">${(metrics?.activePipelineValue ?? 0).toLocaleString()}</div>
            <div className="kpi-sub">{activeOrders.length} active buyer orders</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Draft Orders Pending MRP</div>
            <div className="kpi-value" style={{ color: '#b45309' }}>{draftOrders.length}</div>
            <div className="kpi-sub">Ready for confirmation &amp; stock reservation</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Active Export Buyers</div>
            <div className="kpi-value" style={{ color: '#1d4ed8' }}>{metrics?.activeCustomersCount ?? customers.length}</div>
            <div className="kpi-sub">{quotations.length} quotations on record</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">On-Time Delivery (OTD)</div>
            <div className="kpi-value" style={{ color: '#15803d' }}>{dashboard?.onTimeDeliveryPct ?? 100}%</div>
            <div className="kpi-sub">{shipments.filter((s) => s.status === 'BOOKED').length} booked export shipments</div>
          </div>
        </div>

        <div className="grid-2">
          <div className="card">
            <div className="card-header">
              <h3 className="card-title"><ShoppingBag size={15} style={{ verticalAlign: 'text-bottom', marginRight: 6 }} />Sales Order Priority Queue</h3>
              <button className="btn btn-primary btn-sm" onClick={() => onNavigate('sales')}>Open Sales &amp; CRM</button>
            </div>
            <table>
              <thead>
                <tr><th>Order #</th><th>Buyer</th><th>Amount</th><th>Delivery</th><th>Status</th></tr>
              </thead>
              <tbody>
                {activeOrders.slice(0, 7).map((o) => {
                  const cust = customers.find((c) => c.id === o.customerId);
                  return (
                    <tr key={o.id}>
                      <td><strong>{o.orderNumber}</strong></td>
                      <td>{cust?.customerName || `Customer #${o.customerId}`}</td>
                      <td>${o.totalAmount.toLocaleString()}</td>
                      <td>{o.requiredDeliveryDate}</td>
                      <td><StatusBadge status={o.status} /></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>

            <h4 style={{ margin: '16px 0 8px', fontSize: 13 }}>Open Buyer Quotations</h4>
            <table>
              <thead>
                <tr><th>Quote #</th><th>Buyer</th><th>Qty</th><th>FOB</th><th>Valid Until</th><th>Status</th></tr>
              </thead>
              <tbody>
                {quotations.slice(0, 5).map((q) => {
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

          <div className="card">
            <div className="card-header">
              <h3 className="card-title">{roleDashboard?.itemScopeTitle || 'Finished Garment Export Catalog'}</h3>
              <span className="badge badge-blue">{finishedItems.length} Export SKUs</span>
            </div>
            <table>
              <thead>
                <tr><th>SKU</th><th>Garment Item</th><th>FG Ready</th><th>Reserved</th><th>Std Cost</th></tr>
              </thead>
              <tbody>
                {finishedItems.map((it) => {
                  const fgBal = fgWh
                    ? balances.find((b) => b.warehouseId === fgWh.id && b.itemId === it.id)
                    : undefined;
                  const onHand = fgBal ? fgBal.onHandQty : getOnHandForItem(it.id);
                  const res = fgBal ? fgBal.reservedQty : getReservedForItem(it.id);
                  return (
                    <tr key={it.id}>
                      <td><code>{it.itemCode}</code></td>
                      <td><strong>{it.itemName}</strong></td>
                      <td style={{ color: '#15803d', fontWeight: 700 }}>{onHand.toLocaleString()} {it.uom}</td>
                      <td>{res.toLocaleString()}</td>
                      <td>${it.standardCost}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>

            <h4 style={{ margin: '16px 0 8px', fontSize: 13 }}>Garment Style Target FOB &amp; SAM</h4>
            <table>
              <thead>
                <tr><th>Style Code</th><th>Style Name</th><th>Category</th><th>SAM</th><th>Target FOB</th></tr>
              </thead>
              <tbody>
                {styles.map((s) => (
                  <tr key={s.id}>
                    <td><strong>{s.styleCode}</strong></td>
                    <td>{s.styleName}</td>
                    <td><span className="badge badge-slate">{s.category}</span></td>
                    <td>{s.standardSam}m</td>
                    <td style={{ fontWeight: 700 }}>${s.targetFobPrice}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    );
  }

  // =========================================================================
  // 2. PROCUREMENT OFFICER DASHBOARD
  // =========================================================================
  if (role === 'PROCUREMENT_OFFICER') {
    const openPrs = requisitions.filter((r) => r.status === 'OPEN');
    const pendingPos = purchaseOrders.filter((p) => p.status === 'PENDING_APPROVAL');
    const lowItems = roleScopedItems.filter((it) => getOnHandForItem(it.id) <= it.reorderLevel);

    return (
      <div>
        {renderBanner([
          { label: 'Convert PRs & Approve POs', tab: 'purchasing' },
          { label: 'Raw Material Stock', tab: 'inventory' },
          { label: 'Supplier AP Invoices', tab: 'finance' },
        ])}

        <div className="grid-4">
          <div className="kpi-card">
            <div className="kpi-label">Open Shortage PRs</div>
            <div className="kpi-value" style={{ color: '#b45309' }}>{openPrs.length}</div>
            <div className="kpi-sub">MRP shortages awaiting PO conversion</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">POs Pending Approval</div>
            <div className="kpi-value" style={{ color: '#1d4ed8' }}>{pendingPos.length}</div>
            <div className="kpi-sub">Total POs tracked: {purchaseOrders.length}</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Open PO Spend Commitment</div>
            <div className="kpi-value">${(metrics?.openPoCommitment ?? 0).toLocaleString()}</div>
            <div className="kpi-sub">{suppliers.length} approved textile &amp; trim suppliers</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Materials Below Reorder</div>
            <div className="kpi-value" style={{ color: lowItems.length > 0 ? '#b91c1c' : '#15803d' }}>{lowItems.length}</div>
            <div className="kpi-sub">Out of {roleScopedItems.length} procurable SKUs</div>
          </div>
        </div>

        <div className="grid-2">
          <div className="card">
            <div className="card-header">
              <h3 className="card-title"><ShoppingCart size={15} style={{ verticalAlign: 'text-bottom', marginRight: 6 }} />MRP Shortage Requisitions &amp; Pending POs</h3>
              <button className="btn btn-primary btn-sm" onClick={() => onNavigate('purchasing')}>Open Purchasing</button>
            </div>
            <table>
              <thead>
                <tr><th>PR #</th><th>Material</th><th>Shortage Qty</th><th>Status</th></tr>
              </thead>
              <tbody>
                {requisitions.map((r) => {
                  const it = items.find((i) => i.id === r.itemId);
                  return (
                    <tr key={r.id}>
                      <td><strong>{r.reqNumber}</strong></td>
                      <td>{it?.itemName || `Item #${r.itemId}`}</td>
                      <td style={{ color: '#b91c1c', fontWeight: 700 }}>{r.shortageQty.toLocaleString()} {it?.uom}</td>
                      <td><StatusBadge status={r.status} /></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>

            <h4 style={{ margin: '16px 0 8px', fontSize: 13 }}>Approved Textile &amp; Trim Suppliers</h4>
            <table>
              <thead>
                <tr><th>Code</th><th>Supplier Name</th><th>Country</th><th>Lead Time</th><th>Status</th></tr>
              </thead>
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

          <div className="card">
            <div className="card-header">
              <h3 className="card-title">{roleDashboard?.itemScopeTitle || 'Procurable Material & Reorder Watchlist'}</h3>
              <span className="badge badge-amber">{roleScopedItems.length} Material SKUs</span>
            </div>
            <table>
              <thead>
                <tr><th>Code</th><th>Material</th><th>Type</th><th>On-Hand</th><th>Reorder</th><th>Health</th></tr>
              </thead>
              <tbody>
                {roleScopedItems.map((it) => {
                  const onHand = getOnHandForItem(it.id);
                  const low = onHand <= it.reorderLevel;
                  return (
                    <tr key={it.id}>
                      <td><code>{it.itemCode}</code></td>
                      <td><strong>{it.itemName}</strong></td>
                      <td><span className="badge badge-slate">{it.itemType}</span></td>
                      <td style={{ fontWeight: 700, color: low ? '#b91c1c' : '#15803d' }}>
                        {onHand.toLocaleString()} {it.uom}
                      </td>
                      <td>{it.reorderLevel.toLocaleString()}</td>
                      <td><StatusBadge status={low ? 'HIGH' : 'ACTIVE'} /></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    );
  }

  // =========================================================================
  // 3. WAREHOUSE OFFICER DASHBOARD
  // =========================================================================
  if (role === 'WAREHOUSE_OFFICER') {
    const awaitingGrn = purchaseOrders.filter((p) => ['APPROVED', 'PARTIALLY_RECEIVED'].includes(p.status));
    const bookedShipments = shipments.filter((s) => s.status === 'BOOKED');

    return (
      <div>
        {renderBanner([
          { label: 'Post Goods Receipt & Stock', tab: 'inventory' },
          { label: 'Dispatch Booked Shipments', tab: 'export' },
          { label: 'View Approved POs', tab: 'purchasing' },
        ])}

        <div className="grid-4">
          <div className="kpi-card">
            <div className="kpi-label">Total Inventory Valuation</div>
            <div className="kpi-value">${(dashboard?.inventoryValuation ?? 0).toLocaleString()}</div>
            <div className="kpi-sub">Across {warehouses.length} Colombo warehouses</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Inbound POs Awaiting GRN</div>
            <div className="kpi-value" style={{ color: '#b45309' }}>{awaitingGrn.length}</div>
            <div className="kpi-sub">Ready for receiving &amp; batch barcoding</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Active Material Batches</div>
            <div className="kpi-value" style={{ color: '#1d4ed8' }}>{batches.length}</div>
            <div className="kpi-sub">{movements.length} recent stock movements logged</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Outbound Shipments Booked</div>
            <div className="kpi-value" style={{ color: '#15803d' }}>{bookedShipments.length}</div>
            <div className="kpi-sub">{packingLists.length} export packing lists ready</div>
          </div>
        </div>

        <div className="grid-2">
          <div className="card">
            <div className="card-header">
              <h3 className="card-title"><WarehouseIcon size={15} style={{ verticalAlign: 'text-bottom', marginRight: 6 }} />Inbound Dock &amp; Outbound Dispatch Queue</h3>
              <button className="btn btn-primary btn-sm" onClick={() => onNavigate('inventory')}>Open Warehouse</button>
            </div>
            <h4 style={{ margin: '0 0 8px', fontSize: 13 }}>Approved POs Ready for Goods Receipt</h4>
            <table>
              <thead>
                <tr><th>PO #</th><th>Material</th><th>Ordered</th><th>Received</th><th>ETA</th><th>Status</th></tr>
              </thead>
              <tbody>
                {awaitingGrn.map((po) => {
                  const it = items.find((i) => i.id === po.itemId);
                  return (
                    <tr key={po.id}>
                      <td><strong>{po.poNumber}</strong></td>
                      <td>{it?.itemName || `Item #${po.itemId}`}</td>
                      <td>{po.orderedQty.toLocaleString()}</td>
                      <td>{po.receivedQty.toLocaleString()}</td>
                      <td>{po.expectedDeliveryDate}</td>
                      <td><StatusBadge status={po.status} /></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>

            <h4 style={{ margin: '16px 0 8px', fontSize: 13 }}>Booked Export Shipments Awaiting Dispatch</h4>
            <table>
              <thead>
                <tr><th>Shipment #</th><th>Container</th><th>Destination Port</th><th>Planned Date</th><th>Status</th></tr>
              </thead>
              <tbody>
                {bookedShipments.map((s) => (
                  <tr key={s.id}>
                    <td><strong>{s.shipmentNumber}</strong></td>
                    <td><code>{s.containerNumber}</code></td>
                    <td>{s.destinationPort}</td>
                    <td>{s.plannedDispatchDate}</td>
                    <td><StatusBadge status={s.status} /></td>
                  </tr>
                ))}
                {bookedShipments.length === 0 && (
                  <tr><td colSpan={5} style={{ color: '#64748b' }}>All booked shipments have been dispatched.</td></tr>
                )}
              </tbody>
            </table>
          </div>

          <div className="card">
            <div className="card-header">
              <h3 className="card-title">{roleDashboard?.itemScopeTitle || 'Warehouse Physical Stock & Bin Catalog'}</h3>
              <span className="badge badge-blue">{roleScopedItems.length} Stocked SKUs</span>
            </div>
            <table>
              <thead>
                <tr><th>Code</th><th>Item</th><th>Warehouse</th><th>On-Hand</th><th>Reserved</th><th>Available</th></tr>
              </thead>
              <tbody>
                {balances.slice(0, 12).map((b) => {
                  const it = items.find((i) => i.id === b.itemId);
                  const wh = warehouses.find((w) => w.id === b.warehouseId);
                  return (
                    <tr key={b.id}>
                      <td><code>{it?.itemCode}</code></td>
                      <td><strong>{it?.itemName}</strong></td>
                      <td><span className="badge badge-slate">{wh?.warehouseCode || `WH-${b.warehouseId}`}</span></td>
                      <td>{b.onHandQty.toLocaleString()}</td>
                      <td style={{ color: '#b45309' }}>{b.reservedQty.toLocaleString()}</td>
                      <td style={{ color: b.availableQty > 0 ? '#15803d' : '#b91c1c', fontWeight: 700 }}>
                        {b.availableQty.toLocaleString()}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    );
  }

  // =========================================================================
  // 4. PRODUCTION MANAGER DASHBOARD
  // =========================================================================
  if (role === 'PRODUCTION_MANAGER') {
    const activeProds = productionOrders.filter((p) => p.status !== 'COMPLETED');
    const pmDue = assets.filter((a) => a.status === 'PM_DUE' || a.currentOperatingHours >= a.nextPmHours);

    return (
      <div>
        {renderBanner([
          { label: 'Floor WIP & Production', tab: 'manufacturing' },
          { label: 'Machines & PM Orders', tab: 'maintenance' },
          { label: 'Quality & CAPA', tab: 'quality' },
        ])}

        <div className="grid-4">
          <div className="kpi-card">
            <div className="kpi-label">Output Achievement</div>
            <div className="kpi-value" style={{ color: '#1d4ed8' }}>{dashboard?.productionOutputPct ?? 0}%</div>
            <div className="kpi-sub">Completed vs. Planned garments</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Active Production Orders</div>
            <div className="kpi-value">{activeProds.length}</div>
            <div className="kpi-sub">{productionOrders.length} total floor orders</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Machines Due for 500-hr PM</div>
            <div className="kpi-value" style={{ color: pmDue.length > 0 ? '#b91c1c' : '#15803d' }}>{pmDue.length}</div>
            <div className="kpi-sub">{maintOrders.filter((m) => m.status !== 'COMPLETED').length} open work orders</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Open NCRs Requiring CAPA</div>
            <div className="kpi-value" style={{ color: '#b45309' }}>{dashboard?.openNcrs ?? 0}</div>
            <div className="kpi-sub">Defect Rate: {dashboard?.defectRatePct ?? 0}%</div>
          </div>
        </div>

        <div className="grid-2">
          <div className="card">
            <div className="card-header">
              <h3 className="card-title"><Factory size={15} style={{ verticalAlign: 'text-bottom', marginRight: 6 }} />Sewing Line Production Progress</h3>
              <button className="btn btn-primary btn-sm" onClick={() => onNavigate('manufacturing')}>Open Floor Control</button>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {productionOrders.slice(0, 6).map((p) => {
                const pct = p.plannedQty > 0 ? Math.min(100, Math.round((p.completedQty * 100) / p.plannedQty)) : 0;
                return (
                  <div key={p.id} style={{ padding: 10, border: '1px solid #e2e8f0', borderRadius: 8 }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
                      <strong>{p.prodOrderNumber} · {p.productionLine}</strong>
                      <StatusBadge status={p.status} />
                    </div>
                    <div className="progress-track">
                      <div className="progress-fill" style={{ width: `${pct}%`, background: pct === 100 ? '#15803d' : '#1d4ed8' }} />
                    </div>
                    <div style={{ fontSize: 12, color: '#64748b', marginTop: 4 }}>
                      {p.completedQty.toLocaleString()} / {p.plannedQty.toLocaleString()} pcs ({pct}%)
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h3 className="card-title">Machine Preventive Maintenance &amp; BOM Materials</h3>
            </div>
            <table>
              <thead><tr><th>Asset</th><th>Line</th><th>Hours / Next PM</th><th>Status</th></tr></thead>
              <tbody>
                {assets.map((a) => (
                  <tr key={a.id}>
                    <td><strong>{a.assetCode}</strong><br /><span style={{ fontSize: 11, color: '#64748b' }}>{a.assetName}</span></td>
                    <td>{a.productionLine}</td>
                    <td>{a.currentOperatingHours} / {a.nextPmHours} hrs</td>
                    <td><StatusBadge status={a.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    );
  }

  // =========================================================================
  // 5. QUALITY INSPECTOR DASHBOARD
  // =========================================================================
  if (role === 'QUALITY_INSPECTOR') {
    const insps = dashboard?.inspections || [];
    const openNcrs = ncrs.filter((n) => n.status !== 'CLOSED');

    return (
      <div>
        {renderBanner([
          { label: 'Record AQL Inspection', tab: 'quality' },
          { label: 'Production Floor WIP', tab: 'manufacturing' },
          { label: 'Incoming Batches', tab: 'inventory' },
        ])}

        <div className="grid-4">
          <div className="kpi-card">
            <div className="kpi-label">Plant Defect Rate</div>
            <div className="kpi-value" style={{ color: (dashboard?.defectRatePct ?? 0) > 2.5 ? '#b91c1c' : '#15803d' }}>
              {dashboard?.defectRatePct ?? 0}%
            </div>
            <div className="kpi-sub">AQL Threshold: 2.50%</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Total Inspections Logged</div>
            <div className="kpi-value">{insps.length}</div>
            <div className="kpi-sub">Incoming, Inline &amp; Final stages</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Open NCRs</div>
            <div className="kpi-value" style={{ color: '#b45309' }}>{openNcrs.length}</div>
            <div className="kpi-sub">Requiring CAPA &amp; closure</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Inspectable Catalog SKUs</div>
            <div className="kpi-value">{roleScopedItems.length}</div>
            <div className="kpi-sub">Fabrics &amp; Finished Garments</div>
          </div>
        </div>

        <div className="grid-2">
          <div className="card">
            <div className="card-header">
              <h3 className="card-title"><ShieldCheck size={15} style={{ verticalAlign: 'text-bottom', marginRight: 6 }} />Recent AQL Inspections</h3>
              <button className="btn btn-primary btn-sm" onClick={() => onNavigate('quality')}>Open Quality</button>
            </div>
            <table>
              <thead><tr><th>Inspection #</th><th>Stage</th><th>Inspected</th><th>Defects</th><th>Rate</th><th>Result</th></tr></thead>
              <tbody>
                {insps.slice(0, 8).map((q) => (
                  <tr key={q.id}>
                    <td><strong>{q.inspectionNumber}</strong></td>
                    <td>{q.stage}</td>
                    <td>{q.inspectedQty}</td>
                    <td>{q.defectiveQty}</td>
                    <td>{q.defectRatePct}%</td>
                    <td><StatusBadge status={q.result} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="card">
            <div className="card-header">
              <h3 className="card-title">Non-Conformance Reports (NCR) &amp; QA Item Scope</h3>
            </div>
            <table>
              <thead><tr><th>NCR #</th><th>Severity</th><th>Issue</th><th>Status</th></tr></thead>
              <tbody>
                {ncrs.map((n) => (
                  <tr key={n.id}>
                    <td><strong>{n.ncrNumber}</strong></td>
                    <td><StatusBadge status={n.severity} /></td>
                    <td style={{ fontSize: 12 }}>{n.issueDescription}</td>
                    <td><StatusBadge status={n.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    );
  }

  // =========================================================================
  // 6. ACCOUNTANT DASHBOARD
  // =========================================================================
  if (role === 'ACCOUNTANT') {
    const unpaidInvoices = invoices.filter((i) => i.status !== 'PAID');

    return (
      <div>
        {renderBanner([
          { label: 'Costing & Invoices', tab: 'finance' },
          { label: 'Sales Orders', tab: 'sales' },
          { label: 'Purchase Orders', tab: 'purchasing' },
        ])}

        <div className="grid-4">
          <div className="kpi-card">
            <div className="kpi-label">Costed Order Revenue</div>
            <div className="kpi-value" style={{ color: '#1d4ed8' }}>${(dashboard?.costedRevenue ?? 0).toLocaleString()}</div>
            <div className="kpi-sub">{(dashboard?.orderCostings || []).length} costed export orders</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Costed Gross Profit</div>
            <div className="kpi-value" style={{ color: '#15803d' }}>${(dashboard?.costedGrossProfit ?? 0).toLocaleString()}</div>
            <div className="kpi-sub">6-Bucket Costing Model</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">AR Outstanding (Buyers)</div>
            <div className="kpi-value" style={{ color: '#b45309' }}>${(metrics?.arOutstanding ?? 0).toLocaleString()}</div>
            <div className="kpi-sub">Open customer export receivables</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">AP Outstanding (Suppliers)</div>
            <div className="kpi-value">${(metrics?.apOutstanding ?? 0).toLocaleString()}</div>
            <div className="kpi-sub">Open textile &amp; trim payables</div>
          </div>
        </div>

        <div className="grid-2">
          <div className="card">
            <div className="card-header">
              <h3 className="card-title"><DollarSign size={15} style={{ verticalAlign: 'text-bottom', marginRight: 6 }} />Open Invoices Requiring Settlement</h3>
              <button className="btn btn-primary btn-sm" onClick={() => onNavigate('finance')}>Open Finance</button>
            </div>
            <table>
              <thead><tr><th>Invoice #</th><th>Type</th><th>Party</th><th>Outstanding</th><th>Due</th><th>Status</th></tr></thead>
              <tbody>
                {unpaidInvoices.map((inv) => (
                  <tr key={inv.id}>
                    <td><strong>{inv.invoiceNumber}</strong></td>
                    <td><span className="badge badge-slate">{inv.invoiceType}</span></td>
                    <td>{inv.partyName}</td>
                    <td style={{ fontWeight: 700 }}>${(inv.totalAmount - inv.paidAmount).toLocaleString()}</td>
                    <td>{inv.dueDate}</td>
                    <td><StatusBadge status={inv.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="card">
            <div className="card-header"><h3 className="card-title">Order Profitability Summary</h3></div>
            <table>
              <thead><tr><th>Order</th><th>Total Cost</th><th>Cost/Pc</th><th>Gross Profit</th><th>Margin</th></tr></thead>
              <tbody>
                {(dashboard?.orderCostings || []).map((oc) => (
                  <tr key={oc.id}>
                    <td><strong>{oc.orderNumber}</strong></td>
                    <td>${oc.totalCost.toLocaleString()}</td>
                    <td>${oc.costPerGarment}</td>
                    <td style={{ color: '#15803d', fontWeight: 700 }}>${oc.grossProfit.toLocaleString()}</td>
                    <td><StatusBadge status={`${oc.grossMarginPct}%`} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    );
  }

  // =========================================================================
  // 7. ERP_ADMIN & EXECUTIVE DASHBOARD (Control Tower)
  // =========================================================================
  const so1 = orders.find((o) => o.orderNumber === 'SO-2024-0001') || orders[0];
  const prDone = requisitions.some((r) => r.status === 'CONVERTED') || purchaseOrders.length > 0;
  const grDone = purchaseOrders.some((p) => p.status === 'RECEIVED');
  const prodReleased = productionOrders.some((p) => ['RELEASED', 'IN_PROGRESS', 'COMPLETED'].includes(p.status));
  const prodDone = productionOrders.some((p) => p.status === 'COMPLETED');
  const qaPass = (dashboard?.inspections || []).some((q) => q.stage === 'FINAL' && q.result === 'PASSED');
  const costDone = (dashboard?.orderCostings || []).length > 0;
  const shipDone = shipments.some((s) => ['DISPATCHED', 'DELIVERED'].includes(s.status));

  const pipeline = [
    { label: '1. Confirm Sales Order & Auto-MRP', done: !!so1 && so1.status !== 'DRAFT', tab: 'sales' },
    { label: '2. Convert Shortage PR to Approved PO', done: purchaseOrders.some((p) => ['APPROVED', 'RECEIVED'].includes(p.status)) && prDone, tab: 'purchasing' },
    { label: '3. Post Warehouse Goods Receipt (+3,000m)', done: grDone, tab: 'inventory' },
    { label: '4. Release Production & Complete WIP', done: prodReleased && prodDone, tab: 'manufacturing' },
    { label: '5. Quality Inspection, NCR & Final Pass', done: qaPass, tab: 'quality' },
    { label: '6. Calculate 6-Bucket Order Costing', done: costDone, tab: 'finance' },
    { label: '7. Pack & Dispatch Export Shipment', done: shipDone, tab: 'export' },
  ];

  const categories = ['FABRIC', 'ACCESSORY', 'PACKAGING', 'FINISHED_GOOD'];

  return (
    <div>
      {renderBanner([
        { label: 'Sales & Orders', tab: 'sales' },
        { label: 'Purchasing & PRs', tab: 'purchasing' },
        { label: 'Warehouse & Stock', tab: 'inventory' },
        { label: 'Users & Audit', tab: 'admin' },
      ])}

      <div className="grid-4">
        <div className="kpi-card">
          <div className="kpi-label">Open Sales Orders</div>
          <div className="kpi-value">{dashboard?.openOrders ?? 0}</div>
          <div className="kpi-sub">Total Orders: {dashboard?.totalOrders ?? 0} · Pipeline ${(metrics?.activePipelineValue ?? 0).toLocaleString()}</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Production Output Achievement</div>
          <div className="kpi-value">{dashboard?.productionOutputPct ?? 0}%</div>
          <div className="kpi-sub">Completed vs. Planned garments</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Quality Defect Rate</div>
          <div className="kpi-value" style={{ color: (dashboard?.defectRatePct ?? 0) > 2.5 ? '#b91c1c' : '#15803d' }}>
            {dashboard?.defectRatePct ?? 0}%
          </div>
          <div className="kpi-sub">Open NCRs: {dashboard?.openNcrs ?? 0}</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">On-Time Delivery (OTD)</div>
          <div className="kpi-value">{dashboard?.onTimeDeliveryPct ?? 100}%</div>
          <div className="kpi-sub">Inventory Value: ${(dashboard?.inventoryValuation ?? 0).toLocaleString()}</div>
        </div>
      </div>

      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Order-to-Export Guided Lifecycle (SO-2024-0001)</h3>
            <span className="badge badge-blue">Live Benchmark</span>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
            {pipeline.map((step) => (
              <div
                key={step.label}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  padding: '8px 12px',
                  borderRadius: 8,
                  background: step.done ? '#f0fdf4' : '#f8fafc',
                  border: '1px solid #e2e8f0',
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  {step.done ? <CheckCircle2 size={16} color="#15803d" /> : <Circle size={16} color="#94a3b8" />}
                  <span style={{ fontWeight: 500, fontSize: 13 }}>{step.label}</span>
                </div>
                <button className="btn btn-outline btn-sm" onClick={() => onNavigate(step.tab)}>
                  Open <ArrowRight size={12} />
                </button>
              </div>
            ))}
          </div>

          <h4 style={{ margin: '18px 0 8px', fontSize: 13 }}>Enterprise Master Item Catalog by Category</h4>
          <table>
            <thead><tr><th>Category</th><th>SKU Count</th><th>Total Units On-Hand</th><th>Low Stock Alerts</th></tr></thead>
            <tbody>
              {categories.map((cat) => {
                const catItems = items.filter((i) => i.itemType === cat);
                const units = catItems.reduce((acc, i) => acc + getOnHandForItem(i.id), 0);
                const low = catItems.filter((i) => getOnHandForItem(i.id) <= i.reorderLevel).length;
                return (
                  <tr key={cat}>
                    <td><span className="badge badge-blue">{cat}</span></td>
                    <td><strong>{catItems.length}</strong> SKUs</td>
                    <td>{units.toLocaleString()}</td>
                    <td style={{ color: low > 0 ? '#b91c1c' : '#15803d', fontWeight: 700 }}>
                      {low > 0 ? `${low} below reorder` : 'Healthy'}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>

        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Operational Alerts &amp; Financial Summary</h3>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10, marginBottom: 16 }}>
            <div style={{ padding: 12, background: '#fffbeb', borderRadius: 8, border: '1px solid #fde68a' }}>
              <div className="kpi-label"><AlertTriangle size={12} style={{ verticalAlign: 'middle' }} /> Open Shortage PRs</div>
              <div style={{ fontSize: 20, fontWeight: 700, color: '#b45309' }}>{dashboard?.openShortageRequisitions ?? 0}</div>
            </div>
            <div style={{ padding: 12, background: '#fef2f2', borderRadius: 8, border: '1px solid #fecaca' }}>
              <div className="kpi-label"><PackageCheck size={12} style={{ verticalAlign: 'middle' }} /> Machines Due 500-hr PM</div>
              <div style={{ fontSize: 20, fontWeight: 700, color: '#b91c1c' }}>{dashboard?.pmDueAssets ?? 0}</div>
            </div>
            <div style={{ padding: 12, background: '#eff6ff', borderRadius: 8, border: '1px solid #bfdbfe' }}>
              <div className="kpi-label"><DollarSign size={12} style={{ verticalAlign: 'middle' }} /> Costed Order Revenue</div>
              <div style={{ fontSize: 20, fontWeight: 700, color: '#1d4ed8' }}>${(dashboard?.costedRevenue ?? 0).toLocaleString()}</div>
            </div>
            <div style={{ padding: 12, background: '#f0fdf4', borderRadius: 8, border: '1px solid #bbf7d0' }}>
              <div className="kpi-label"><Truck size={12} style={{ verticalAlign: 'middle' }} /> Costed Gross Profit</div>
              <div style={{ fontSize: 20, fontWeight: 700, color: '#15803d' }}>${(dashboard?.costedGrossProfit ?? 0).toLocaleString()}</div>
            </div>
          </div>

          <h4 style={{ margin: '0 0 8px', fontSize: 13 }}>Recent Order Profitability</h4>
          <table>
            <thead>
              <tr><th>Order</th><th>Total Cost</th><th>Cost/Pc</th><th>Gross Profit</th><th>Margin</th></tr>
            </thead>
            <tbody>
              {(dashboard?.orderCostings || []).slice(0, 5).map((oc) => (
                <tr key={oc.id}>
                  <td><strong>{oc.orderNumber}</strong></td>
                  <td>${oc.totalCost.toLocaleString()}</td>
                  <td>${oc.costPerGarment}</td>
                  <td style={{ color: '#15803d', fontWeight: 600 }}>${oc.grossProfit.toLocaleString()}</td>
                  <td><StatusBadge status={`${oc.grossMarginPct}%`} /></td>
                </tr>
              ))}
            </tbody>
          </table>

          <h4 style={{ margin: '16px 0 8px', fontSize: 13 }}>
            <ClipboardList size={13} style={{ verticalAlign: 'middle', marginRight: 4 }} />
            Recent Governance &amp; Support Activity ({tickets.filter((t) => t.status === 'OPEN').length} Open Tickets)
          </h4>
          <table>
            <thead><tr><th>User</th><th>Action</th><th>Entity</th><th>Details</th></tr></thead>
            <tbody>
              {auditLogs.slice(0, 5).map((a) => (
                <tr key={a.id}>
                  <td><strong>{a.username}</strong></td>
                  <td><code>{a.action}</code></td>
                  <td>{a.entityName}</td>
                  <td style={{ fontSize: 12 }}>{a.details}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
# frontend update on 2024-09-24
