# Security Design — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-006 |
| **Version** | 1.0 |
| **Related Docs** | [Technical Architecture](technical-architecture.md), [SRS](../requirements/srs.md) |

---

## 1. Security Objectives

ERP systems store confidential pricing, supplier contracts, customer orders, financial ledgers, and operational records. Security controls ensure **confidentiality**, **integrity**, **least-privilege access**, and **complete non-repudiation** across all APIs and database transactions.

---

## 2. Authentication Architecture

- **Framework:** Spring Security 6 stateless filter chain (`SecurityFilterChain`).
- **Token Strategy:** Short-lived JWT Access Tokens (`15 min`, HS256/RS256) + HTTP-only Refresh Tokens (`7 days`) stored/revoked in Redis. Optional integration path with **Keycloak (OAuth 2.0 / OIDC)** for enterprise SSO.
- **Password Storage:** `BCryptPasswordEncoder` (cost factor `12`). Passwords are never logged, returned in DTOs, or stored in plaintext.
- **Brute-Force Protection:** Redis-backed sliding-window rate limiter on `/api/v1/auth/login` (max `5` failed attempts per IP/username per `15 minutes` -> HTTP `429`).

---

## 3. Role-Based Access Control (RBAC) Matrix

Roles are enforced at the Spring Controller/Service layer using `@PreAuthorize("hasAuthority(...)")` and reflected in the React UI navigation guards.

| Module / Capability | ERP_ADMIN | SALES_MGR | PROC_OFF | WH_OFF | PROD_MGR | QA_INSP | ACCOUNTANT | EXECUTIVE |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Org, Users & Roles | RW | - | - | - | - | - | - | R |
| Customers & Quotations | RW | RW | - | - | - | - | R | R |
| Sales Orders (Create/Confirm) | RW | RW | R | R | R | - | R | R |
| Suppliers & Purchase Orders | RW | - | RW | R | R | - | R | R |
| Goods Receipt & Stock Issue | RW | - | R | RW | R | - | R | R |
| Production Orders & WIP | RW | R | - | R | RW | R | - | R |
| Production Material Override | RW | - | - | - | RW | - | - | - |
| Quality Inspections & NCR | RW | - | - | - | R | RW | - | R |
| Invoices, Payments & Costing | RW | R | R | - | - | - | RW | R |
| Export Shipments & Packing | RW | R | - | RW | R | R | R | R |
| Maintenance & Assets | RW | - | - | - | RW | - | R | R |
| Executive Reports & KPIs | RW | R | R | R | R | R | RW | RW |
| Support Tickets | RW | RW | RW | RW | RW | RW | RW | R |

*Legend: `RW` = Read & Write/Execute, `R` = Read-only, `-` = Denied (`403 Forbidden`).*

---

## 4. Application & Database Security Controls

1. **SQL Injection Prevention:** All JPA queries use parameterized JPQL/Criteria; all JDBC/Oracle queries use bind variables (`?` / `:param`) and `SimpleJdbcCall`. Dynamic string concatenation in SQL is strictly prohibited.
2. **Input Validation:** Strict Jakarta Bean Validation (`@NotNull`, `@Positive`, `@Size`, `@Pattern`) on all Request DTOs; entities are never bound directly to HTTP payloads.
3. **Secrets Management:** Database passwords, JWT signing keys, RabbitMQ credentials, and MinIO keys are injected strictly via environment variables (`.env` excluded from Git via `.gitignore`, or Docker/CI secrets).
4. **Transport Security:** TLS 1.2/1.3 terminated at Nginx in staging/production with HSTS, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, and strict CORS allowlist.
5. **Audit Trail & Non-Repudiation:**
   - Every table includes `CREATED_AT`, `CREATED_BY`, `UPDATED_AT`, `UPDATED_BY`.
   - Critical state changes (order confirm/cancel, PO approval, material override, NCR closure, invoice posting) write an immutable row to `AUDIT_LOGS` and `STATUS_HISTORY`, including `USER_ID`, `ACTION`, `ENTITY_NAME`, `ENTITY_ID`, `OLD_VALUE`, `NEW_VALUE`, and `CORRELATION_ID`.
6. **File Upload Safety:** MinIO document uploads validate MIME type, extension allowlist (`pdf`, `png`, `jpg`, `xlsx`), and max file size (`10 MB`) before issuing presigned URLs.
- docs update on 2024-10-16
