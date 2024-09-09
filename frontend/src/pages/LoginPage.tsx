import React, { useState } from 'react';
import { apiFetch, setToken } from '../services/api';
import { ErpUser } from '../types/erp';
import {
  Lock, Factory, ShieldCheck, User, Eye, EyeOff, Layers, CheckCircle2,
} from 'lucide-react';

interface Props {
  onLogin: (user: ErpUser) => void;
}

interface DemoRole {
  username: string;
  password: string;
  shortLabel: string;
  label: string;
  role: string;
  scope: string;
}

const DEMO_ROLES: DemoRole[] = [
  { username: 'admin', password: 'admin123', shortLabel: 'Admin', label: 'Team Leader (ERP Admin)', role: 'ERP_ADMIN', scope: 'All 10 ERP Modules & System Governance' },
  { username: 'sales', password: 'sales@123', shortLabel: 'Sales', label: 'Sales Manager', role: 'SALES_MANAGER', scope: 'Sales Orders, Buyers, Quotations & Export' },
  { username: 'procurement', password: 'Daya@2024', shortLabel: 'Procurement', label: 'Procurement Officer', role: 'PROCUREMENT_OFFICER', scope: 'MRP Shortages, Purchase Orders & Suppliers' },
  { username: 'warehouse', password: 'Daya@2024', shortLabel: 'Warehouse', label: 'Warehouse Officer', role: 'WAREHOUSE_OFFICER', scope: 'Stock Balances, GRN Batches & Dispatch' },
  { username: 'production', password: 'Daya@2024', shortLabel: 'Production', label: 'Production Manager', role: 'PRODUCTION_MANAGER', scope: 'Floor WIP, Sewing Lines & Maintenance' },
  { username: 'quality', password: 'Daya@2024', shortLabel: 'Quality', label: 'Quality Inspector', role: 'QUALITY_INSPECTOR', scope: 'AQL Inspections, Defect Alerts & NCR/CAPA' },
  { username: 'accountant', password: 'Daya@2024', shortLabel: 'Finance', label: 'Accountant', role: 'ACCOUNTANT', scope: '6-Bucket Costing, AR/AP Invoices & Ledger' },
  { username: 'executive', password: 'Daya@2024', shortLabel: 'Executive', label: 'Executive / MD', role: 'EXECUTIVE', scope: 'Enterprise KPIs, Margins & Audit Oversight' },
];

