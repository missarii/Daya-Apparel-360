import React, { useState } from 'react';
import { ErpUser, MachineAsset, MaintenanceOrder, OrderProject, SupportTicket } from '../types/erp';
import { StatusBadge } from '../components/StatusBadge';
import { apiFetch } from '../services/api';

interface ProjMaintProps {
  userRole: string;
  projects: OrderProject[];
  assets: MachineAsset[];
  maintOrders: MaintenanceOrder[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const ProjectsMaintenanceView: React.FC<ProjMaintProps> = ({
  userRole, projects, assets, maintOrders, onNotify, onRefresh,
}) => {
  const canMaintain = ['PRODUCTION_MANAGER', 'ERP_ADMIN'].includes(userRole);
  const logHours = async (assetId: number, hrs: number) => {
    try {
      const res = await apiFetch<{ triggeredWorkOrder: MaintenanceOrder | null }>(`/assets/${assetId}/log-hours`, {
        method: 'POST',
        body: JSON.stringify({ additionalHours: hrs }),
      });
      const extra = res.data.triggeredWorkOrder ? ` — PM Triggered: ${res.data.triggeredWorkOrder.workOrderNumber}` : '';
      onNotify(res.message + extra);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const completeWo = async (id: number) => {
    try {
      const res = await apiFetch(`/maintenance-orders/${id}/complete`, { method: 'POST' });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  return (
    <div>
      <div className="card">
        <div className="card-header"><h3 className="card-title">Order Project Milestones (6-Stage Tracking)</h3></div>
        {projects.length === 0 ? (
          <p style={{ fontSize: 13, color: '#64748b' }}>Order project milestones are instantiated automatically when a Sales Order is confirmed.</p>
        ) : (
          projects.map((p) => (
            <div key={p.id} style={{ marginBottom: 14 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8 }}>
                <strong>{p.projectCode} — {p.projectName}</strong>
                <StatusBadge status={p.status} />
              </div>
              <table>
                <thead><tr><th>Seq</th><th>Milestone</th><th>Owner Role</th><th>Status</th></tr></thead>
                <tbody>
                  {p.milestones.sort((a, b) => a.sequenceNo - b.sequenceNo).map((m) => (
                    <tr key={m.id}>
                      <td>{m.sequenceNo}</td>
                      <td>{m.milestoneName}</td>
                      <td><code>{m.ownerRole}</code></td>
                      <td><StatusBadge status={m.status} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ))
        )}
      </div>

      <div className="grid-2">
        <div className="card">
          <div className="card-header"><h3 className="card-title">Machinery Assets (500-Hr Preventive Maintenance Rule)</h3></div>
          <table>
            <thead><tr><th>Asset</th><th>Line</th><th>Hours / Next PM</th><th>Status</th>{canMaintain && <th>Log Hours</th>}</tr></thead>
            <tbody>
              {assets.map((a) => (
                <tr key={a.id}>
                  <td><strong>{a.assetCode}</strong><br /><span style={{ fontSize: 11, color: '#64748b' }}>{a.assetName}</span></td>
                  <td>{a.productionLine}</td>
                  <td>{a.currentOperatingHours} / {a.nextPmHours} hrs</td>
                  <td><StatusBadge status={a.status} /></td>
                  {canMaintain && <td><button className="btn btn-warn btn-sm" onClick={() => logHours(a.id, 25)}>+25 hrs</button></td>}
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="card-title">Maintenance Work Orders</h3></div>
          <table>
            <thead><tr><th>WO #</th><th>Type</th><th>Description</th><th>Status</th>{canMaintain && <th>Action</th>}</tr></thead>
            <tbody>
              {maintOrders.map((wo) => (
                <tr key={wo.id}>
                  <td><strong>{wo.workOrderNumber}</strong></td>
                  <td>{wo.orderType}</td>
                  <td style={{ fontSize: 12 }}>{wo.description}</td>
                  <td><StatusBadge status={wo.status} /></td>
                  {canMaintain && <td>{wo.status !== 'COMPLETED' && <button className="btn btn-success btn-sm" onClick={() => completeWo(wo.id)}>Complete</button>}</td>}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

interface AdminProps {
  userRole: string;
  users: ErpUser[];
  tickets: SupportTicket[];
  auditLogs: { id: number; username: string; action: string; entityName: string; details: string; createdAt: string }[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const AdminSupportView: React.FC<AdminProps> = ({ userRole, users, tickets, auditLogs, onNotify, onRefresh }) => {
  const [moduleName, setModuleName] = useState('Manufacturing & Production');
  const [priority, setPriority] = useState('HIGH');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');

  const submitTicket = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch('/support-tickets', {
        method: 'POST',
        body: JSON.stringify({ moduleName, priority, title, description }),
      });
      onNotify(res.message);
      setTitle('');
      setDescription('');
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const advanceTicket = async (id: number, status: string) => {
    try {
      const res = await apiFetch(`/support-tickets/${id}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  return (
    <div>
      <div className="card">
        <div className="card-header"><h3 className="card-title">ERP Support Tickets &amp; Continuous Governance</h3></div>
        <form onSubmit={submitTicket} className="form-row" style={{ marginBottom: 14 }}>
          <div className="field"><label>Module</label><input value={moduleName} onChange={(e) => setModuleName(e.target.value)} required /></div>
          <div className="field">
            <label>Priority</label>
            <select value={priority} onChange={(e) => setPriority(e.target.value)}>
              <option value="CRITICAL">CRITICAL</option>
              <option value="HIGH">HIGH</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="LOW">LOW</option>
            </select>
          </div>
          <div className="field"><label>Title</label><input value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Issue summary" required /></div>
          <div className="field"><label>Description</label><input value={description} onChange={(e) => setDescription(e.target.value)} placeholder="Details" required /></div>
          <button className="btn btn-primary" type="submit">Submit Ticket</button>
        </form>
        <table>
          <thead><tr><th>Ticket #</th><th>Module</th><th>Priority</th><th>Title</th><th>Status</th><th>Action</th></tr></thead>
          <tbody>
            {tickets.map((t) => (
              <tr key={t.id}>
                <td><strong>{t.ticketNumber}</strong></td>
                <td>{t.moduleName}</td>
                <td><StatusBadge status={t.priority} /></td>
                <td>{t.title}</td>
                <td><StatusBadge status={t.status} /></td>
                <td>
                  {t.status !== 'CLOSED' && (
                    <button className="btn btn-success btn-sm" onClick={() => advanceTicket(t.id, t.status === 'OPEN' ? 'RESOLVED' : 'CLOSED')}>
                      {t.status === 'OPEN' ? 'Resolve' : 'Close'}
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="grid-2">
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Organization Users &amp; RBAC Roles</h3>
            <span className="badge badge-blue">{userRole}</span>
          </div>
          <table>
            <thead><tr><th>Username</th><th>Full Name</th><th>Role</th><th>Dept</th><th>Status</th></tr></thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td><strong>@{u.username}</strong></td>
                  <td>{u.fullName}</td>
                  <td><code>{u.roleCode}</code></td>
                  <td>{u.departmentCode}</td>
                  <td><StatusBadge status={u.active ? 'ACTIVE' : 'INACTIVE'} /></td>
                </tr>
              ))}
              {users.length === 0 && <tr><td colSpan={5} style={{ color: '#64748b' }}>User directory requires ERP_ADMIN or EXECUTIVE role.</td></tr>}
            </tbody>
          </table>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="card-title">Live System Audit Trail</h3></div>
          <table>
            <thead><tr><th>User</th><th>Action</th><th>Entity</th><th>Details</th></tr></thead>
            <tbody>
              {auditLogs.slice(0, 12).map((a) => (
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
# frontend update on 2024-07-23
