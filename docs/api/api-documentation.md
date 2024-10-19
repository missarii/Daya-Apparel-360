# REST API Documentation — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-007 |
| **Version** | `v1` (`1.0.0`) |
| **OpenAPI Specification** | [openapi.yaml](openapi.yaml) |
| **Base Path** | `/api/v1` |

---

## 1. Conventions & Standard Envelopes

- **Content-Type:** `application/json; charset=utf-8`
- **Authentication:** `Authorization: Bearer <jwt_access_token>` (except `/api/v1/auth/login` and `/actuator/health`).
- **Date/Time Format:** ISO-8601 (`YYYY-MM-DD` for dates, `YYYY-MM-DDTHH:mm:ssZ` for UTC timestamps).
- **Pagination:** Query parameters `?page=0&size=20&sort=createdAt,desc`.

### Success Envelope
```json
{
  "success": true,
  "message": "Sales order created successfully",
  "data": {
    "orderId": 1001,
    "orderNumber": "SO-2024-0001",
    "status": "DRAFT"
  }
}
```

### Error Envelope
```json
{
  "success": false,
  "message": "Customer is inactive",
  "errorCode": "CUSTOMER_INACTIVE"
}
```

### Standard HTTP Status Codes & Error Codes

| HTTP Status | Meaning | Example `errorCode` Values |
| --- | --- | --- |
| `200 OK` | Request succeeded | — |
| `201 Created` | Resource created | — |
| `400 Bad Request` | Validation or malformed payload | `VALIDATION_ERROR`, `INVALID_DATE_RANGE` |
| `401 Unauthorized` | Missing or expired JWT token | `UNAUTHORIZED`, `TOKEN_EXPIRED` |
| `403 Forbidden` | Insufficient role permission | `ACCESS_DENIED` |
| `404 Not Found` | Entity ID does not exist | `RESOURCE_NOT_FOUND` |
| `409 Conflict` | Business rule or state conflict | `CUSTOMER_INACTIVE`, `INVALID_ORDER_STATE`, `INSUFFICIENT_STOCK`, `INSUFFICIENT_MATERIAL` |
| `429 Too Many Requests` | Login rate limit exceeded | `RATE_LIMIT_EXCEEDED` |
| `500 Internal Server Error` | Unhandled server/DB error | `INTERNAL_ERROR` |

---

## 2. Endpoint Reference by Module

