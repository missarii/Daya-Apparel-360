import React, { useCallback, useEffect, useState } from 'react';
import {
  Account, Customer, ErpUser, ExecutiveDashboard, InventoryBalance, Invoice, Item, MachineAsset,
  MaintenanceOrder, MaterialBatch, NcrRecord, OrderCosting, OrderProject, PackingList, ProductStyle,
  ProductionOrder, PurchaseOrder, PurchaseRequisition, QualityInspection, Quotation, RoleDashboard,
  SalesOrder, Shipment, StockMovement, Supplier, SupportTicket, Warehouse as WarehouseModel,
} from './types/erp';
import { apiFetch, getToken, setToken } from './services/api';
import { LoginPage } from './pages/LoginPage';
import { DashboardView } from './modules/DashboardView';
import { SalesCrmView } from './modules/SalesCrmView';
import { PurchasingView, InventoryView } from './modules/PurchasingInventoryView';
import { ManufacturingView, QualityView } from './modules/ManufacturingQualityView';
import { FinanceView, ExportView } from './modules/FinanceExportView';
import { ProjectsMaintenanceView, AdminSupportView } from './modules/OpsGovernanceView';
import {
  LayoutDashboard, ShoppingBag, ShoppingCart, Warehouse, Factory, ShieldAlert,
  DollarSign, Wrench, Ship, LifeBuoy, LogOut, RefreshCw, X,
} from 'lucide-react';

const NAV_ITEMS = [
  { id: 'dashboard', label: 'Role Dashboard', icon: LayoutDashboard },
  { id: 'sales', label: 'Sales & CRM', icon: ShoppingBag },
  { id: 'purchasing', label: 'Purchasing & SCM', icon: ShoppingCart },
  { id: 'inventory', label: 'Warehouse & Inventory', icon: Warehouse },
  { id: 'manufacturing', label: 'Manufacturing & WIP', icon: Factory },
  { id: 'quality', label: 'Quality & NCR', icon: ShieldAlert },
  { id: 'finance', label: 'Finance & Costing', icon: DollarSign },
  { id: 'maintenance', label: 'Projects & Maintenance', icon: Wrench },
  { id: 'export', label: 'Export & Logistics', icon: Ship },
  { id: 'admin', label: 'Org, Support & Audit', icon: LifeBuoy },
];

const ROLE_ALLOWED_MODULES: Record<string, string[]> = {
  ERP_ADMIN: ['dashboard', 'sales', 'purchasing', 'inventory', 'manufacturing', 'quality', 'finance', 'maintenance', 'export', 'admin'],
  SALES_MANAGER: ['dashboard', 'sales', 'inventory', 'export', 'maintenance'],
  PROCUREMENT_OFFICER: ['dashboard', 'purchasing', 'inventory', 'finance'],
  WAREHOUSE_OFFICER: ['dashboard', 'inventory', 'export', 'purchasing', 'quality'],
  PRODUCTION_MANAGER: ['dashboard', 'manufacturing', 'inventory', 'quality', 'maintenance'],
  QUALITY_INSPECTOR: ['dashboard', 'quality', 'manufacturing', 'inventory'],
  ACCOUNTANT: ['dashboard', 'finance', 'sales', 'purchasing', 'admin'],
  EXECUTIVE: ['dashboard', 'sales', 'finance', 'quality', 'export', 'admin'],
};

