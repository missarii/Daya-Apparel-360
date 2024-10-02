# Deployment Guide — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-012 |
| **Version** | 1.0 |
| **Related Docs** | [Technical Architecture](../architecture/technical-architecture.md), [Release Management](release-management.md) |

---

## 1. Environment Topology

### 1.1 Local Development (Docker Compose)
Services orchestrated in local development:
- `frontend`: React + Vite / Nginx container (`:3000` / `:80`)
- `backend`: Spring Boot 3 Java 21 service (`:8080`)
- `oracle-db`: `gvenzl/oracle-free:23-slim` (`:1521`, PDB `FREEPDB1`)
- `redis`: `redis:7-alpine` (`:6379`)
- `rabbitmq`: `rabbitmq:3-management-alpine` (`:5672`, management UI `:15672`)
- `minio`: `minio/minio` (`:9000`, console `:9001`)
- `monitoring`: Prometheus (`:9090`) & Grafana (`:3001`)

### 1.2 Production Topology
```text
Internet -> Nginx (TLS 1.2/1.3) -> React Static Assets
                                -> Spring Boot Backend -> Oracle Database
                                                       -> Redis / RabbitMQ / MinIO
```

---

## 2. Prerequisites & Resource Sizing

- **Host OS:** Linux (Ubuntu 22.04+ / RHEL 9+) with Docker Engine 24+ and Docker Compose v2.
- **Minimum RAM:** `8 GB` local dev (`16 GB` recommended with Oracle Free + Grafana + Metabase).
- **Licensing Note:** Oracle Database Free (`gvenzl/oracle-free`) is used for local development, CI, and staging validation subject to Oracle Free license terms (2 CPU threads, 2 GB RAM, 12 GB user data cap). Production company deployments for Daya Apparel Export (Pvt) Ltd should provision licensed Oracle Standard or Enterprise Edition (or an approved production Oracle instance).

---

## 3. Required Environment Variables (`.env`)

Never commit `.env` to Git. Configure:
```ini
ORACLE_PDB=FREEPDB1
ORACLE_PWD=<strong-sys-password>
DB_USERNAME=daya_erp
DB_PASSWORD=<strong-app-password>
JWT_SECRET=<256-bit-base64-secret>
REDIS_HOST=redis
RABBITMQ_USER=daya_mq
RABBITMQ_PASS=<strong-mq-password>
MINIO_ROOT_USER=daya_minio
MINIO_ROOT_PASSWORD=<strong-minio-password>
```

---

## 4. Database Initialization & Backup Strategy

1. **Automated Schema Migration:** Spring Boot runs Flyway (`classpath:db/migration` mapped to `database/migrations`) on startup, or apply manually via `database/README.md`.
2. **Daily Backup Procedure:**
   - Logical export via Oracle Data Pump (`expdp`) scheduled via cron/timer with 30-day encrypted retention in off-host object storage.
   - MinIO bucket replication/snapshot for uploaded inspection photos and export PDFs.
   - Quarterly restore drill into a clean container to verify RPO (`<= 24h`) and RTO (`<= 2h`).
