# Daya Apparel 360 — Documentation Index

Welcome to the official engineering and implementation documentation for **Daya Apparel 360** at **Daya Apparel Export (Pvt) Ltd**. All 16 documents below form a cohesive specification covering requirements, architecture, Oracle database design, OpenAPI contracts, implementation planning, UAT, and production operations.

## 1. Requirements & Scope
| Document | Description | Link |
| --- | --- | --- |
| **Project Charter** | Objectives, scope boundaries, stakeholders, governance, success criteria | [project-charter.md](requirements/project-charter.md) |
| **Business Requirements Document (BRD)** | Business problems, Order-to-Export scenario, KPIs, process requirements | [brd.md](requirements/brd.md) |
| **Software Requirements Specification (SRS)** | Formal functional (`FR-*`) & non-functional (`NFR-*`) requirements, traceability | [srs.md](requirements/srs.md) |
| **Functional Specification** | Detailed module behaviors, state machines, calculations, validations | [functional-specification.md](requirements/functional-specification.md) |

## 2. Architecture, Security & APIs
| Document | Description | Link |
| --- | --- | --- |
| **Technical Architecture** | Modular monolith structure, Spring Boot + JPA/JDBC, RabbitMQ, Redis, MinIO | [technical-architecture.md](architecture/technical-architecture.md) |
| **Security Design** | Authentication (JWT/OIDC), RBAC permission matrix, audit logging, OWASP controls | [security-design.md](architecture/security-design.md) |
| **API Documentation** | REST conventions, standard envelopes, error codes, module endpoint reference | [api-documentation.md](api/api-documentation.md) |
| **OpenAPI 3.1 Contract** | Machine-readable API specification for frontend/backend codegen & testing | [openapi.yaml](api/openapi.yaml) |

## 3. Oracle Database Design
| Document | Description | Link |
| --- | --- | --- |
| **Database Design & ERD** | Mermaid ERD, normalization, ledger model, indexing, PL/SQL package architecture | [database-design.md](database/database-design.md) |

## 4. Implementation, Migration & Testing
| Document | Description | Link |
| --- | --- | --- |
| **Implementation Plan** | 8-phase roadmap, vertical slice strategy, sprint milestones, definition of done | [implementation-plan.md](implementation/implementation-plan.md) |
| **Data Migration Plan** | Legacy data extraction, cleansing, Oracle staging/validation, cutover checklist | [data-migration-plan.md](implementation/data-migration-plan.md) |
| **UAT Plan** | End-to-end 10,000-trouser Order-to-Export scenarios, acceptance criteria, sign-off | [uat-plan.md](uat/uat-plan.md) |

## 5. Operations, Deployment & Manuals
| Document | Description | Link |
| --- | --- | --- |
| **Deployment Guide** | Docker Compose with Oracle Database Free, Nginx TLS, Prometheus/Grafana, backups | [deployment-guide.md](deployment/deployment-guide.md) |
| **Support Manual** | L1/L2/L3 incident triage, SLA targets, Oracle/RabbitMQ troubleshooting runbooks | [support-manual.md](deployment/support-manual.md) |
| **Release Management** | Semantic versioning, Flyway database migrations, staging promotion, rollback | [release-management.md](deployment/release-management.md) |
| **User Manual** | Role-based step-by-step operational guide across all ERP departments | [user-manual.md](user-manual/user-manual.md) |
