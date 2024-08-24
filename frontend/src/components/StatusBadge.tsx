import React from 'react';

const COLOR_MAP: Record<string, string> = {
  ACTIVE: 'badge-green',
  CONFIRMED: 'badge-blue',
  IN_PRODUCTION: 'badge-blue',
  COMPLETED: 'badge-green',
  RECEIVED: 'badge-green',
  APPROVED: 'badge-green',
  PASSED: 'badge-green',
  CLOSED: 'badge-green',
  PAID: 'badge-green',
  DISPATCHED: 'badge-green',
  DELIVERED: 'badge-green',
  OPERATIONAL: 'badge-green',
  OPEN: 'badge-amber',
  DRAFT: 'badge-slate',
  PLANNED: 'badge-slate',
  PENDING: 'badge-slate',
  PENDING_APPROVAL: 'badge-amber',
  IN_PROGRESS: 'badge-blue',
  PARTIALLY_RECEIVED: 'badge-amber',
  PARTIALLY_PAID: 'badge-amber',
  RELEASED: 'badge-blue',
  BOOKED: 'badge-blue',
  CAPA_IMPLEMENTED: 'badge-blue',
  CONVERTED: 'badge-green',
  POSTED: 'badge-blue',
  PM_DUE: 'badge-amber',
  FAILED: 'badge-red',
  CANCELLED: 'badge-red',
  INACTIVE: 'badge-red',
  UNDER_MAINTENANCE: 'badge-red',
  CRITICAL: 'badge-red',
  MAJOR: 'badge-amber',
};

export const StatusBadge: React.FC<{ status: string }> = ({ status }) => {
  const cls = COLOR_MAP[status] || 'badge-slate';
  return <span className={`badge ${cls}`}>{status}</span>;
};