export const LoginPage: React.FC<Props> = ({ onLogin }) => {
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('admin123');
  const [selectedRole, setSelectedRole] = useState('admin');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  const activeRoleMeta = DEMO_ROLES.find((r) => r.username === selectedRole) || DEMO_ROLES[0];

  const doLogin = async (u: string, p: string) => {
    setError('');
    setLoading(true);
    try {
      const res = await apiFetch<{ token: string; user: ErpUser }>('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username: u, password: p }),
      });
      setToken(res.data.token);
      onLogin(res.data.user);
    } catch (e: unknown) {
      setError(e instanceof Error ? e.message : 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  const pickRole = (r: DemoRole) => {
    setUsername(r.username);
    setPassword(r.password);
    setSelectedRole(r.username);
    setError('');
  };

  return (
    <div
      style={{
        minHeight: '100vh',
        width: '100%',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: 24,
        position: 'relative',
        background: '#0f172a',
        overflowX: 'hidden',
      }}
    >
      <div
        style={{
          position: 'absolute',
          inset: 0,
          zIndex: 0,
          backgroundImage: `url('/assets/Auth_BG.jpg')`,
          backgroundSize: 'cover',
          backgroundPosition: 'center',
          backgroundRepeat: 'no-repeat',
          filter: 'saturate(1.15) contrast(1.05)',
        }}
      />
      <div
        style={{
          position: 'absolute',
          inset: 0,
          zIndex: 1,
          background:
            'linear-gradient(135deg, rgba(15, 23, 42, 0.86) 0%, rgba(30, 58, 138, 0.64) 48%, rgba(15, 23, 42, 0.90) 100%)',
        }}
      />

      <div style={{ position: 'relative', zIndex: 10, width: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
        <div className="auth-card">
          <div className="auth-left">
            <div>
              <div style={{ display: 'flex', alignItems: 'center', gap: 14, marginBottom: 20 }}>
                <div
                  style={{
                    width: 64,
                    height: 64,
                    borderRadius: 16,
                    background: 'rgba(255, 255, 255, 0.92)',
                    border: '1px solid rgba(203, 213, 225, 0.8)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    padding: 6,
                    flexShrink: 0,
                    boxShadow: '0 6px 16px rgba(15, 23, 42, 0.08)',
                  }}
                >
                  <img
                    src="/assets/Daya_Logo.png"
                    alt="Daya Apparel Export (Pvt) Ltd"
                    style={{ width: '100%', height: '100%', objectFit: 'contain', display: 'block' }}
                    onError={(e) => { (e.target as HTMLImageElement).style.display = 'none'; }}
                  />
                </div>
                <div>
                  <h1 style={{ margin: 0, fontSize: 24, fontWeight: 800, letterSpacing: '-0.4px', color: '#0f172a', lineHeight: 1.15 }}>
                    Daya Apparel 360
                  </h1>
                  <div style={{ fontSize: 11, color: '#475569', fontWeight: 800, textTransform: 'uppercase', letterSpacing: '0.09em', marginTop: 4 }}>
                    Daya Apparel Export (Pvt) Ltd
                  </div>
                </div>
              </div>

              <p style={{ margin: 0, fontSize: 14, color: '#334155', lineHeight: 1.65, fontWeight: 500 }}>
                Enterprise Apparel Manufacturing &amp; Export ERP unifying Sales, SCM, Warehouse, Production, Quality, Finance, Maintenance &amp; Export Logistics.
              </p>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              <div
                style={{
                  padding: '12px 14px',
                  borderRadius: 12,
                  background: 'rgba(255, 255, 255, 0.72)',
                  border: '1px solid rgba(203, 213, 225, 0.7)',
                }}
              >
                <div style={{ fontSize: 10.5, fontWeight: 800, textTransform: 'uppercase', letterSpacing: '0.07em', color: '#1d4ed8', marginBottom: 4 }}>
                  Active Role Workspace
                </div>
                <div style={{ fontSize: 13.5, fontWeight: 700, color: '#0f172a' }}>{activeRoleMeta.label}</div>
                <div style={{ fontSize: 12, color: '#475569', marginTop: 2 }}>{activeRoleMeta.scope}</div>
              </div>

              <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 5, padding: '6px 11px', borderRadius: 999, background: 'rgba(29, 78, 216, 0.1)', color: '#1d4ed8', fontSize: 11.5, fontWeight: 700, border: '1px solid rgba(29, 78, 216, 0.25)' }}>
                  <ShieldCheck size={13} /> Role-Based Access
                </span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 5, padding: '6px 11px', borderRadius: 999, background: 'rgba(21, 128, 61, 0.1)', color: '#15803d', fontSize: 11.5, fontWeight: 700, border: '1px solid rgba(21, 128, 61, 0.25)' }}>
                  <Factory size={13} /> Colombo Plant FAC-COL-01
                </span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: 5, padding: '6px 11px', borderRadius: 999, background: 'rgba(15, 23, 42, 0.08)', color: '#334155', fontSize: 11.5, fontWeight: 700, border: '1px solid rgba(15, 23, 42, 0.16)' }}>
                  <Layers size={13} /> Live MRP &amp; Costing
                </span>
              </div>
            </div>
          </div>

          <div className="auth-right">
            <div style={{ marginBottom: 18 }}>
              <h2 style={{ margin: 0, fontSize: 23, fontWeight: 800, color: '#0f172a', letterSpacing: '-0.4px' }}>
                Welcome back
              </h2>
              <p style={{ margin: '5px 0 0', fontSize: 13, color: '#64748b', fontWeight: 500 }}>
                Sign in to launch your role-specific ERP workspace
              </p>
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                doLogin(username, password);
              }}
              style={{ display: 'flex', flexDirection: 'column', gap: 14 }}
            >
              <div className="auth-field">
                <label className="auth-label" htmlFor="erp-username">
                  <User size={13} color="#64748b" /> Username
                </label>
                <input
                  id="erp-username"
                  className="auth-input"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  required
                  autoComplete="username"
                  autoCapitalize="none"
                  placeholder="Enter your ERP username"
                />
              </div>

              <div className="auth-field">
                <label className="auth-label" htmlFor="erp-password">
                  <Lock size={13} color="#64748b" /> Password
                </label>
                <div className="auth-pw-wrap">
                  <input
                    id="erp-password"
                    className="auth-input auth-input-pw"
                    type={showPassword ? 'text' : 'password'}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                    autoComplete="current-password"
                    placeholder="Enter your password"
                  />
                  <button
                    type="button"
                    className="auth-pw-toggle"
                    onClick={() => setShowPassword((prev) => !prev)}
                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                    title={showPassword ? 'Hide password' : 'Show password'}
                  >
                    {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                  </button>
                </div>
              </div>

              {error && (
                <div
                  style={{
                    padding: '10px 13px',
                    borderRadius: 10,
                    fontSize: 12.5,
                    fontWeight: 700,
                    background: '#fef2f2',
                    color: '#b91c1c',
                    border: '1px solid #fecaca',
                  }}
                >
                  {error}
                </div>
              )}

              <div style={{ marginTop: 2 }}>
                <div
                  style={{
                    fontSize: 11.5,
                    fontWeight: 800,
                    color: '#334155',
                    textTransform: 'uppercase',
                    letterSpacing: '0.07em',
                    marginBottom: 8,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                  }}
                >
                  <span>Quick Role Selection</span>
                  <span style={{ fontSize: 11, fontWeight: 600, color: '#64748b', textTransform: 'none', letterSpacing: 0 }}>
                    Auto-fills role credentials
                  </span>
                </div>
                <div className="auth-roles-grid">
                  {DEMO_ROLES.map((r) => {
                    const active = selectedRole === r.username;
                    return (
                      <button
                        key={r.username}
                        type="button"
                        onClick={() => pickRole(r)}
                        disabled={loading}
                        style={{
                          display: 'flex',
                          flexDirection: 'column',
                          alignItems: 'center',
                          justifyContent: 'center',
                          gap: 3,
                          padding: '10px 6px',
                          borderRadius: 11,
                          border: active ? '2px solid #1d4ed8' : '1px solid #cbd5e1',
                          background: active ? '#eff6ff' : '#ffffff',
                          color: active ? '#1d4ed8' : '#0f172a',
                          cursor: 'pointer',
                          transition: 'all 0.15s',
                          opacity: loading ? 0.6 : 1,
                          boxShadow: active ? '0 4px 12px rgba(29, 78, 216, 0.18)' : '0 1px 2px rgba(15, 23, 42, 0.04)',
                        }}
                      >
                        {active ? <CheckCircle2 size={14} color="#1d4ed8" /> : <ShieldCheck size={14} style={{ opacity: 0.45 }} />}
                        <span style={{ fontWeight: 800, fontSize: 12, lineHeight: 1.15, textAlign: 'center', color: active ? '#1d4ed8' : '#0f172a' }}>
                          {r.shortLabel}
                        </span>
                        <span style={{ fontSize: 9.5, fontWeight: 700, color: active ? '#1e40af' : '#64748b', textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                          {r.username}
                        </span>
                      </button>
                    );
                  })}
                </div>
              </div>

              <button
                type="submit"
                disabled={loading}
                style={{
                  width: '100%',
                  height: 46,
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  gap: 8,
                  borderRadius: 11,
                  border: 'none',
                  background: '#1d4ed8',
                  color: '#fff',
                  fontSize: 14.5,
                  fontWeight: 700,
                  cursor: 'pointer',
                  opacity: loading ? 0.65 : 1,
                  transition: 'all 0.15s',
                  boxShadow: '0 8px 20px rgba(29, 78, 216, 0.32)',
                  marginTop: 2,
                }}
              >
                <Lock size={15} /> {loading ? 'Signing in...' : `Sign In as ${activeRoleMeta.shortLabel}`}
              </button>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
};
# frontend update on 2024-09-30
# frontend update on 2024-09-09