export function App() {
  const [user, setUser] = useState<ErpUser | null>(null);
  const [authChecked, setAuthChecked] = useState(false);
  const [activeTab, setActiveTab] = useState('dashboard');
  const [toast, setToast] = useState<{ msg: string; err: boolean } | null>(null);

  const [dashboard, setDashboard] = useState<ExecutiveDashboard | null>(null);
  const [roleDashboard, setRoleDashboard] = useState<RoleDashboard | null>(null);
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [styles, setStyles] = useState<ProductStyle[]>([]);
  const [quotations, setQuotations] = useState<Quotation[]>([]);
  const [orders, setOrders] = useState<SalesOrder[]>([]);
  const [suppliers, setSuppliers] = useState<Supplier[]>([]);
  const [items, setItems] = useState<Item[]>([]);
  const [warehouses, setWarehouses] = useState<WarehouseModel[]>([]);
  const [requisitions, setRequisitions] = useState<PurchaseRequisition[]>([]);
  const [purchaseOrders, setPurchaseOrders] = useState<PurchaseOrder[]>([]);
  const [balances, setBalances] = useState<InventoryBalance[]>([]);
  const [batches, setBatches] = useState<MaterialBatch[]>([]);
  const [movements, setMovements] = useState<StockMovement[]>([]);
  const [productionOrders, setProductionOrders] = useState<ProductionOrder[]>([]);
  const [inspections, setInspections] = useState<QualityInspection[]>([]);
  const [ncrs, setNcrs] = useState<NcrRecord[]>([]);
  const [costings, setCostings] = useState<OrderCosting[]>([]);
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [projects, setProjects] = useState<OrderProject[]>([]);
  const [assets, setAssets] = useState<MachineAsset[]>([]);
  const [maintOrders, setMaintOrders] = useState<MaintenanceOrder[]>([]);
  const [packingLists, setPackingLists] = useState<PackingList[]>([]);
  const [shipments, setShipments] = useState<Shipment[]>([]);
  const [tickets, setTickets] = useState<SupportTicket[]>([]);
  const [users, setUsers] = useState<ErpUser[]>([]);
  const [auditLogs, setAuditLogs] = useState<{ id: number; username: string; action: string; entityName: string; details: string; createdAt: string }[]>([]);

  const notify = useCallback((msg: string, err = false) => {
    setToast({ msg, err });
  }, []);

  const loadAll = useCallback(async () => {
    if (!getToken()) return;
    try {
      const [
        dashR, roleDashR, custR, styleR, quoteR, ordR, supR, itemR, whR, reqR, poR,
        balR, batR, movR, prodR, inspR, ncrR, costR, invR, accR,
        prjR, astR, mntR, pklR, shpR, tktR, audR,
      ] = await Promise.all([
        apiFetch<ExecutiveDashboard>('/reports/executive-dashboard'),
        apiFetch<RoleDashboard>('/reports/role-dashboard'),
        apiFetch<Customer[]>('/customers'),
        apiFetch<ProductStyle[]>('/styles'),
        apiFetch<Quotation[]>('/quotations'),
        apiFetch<SalesOrder[]>('/sales-orders'),
        apiFetch<Supplier[]>('/suppliers'),
        apiFetch<Item[]>('/inventory/items'),
        apiFetch<WarehouseModel[]>('/inventory/warehouses'),
        apiFetch<PurchaseRequisition[]>('/purchase-requisitions'),
        apiFetch<PurchaseOrder[]>('/purchase-orders'),
        apiFetch<InventoryBalance[]>('/inventory/balances'),
        apiFetch<MaterialBatch[]>('/inventory/batches'),
        apiFetch<StockMovement[]>('/inventory/movements'),
        apiFetch<ProductionOrder[]>('/production-orders'),
        apiFetch<QualityInspection[]>('/quality-inspections'),
        apiFetch<NcrRecord[]>('/ncr'),
        apiFetch<OrderCosting[]>('/costing'),
        apiFetch<Invoice[]>('/invoices'),
        apiFetch<Account[]>('/accounts'),
        apiFetch<OrderProject[]>('/projects'),
        apiFetch<MachineAsset[]>('/assets'),
        apiFetch<MaintenanceOrder[]>('/maintenance-orders'),
        apiFetch<PackingList[]>('/packing-lists'),
        apiFetch<Shipment[]>('/shipments'),
        apiFetch<SupportTicket[]>('/support-tickets'),
        apiFetch<{ id: number; username: string; action: string; entityName: string; details: string; createdAt: string }[]>('/audit-logs'),
      ]);
      setDashboard(dashR.data);
      setRoleDashboard(roleDashR.data);
      setCustomers(custR.data);
      setStyles(styleR.data);
      setQuotations(quoteR.data);
      setOrders(ordR.data);
      setSuppliers(supR.data);
      setItems(itemR.data);
      setWarehouses(whR.data);
      setRequisitions(reqR.data);
      setPurchaseOrders(poR.data);
      setBalances(balR.data);
      setBatches(batR.data);
      setMovements(movR.data);
      setProductionOrders(prodR.data);
      setInspections(inspR.data);
      setNcrs(ncrR.data);
      setCostings(costR.data);
      setInvoices(invR.data);
      setAccounts(accR.data);
      setProjects(prjR.data);
      setAssets(astR.data);
      setMaintOrders(mntR.data);
      setPackingLists(pklR.data);
      setShipments(shpR.data);
      setTickets(tktR.data);
      setAuditLogs(audR.data);

      if (roleDashR.data.roleCode === 'ERP_ADMIN' || roleDashR.data.roleCode === 'EXECUTIVE') {
        apiFetch<ErpUser[]>('/organization/users')
          .then((uR) => setUsers(uR.data))
          .catch(() => setUsers([]));
      } else {
        setUsers([]);
      }
    } catch (err: unknown) {
      notify(err instanceof Error ? err.message : 'Failed to load ERP data', true);
    }
  }, [notify]);

  useEffect(() => {
    const token = getToken();
    if (!token) {
      setAuthChecked(true);
      return;
    }
    apiFetch<ErpUser>('/auth/me')
      .then((res) => setUser(res.data))
      .catch(() => setToken(null))
      .finally(() => setAuthChecked(true));
  }, []);

  useEffect(() => {
    if (user) {
      setActiveTab('dashboard');
      loadAll();
    } else {
      setRoleDashboard(null);
      setActiveTab('dashboard');
    }
  }, [user, loadAll]);

  const allowedModules = React.useMemo(() => {
    if (!user) return ['dashboard'];
    if (roleDashboard?.allowedModules && roleDashboard.allowedModules.length > 0) {
      return roleDashboard.allowedModules;
    }
    return ROLE_ALLOWED_MODULES[user.roleCode] || ['dashboard'];
  }, [user, roleDashboard]);

  useEffect(() => {
    if (user && !allowedModules.includes(activeTab)) {
      setActiveTab('dashboard');
    }
  }, [user, allowedModules, activeTab]);

  if (!authChecked) {
    return <div style={{ padding: 40, textAlign: 'center' }}>Loading Daya Apparel 360...</div>;
  }

  if (!user) {
    return <LoginPage onLogin={(u) => { setActiveTab('dashboard'); setUser(u); }} />;
  }

  const visibleNavItems = NAV_ITEMS.filter((item) => allowedModules.includes(item.id));
  const currentNav = visibleNavItems.find((n) => n.id === activeTab) || visibleNavItems[0];

  const getNavLabel = (item: { id: string; label: string }) => {
    if (item.id !== 'dashboard') return item.label;
    if (user.roleCode === 'ERP_ADMIN' || user.roleCode === 'EXECUTIVE') return 'Executive Dashboard';
    return 'My Role Dashboard';
  };

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <img
            src="/assets/Daya_Logo.png"
            alt="Daya Apparel Export (Pvt) Ltd"
            style={{
              width: 34,
              height: 34,
              objectFit: 'contain',
              display: 'block',
              margin: '0 auto 8px auto',
            }}
            onError={(e) => { (e.target as HTMLImageElement).style.display = 'none'; }}
          />
          <h1>Daya Apparel 360</h1>
          <p>Daya Apparel Export (Pvt) Ltd</p>
        </div>
        <div className="nav-list">
          {visibleNavItems.map((item) => {
            const Icon = item.icon;
            const isActive = activeTab === item.id;
            return (
              <button
                key={item.id}
                className={`nav-item ${isActive ? 'active' : ''}`}
                onClick={() => setActiveTab(item.id)}
                style={{
                  padding: '13px 18px',
                  minHeight: '46px',
                  fontSize: 14.5,
                  fontWeight: 600,
                  ...(isActive && {
                    background: 'rgba(29, 78, 216, 0.18)',
                    borderLeft: '3px solid #60a5fa',
                    color: '#ffffff',
                  }),
                  ...(!isActive && {
                    transition: 'all 0.2s ease',
                    color: '#cbd5e1',
                  }),
                }}
              >
                <Icon size={20} className={isActive ? 'active-icon' : ''} />
                <span style={{ marginLeft: 6 }}>{getNavLabel(item)}</span>
              </button>
            );
          })}
        </div>
        <div style={{ padding: 14, borderTop: '1px solid rgba(255,255,255,0.08)', fontSize: 12 }}>
          <div style={{ fontWeight: 600, color: '#fff' }}>{user.fullName}</div>
          <div style={{ color: '#94a3b8', marginBottom: 8 }}>@{user.username} · {user.roleCode}</div>
          <button
            className="btn btn-outline btn-sm"
            style={{ width: '100%', justifyContent: 'center', background: 'rgba(255,255,255,0.08)', color: '#fff', borderColor: 'rgba(255,255,255,0.15)' }}
            onClick={() => { setToken(null); setRoleDashboard(null); setUser(null); setActiveTab('dashboard'); }}
          >
            <LogOut size={12} /> Switch User / Logout
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div>
            <strong style={{ fontSize: 16 }}>
              {currentNav ? getNavLabel(currentNav) : 'Dashboard'}
            </strong>
            <span style={{ marginLeft: 10, fontSize: 12, color: '#64748b' }}>
              Factory: Colombo Main Garment Plant (FAC-COL-01)
            </span>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <span className="badge badge-blue">{user.roleCode}</span>
            <button className="btn btn-outline btn-sm" onClick={loadAll}>
              <RefreshCw size={12} /> Refresh Data
            </button>
          </div>
        </header>

        <main className="content">
          {toast && (
            <div className={`toast ${toast.err ? 'toast-err' : 'toast-ok'}`}>
              <span>{toast.msg}</span>
              <button onClick={() => setToast(null)} style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'inherit' }}>
                <X size={14} />
              </button>
            </div>
          )}

          {activeTab === 'dashboard' && (
            <DashboardView
              user={user}
              dashboard={dashboard}
              roleDashboard={roleDashboard}
              customers={customers}
              styles={styles}
              quotations={quotations}
              orders={orders}
              suppliers={suppliers}
              items={items}
              balances={balances}
              warehouses={warehouses}
              batches={batches}
              movements={movements}
              requisitions={requisitions}
              purchaseOrders={purchaseOrders}
              productionOrders={productionOrders}
              ncrs={ncrs}
              invoices={invoices}
              assets={assets}
              maintOrders={maintOrders}
              packingLists={packingLists}
              shipments={shipments}
              tickets={tickets}
              auditLogs={auditLogs}
              onNavigate={(tab) => {
                if (allowedModules.includes(tab)) {
                  setActiveTab(tab);
                } else {
                  notify(`Module "${tab}" is restricted for role ${user.roleCode}`, true);
                }
              }}
            />
          )}
          {activeTab === 'sales' && allowedModules.includes('sales') && (
            <SalesCrmView
              userRole={user.roleCode}
              customers={customers}
              styles={styles}
              quotations={quotations}
              orders={orders}
              items={items}
              balances={balances}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
          {activeTab === 'purchasing' && allowedModules.includes('purchasing') && (
            <PurchasingView
              userRole={user.roleCode}
              suppliers={suppliers}
              items={items}
              balances={balances}
              requisitions={requisitions}
              purchaseOrders={purchaseOrders}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
          {activeTab === 'inventory' && allowedModules.includes('inventory') && (
            <InventoryView
              userRole={user.roleCode}
              items={items}
              warehouses={warehouses}
              balances={balances}
              batches={batches}
              movements={movements}
              purchaseOrders={purchaseOrders}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
          {activeTab === 'manufacturing' && allowedModules.includes('manufacturing') && (
            <ManufacturingView
              userRole={user.roleCode}
              salesOrders={orders}
              productionOrders={productionOrders}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
          {activeTab === 'quality' && allowedModules.includes('quality') && (
            <QualityView
              userRole={user.roleCode}
              productionOrders={productionOrders}
              inspections={inspections}
              ncrs={ncrs}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
          {activeTab === 'finance' && allowedModules.includes('finance') && (
            <FinanceView
              userRole={user.roleCode}
              salesOrders={orders}
              costings={costings}
              invoices={invoices}
              accounts={accounts}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
          {activeTab === 'maintenance' && allowedModules.includes('maintenance') && (
            <ProjectsMaintenanceView
              userRole={user.roleCode}
              projects={projects}
              assets={assets}
              maintOrders={maintOrders}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
          {activeTab === 'export' && allowedModules.includes('export') && (
            <ExportView
              userRole={user.roleCode}
              salesOrders={orders}
              packingLists={packingLists}
              shipments={shipments}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
          {activeTab === 'admin' && allowedModules.includes('admin') && (
            <AdminSupportView
              userRole={user.roleCode}
              users={users}
              tickets={tickets}
              auditLogs={auditLogs}
              onNotify={notify}
              onRefresh={loadAll}
            />
          )}
        </main>
        <footer className="app-footer">
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 10, flexWrap: 'wrap' }}>
            <span style={{ fontWeight: 800 }}>Daya Apparel Export (Pvt) Ltd</span>
            <span>· Enterprise Apparel Manufacturing &amp; Export ERP</span>
            <span>· &copy; 2024</span>
          </div>
        </footer>
      </div>
    </div>
  );
}

export default App;
