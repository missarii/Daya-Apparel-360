# Release Management — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-014 |
| **Version** | 1.0 |
| **Related Docs** | [Deployment Guide](deployment-guide.md), [UAT Plan](../uat/uat-plan.md) |

---

## 1. Versioning Policy

Daya Apparel 360 uses **Semantic Versioning (`MAJOR.MINOR.PATCH`)**:
- `MAJOR`: Breaking architectural or major multi-module ERP milestone (e.g., `1.0.0` Core Order-to-Export Go-Live).
- `MINOR`: New backwards-compatible module features or reports (e.g., `1.1.0` Barcode Scanner UI).
- `PATCH`: Bug fixes, security patches, or PL/SQL performance tuning (e.g., `1.0.1`).

---

## 2. CI/CD Promotion Pipeline (GitHub Actions)

1. **Pull Request Gate:** Static analysis, JUnit 5 unit tests, Oracle Testcontainers integration tests, TypeScript typecheck & Vite build.
2. **Container Build:** Build immutable Docker images tagged with Git SHA and semver (`ghcr.io/<org>/daya-backend:v1.0.0`, `daya-frontend:v1.0.0`).
3. **Staging Deployment:** Deploy to Staging, execute Flyway schema migrations, and run Playwright E2E smoke tests.
4. **Change Approval:** Verify linked `CHANGE_REQUESTS` record and UAT sign-off.
5. **Production Rollout:** Deploy during maintenance window; record deployment in `RELEASE_RECORDS`.

---

## 3. Database Migration & Rollback Strategy

- **Forward-Only Migrations:** Flyway scripts (`V1__...`, `V2__...`) are immutable once applied to Staging/Production. Never edit a deployed migration file; issue a new `V<N+1>__...` script.
- **Rollback Procedure:**
  1. **Application Rollback:** Re-deploy previous known-good Docker image tag (`vX.Y.Z-1`).
  2. **Database Compatibility:** Schema changes must remain backwards-compatible for `N-1` releases during rollout (additive columns/packages first, destructive drops in a later cleanup release).
  3. **Emergency DB Restore:** If data corruption occurs, restore pre-release Oracle Data Pump snapshot and mark the `RELEASE_RECORDS` row as `ROLLED_BACK`.
- docs update on 2024-09-04