### 2.1 Authentication & Organization
| Method | Endpoint | Description | Roles |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/login` | Authenticate user and issue JWT tokens | Public |
| `POST` | `/api/v1/auth/refresh` | Refresh access token | Authenticated |
| `GET` | `/api/v1/users` | List ERP users | `ERP_ADMIN` |
| `POST` | `/api/v1/users` | Create user and assign roles | `ERP_ADMIN` |

### 2.2 Sales & CRM
| Method | Endpoint | Description | Roles |
| --- | --- | --- | --- |
| `GET` | `/api/v1/customers` | Search/list customers | `SALES_MANAGER`, `ERP_ADMIN`, `ACCOUNTANT`, `EXECUTIVE` |
| `POST` | `/api/v1/customers` | Register a new customer | `SALES_MANAGER`, `ERP_ADMIN` |
| `GET` | `/api/v1/customers/{id}` | Get customer details, contacts, addresses | `SALES_MANAGER`, `ERP_ADMIN`, `ACCOUNTANT`, `EXECUTIVE` |
| `GET` | `/api/v1/sales-orders` | Search sales orders by status/customer | `SALES_MANAGER`, `PRODUCTION_MANAGER`, `WAREHOUSE_OFFICER`, `EXECUTIVE` |
| `POST` | `/api/v1/sales-orders` | Create `DRAFT` sales order with line items | `SALES_MANAGER`, `ERP_ADMIN` |
| `GET` | `/api/v1/sales-orders/{id}` | Get full sales order details | Authenticated |
| `POST` | `/api/v1/sales-orders/{id}/confirm` | Confirm order via `PKG_SALES_ORDER` & trigger MRP | `SALES_MANAGER`, `ERP_ADMIN` |
| `POST` | `/api/v1/sales-orders/{id}/cancel` | Cancel order with reason & release reservations | `SALES_MANAGER`, `ERP_ADMIN` |

### 2.3 Purchasing & SCM
| Method | Endpoint | Description | Roles |
| --- | --- | --- | --- |
| `GET` | `/api/v1/purchase-requisitions` | List open/MRP-generated purchase requisitions | `PROCUREMENT_OFFICER`, `ERP_ADMIN`, `EXECUTIVE` |
| `GET` | `/api/v1/purchase-orders` | List purchase orders | `PROCUREMENT_OFFICER`, `WAREHOUSE_OFFICER`, `ACCOUNTANT` |
| `POST` | `/api/v1/purchase-orders` | Create purchase order | `PROCUREMENT_OFFICER`, `ERP_ADMIN` |
| `POST` | `/api/v1/purchase-orders/{id}/approve` | Approve purchase order | `PROCUREMENT_OFFICER`, `ERP_ADMIN` |

### 2.4 Warehouse & Inventory
| Method | Endpoint | Description | Roles |
| --- | --- | --- | --- |
| `POST` | `/api/v1/goods-receipts` | Receive PO materials into warehouse batch/ledger | `WAREHOUSE_OFFICER`, `ERP_ADMIN` |
| `GET` | `/api/v1/inventory/balances` | View on-hand, reserved, and available stock | `WAREHOUSE_OFFICER`, `PROCUREMENT_OFFICER`, `PRODUCTION_MANAGER`, `EXECUTIVE` |
| `POST` | `/api/v1/inventory/issues` | Issue materials to a production order | `WAREHOUSE_OFFICER`, `ERP_ADMIN` |
| `POST` | `/api/v1/inventory/transfers` | Transfer stock between warehouse locations | `WAREHOUSE_OFFICER`, `ERP_ADMIN` |

### 2.5 Manufacturing & Production
| Method | Endpoint | Description | Roles |
| --- | --- | --- | --- |
| `GET` | `/api/v1/production-orders` | List production orders | `PRODUCTION_MANAGER`, `WAREHOUSE_OFFICER`, `QUALITY_INSPECTOR`, `EXECUTIVE` |
| `POST` | `/api/v1/production-orders` | Create `PLANNED` production order | `PRODUCTION_MANAGER`, `ERP_ADMIN` |
| `POST` | `/api/v1/production-orders/{id}/release` | Release production order (checks material readiness) | `PRODUCTION_MANAGER`, `ERP_ADMIN` |
| `POST` | `/api/v1/production-orders/{id}/operations/{opId}/progress` | Record completed/rejected WIP qty for Cutting/Sewing/Finishing/Packing | `PRODUCTION_MANAGER`, `ERP_ADMIN` |

### 2.6 Quality & NCR
| Method | Endpoint | Description | Roles |
| --- | --- | --- | --- |
| `POST` | `/api/v1/quality-inspections` | Record material, in-line, or final inspection | `QUALITY_INSPECTOR`, `ERP_ADMIN` |
| `GET` | `/api/v1/ncr` | List Non-Conformance Reports | `QUALITY_INSPECTOR`, `PRODUCTION_MANAGER`, `EXECUTIVE` |
| `POST` | `/api/v1/ncr` | Create NCR & CAPA plan | `QUALITY_INSPECTOR`, `ERP_ADMIN` |
| `POST` | `/api/v1/ncr/{id}/close` | Close NCR after CAPA verification | `QUALITY_INSPECTOR`, `ERP_ADMIN` |

### 2.7 Finance, Maintenance, Export, Reporting & Support
| Method | Endpoint | Description | Roles |
| --- | --- | --- | --- |
| `POST` | `/api/v1/invoices` | Create customer AR or supplier AP invoice | `ACCOUNTANT`, `ERP_ADMIN` |
| `GET` | `/api/v1/costing/sales-orders/{orderId}` | Get planned vs. actual garment costing & margin | `ACCOUNTANT`, `SALES_MANAGER`, `EXECUTIVE` |
| `POST` | `/api/v1/maintenance-orders` | Create preventive or breakdown maintenance order | `PRODUCTION_MANAGER`, `ERP_ADMIN` |
| `POST` | `/api/v1/shipments` | Create packing list & shipment booking | `WAREHOUSE_OFFICER`, `SALES_MANAGER`, `ERP_ADMIN` |
| `POST` | `/api/v1/shipments/{id}/dispatch` | Dispatch shipment & generate export record | `WAREHOUSE_OFFICER`, `ERP_ADMIN` |
| `GET` | `/api/v1/reports/executive-dashboard` | Live KPI summary (Open Orders, Output %, Defect %, OTD %) | `EXECUTIVE`, `ERP_ADMIN`, Managers |
| `GET` | `/api/v1/reports/production` | Production efficiency & line variance report | `PRODUCTION_MANAGER`, `EXECUTIVE` |
| `POST` | `/api/v1/support-tickets` | Submit ERP support ticket | Any authenticated user |
- docs update on 2024-10-01
