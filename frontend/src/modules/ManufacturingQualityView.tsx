import React, { useState } from 'react';
import { ProductionOrder, QualityInspection, NcrRecord, SalesOrder } from '../types/erp';
import { StatusBadge } from '../components/StatusBadge';
import { apiFetch } from '../services/api';

interface MfgProps {
  userRole: string;
  salesOrders: SalesOrder[];
  productionOrders: ProductionOrder[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const ManufacturingView: React.FC<MfgProps> = ({ userRole, salesOrders, productionOrders, onNotify, onRefresh }) => {
  const canEdit = ['PRODUCTION_MANAGER', 'ERP_ADMIN'].includes(userRole);
  const confirmedOrders = salesOrders.filter((o) => o.status === 'CONFIRMED' || o.status === 'IN_PRODUCTION');
  const [salesOrderId, setSalesOrderId] = useState<number>(confirmedOrders[0]?.id || salesOrders[0]?.id || 1);
  const [line, setLine] = useState('LINE-A1');
  const [plannedQty, setPlannedQty] = useState(10000);

  const createProd = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch('/production-orders', {
        method: 'POST',
        body: JSON.stringify({ salesOrderId: confirmedOrders[0]?.id || salesOrderId, productionLine: line, plannedQty }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const releaseProd = async (id: number, overrideFlag: boolean) => {
    try {
      const res = await apiFetch(`/production-orders/${id}/release`, {
        method: 'POST',
        body: JSON.stringify({ overrideFlag, overrideReason: overrideFlag ? 'Authorized by Production Manager' : '' }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const recordWip = async (poId: number, opId: number, qty: number) => {
    try {
      const res = await apiFetch(`/production-orders/${poId}/operations/${opId}/progress`, {
        method: 'POST',
        body: JSON.stringify({ completedQty: qty, rejectedQty: 0 }),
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
          <span>View-only floor WIP visibility for role <strong>{userRole}</strong>. Planning, releasing &amp; WIP completion require Production Manager or ERP Admin.</span>
        </div>
      )}
      {canEdit && (
        <div className="card">
          <div className="card-header"><h3 className="card-title">Create Production Order (BOM &amp; Standard Routings Attached)</h3></div>
          <form onSubmit={createProd} className="form-row">
            <div className="field">
              <label>Confirmed Sales Order</label>
              <select value={confirmedOrders[0]?.id || salesOrderId} onChange={(e) => setSalesOrderId(Number(e.target.value))}>
                {salesOrders.map((o) => <option key={o.id} value={o.id}>{o.orderNumber} ({o.status})</option>)}
              </select>
            </div>
            <div className="field"><label>Sewing Line</label><input value={line} onChange={(e) => setLine(e.target.value)} /></div>
            <div className="field"><label>Planned Qty</label><input type="number" min={1} value={plannedQty} onChange={(e) => setPlannedQty(Number(e.target.value))} /></div>
            <button className="btn btn-primary" type="submit">Plan Production Order</button>
          </form>
        </div>
      )}

      {productionOrders.map((po) => (
        <div className="card" key={po.id}>
          <div className="card-header">
            <div>
              <h3 className="card-title">{po.prodOrderNumber} · {po.productionLine} · {po.plannedQty.toLocaleString()} pcs</h3>
              <span style={{ fontSize: 12, color: '#64748b' }}>Window: {po.plannedStartDate} to {po.plannedEndDate} {po.materialOverride ? '(Material Override Applied)' : ''}</span>
            </div>
            <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
              <StatusBadge status={po.status} />
              {canEdit && po.status === 'PLANNED' && (
                <>
                  <button className="btn btn-success btn-sm" onClick={() => releaseProd(po.id, false)}>Release (Verify Materials)</button>
                  <button className="btn btn-warn btn-sm" onClick={() => releaseProd(po.id, true)}>Override Release</button>
                </>
              )}
            </div>
          </div>
          <table>
            <thead><tr><th>Seq</th><th>Operation</th><th>Description</th><th>Planned</th><th>Completed</th><th>Status</th>{canEdit && <th>Record Floor WIP</th>}</tr></thead>
            <tbody>
              {po.operations.sort((a, b) => a.sequenceNo - b.sequenceNo).map((op) => (
                <tr key={op.id}>
                  <td>{op.sequenceNo}</td>
                  <td><strong>{op.operationCode}</strong></td>
                  <td>{op.operationName}</td>
                  <td>{op.plannedQty.toLocaleString()}</td>
                  <td>{op.completedQty.toLocaleString()}</td>
                  <td><StatusBadge status={op.status} /></td>
                  {canEdit && (
                    <td>
                      {po.status !== 'PLANNED' && op.status !== 'COMPLETED' && (
                        <button className="btn btn-primary btn-sm" onClick={() => recordWip(po.id, op.id, op.plannedQty)}>
                          Complete {op.plannedQty.toLocaleString()} pcs
                        </button>
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ))}
    </div>
  );
};

interface QualityProps {
  userRole: string;
  productionOrders: ProductionOrder[];
  inspections: QualityInspection[];
  ncrs: NcrRecord[];
  onNotify: (msg: string, isErr?: boolean) => void;
  onRefresh: () => void;
}

export const QualityView: React.FC<QualityProps> = ({ userRole, productionOrders, inspections, ncrs, onNotify, onRefresh }) => {
  const canInspect = ['QUALITY_INSPECTOR', 'ERP_ADMIN'].includes(userRole);
  const canCapa = ['QUALITY_INSPECTOR', 'PRODUCTION_MANAGER', 'ERP_ADMIN'].includes(userRole);
  const [prodId, setProdId] = useState<number>(productionOrders[0]?.id || 1);
  const [stage, setStage] = useState('SEWING');
  const [inspectedQty, setInspectedQty] = useState(100);
  const [defectiveQty, setDefectiveQty] = useState(8);
  const [defectCategory, setDefectCategory] = useState('STITCHING');

  const recordInspection = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await apiFetch('/quality-inspections', {
        method: 'POST',
        body: JSON.stringify({
          productionOrderId: productionOrders[0]?.id || prodId,
          stage,
          inspectedQty,
          defectiveQty,
          defectCategory,
        }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const applyCapa = async (id: number) => {
    try {
      const res = await apiFetch(`/ncr/${id}/capa`, {
        method: 'POST',
        body: JSON.stringify({
          rootCause: 'Needle tension miscalibration on LINE-A1 lockstitch stations',
          correctiveAction: 'Recalibrated tensioners & re-stitched affected 8 garments',
          preventiveAction: 'Added 2-hour inline tension verification checklist',
        }),
      });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const closeNcr = async (id: number) => {
    try {
      const res = await apiFetch(`/ncr/${id}/close`, { method: 'POST' });
      onNotify(res.message);
      onRefresh();
    } catch (err: unknown) {
      onNotify(err instanceof Error ? err.message : 'Error', true);
    }
  };

  const previewRate = inspectedQty > 0 ? ((defectiveQty / inspectedQty) * 100).toFixed(2) : '0.00';

  return (
    <div>
      {!canInspect && (
        <div className="toast" style={{ background: '#eff6ff', color: '#1d4ed8', border: '1px solid #bfdbfe' }}>
          <span>Role <strong>{userRole}</strong>: AQL inspection logging &amp; NCR closure require Quality Inspector or ERP Admin{canCapa ? ' (CAPA submission enabled)' : ''}.</span>
        </div>
      )}
      {canInspect && (
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Record Quality Inspection (Auto-opens NCR when Defect Rate &gt; 2.5%)</h3>
            <span className="badge badge-blue">Live Preview: {previewRate}% Defect Rate</span>
          </div>
          <form onSubmit={recordInspection} className="form-row">
            <div className="field">
              <label>Production Order</label>
              <select value={productionOrders[0]?.id || prodId} onChange={(e) => setProdId(Number(e.target.value))}>
                {productionOrders.map((p) => <option key={p.id} value={p.id}>{p.prodOrderNumber} ({p.productionLine})</option>)}
              </select>
            </div>
            <div className="field">
              <label>Stage</label>
              <select value={stage} onChange={(e) => setStage(e.target.value)}>
                <option value="INCOMING">INCOMING</option>
                <option value="FABRIC">FABRIC</option>
                <option value="CUTTING">CUTTING</option>
                <option value="SEWING">SEWING</option>
                <option value="FINAL">FINAL</option>
              </select>
            </div>
            <div className="field"><label>Inspected Qty</label><input type="number" min={1} value={inspectedQty} onChange={(e) => setInspectedQty(Number(e.target.value))} /></div>
            <div className="field"><label>Defective Qty</label><input type="number" min={0} value={defectiveQty} onChange={(e) => setDefectiveQty(Number(e.target.value))} /></div>
            <div className="field"><label>Defect Category</label><input value={defectCategory} onChange={(e) => setDefectCategory(e.target.value)} /></div>
            <button className="btn btn-primary" type="submit">Submit Inspection</button>
          </form>
        </div>
      )}

      <div className="grid-2">
        <div className="card">
          <div className="card-header"><h3 className="card-title">Inspection Logs</h3></div>
          <table>
            <thead><tr><th>Inspection #</th><th>Stage</th><th>Inspected</th><th>Defective</th><th>Rate</th><th>Result</th></tr></thead>
            <tbody>
              {inspections.map((q) => (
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
          <div className="card-header"><h3 className="card-title">Non-Conformance Reports (NCR &amp; CAPA)</h3></div>
          <table>
            <thead><tr><th>NCR #</th><th>Severity</th><th>Issue</th><th>Status</th>{(canCapa || canInspect) && <th>Actions</th>}</tr></thead>
            <tbody>
              {ncrs.map((n) => (
                <tr key={n.id}>
                  <td><strong>{n.ncrNumber}</strong></td>
                  <td><StatusBadge status={n.severity} /></td>
                  <td style={{ fontSize: 12 }}>{n.issueDescription}{n.correctiveAction ? ` — CAPA: ${n.correctiveAction}` : ''}</td>
                  <td><StatusBadge status={n.status} /></td>
                  {(canCapa || canInspect) && (
                    <td style={{ display: 'flex', gap: 6 }}>
                      {canCapa && n.status === 'OPEN' && <button className="btn btn-primary btn-sm" onClick={() => applyCapa(n.id)}>Apply CAPA</button>}
                      {canInspect && n.status === 'CAPA_IMPLEMENTED' && <button className="btn btn-success btn-sm" onClick={() => closeNcr(n.id)}>Close NCR</button>}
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
# frontend update on 2024-08-21
