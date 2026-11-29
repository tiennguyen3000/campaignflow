# Bản đồ video — CampaignFlow

> ⚠️ **ĐÃ THAY THẾ 24/11/2026.** Bản hiện hành: [`campaignflow-schedule.xlsx`](../../content/tool-desk/campaignflow-schedule.xlsx) — 11 sheet, 45 video (38 lõi + 7 cắt được), domain đổi sang campaign/outreach, Liquibase, cửa sổ batch, mùa 4 nhất quán dữ liệu. File này giữ lại làm bản gốc v1.


**Nguyên tắc:** mỗi dòng = 1 video = 1 PR trong repo này. Cột "Artifact" là thứ phải có trong PR đó.
Không có artifact thì không đăng.

**Tổng:** 10 mùa, 38 video. 30 ngày đầu làm Mùa 0–3 (E00–E11).

---

## Mùa 0 · Bản đồ (1 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E00 | The whole pipeline on one page (what we're building) | `backend project from scratch` | `docs/architecture.svg` + README |

## Mùa 1 · Ứng dụng (4 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E01 | An order API in 20 minutes (Spring Boot 3 + Java 21) | `spring boot rest api` | `pom.xml`, `ShopflowApplication`, `/actuator/health` |
| E02 | Your DB schema should be a file, not a guess | `flyway spring boot` | `V1__init.sql`, `ddl-auto: validate` |
| E03 | Stop returning 500 for a bad request | `spring boot validation error handling` | `@ControllerAdvice`, ProblemDetail |
| E04 | My tests use a real Postgres, not H2 | `testcontainers spring boot` | `*IT.java` + Testcontainers |

## Mùa 2 · Môi trường local (2 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E05 | The 6 containers I start before writing any code | `docker compose postgres kafka` | `docker-compose.yml`, `make up` |
| E06 | This index took my query from 900ms to 4ms | `postgres explain analyze index` | `EXPLAIN ANALYZE` trước/sau trên hình |

## Mùa 3 · Events & Kafka (5 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E07 | The dual-write bug almost every Spring app has | `dual write problem kafka` | publish trong transaction, tái hiện mất event |
| E08 | Kafka partitions and keys, explained on real lag | `kafka partition key ordering` | Kafka UI: 3 partition, key=customerId |
| E09 | Duplicate messages are normal — handle it | `kafka idempotent consumer` | bảng `processed_events`, unique key |
| E10 | Retries and DLQ: what to do with a poison message | `kafka dead letter queue spring` | `@RetryableTopic`, DLQ trên Kafka UI |
| E11 | Outbox pattern: the fix, step by step | `transactional outbox kafka` | `outbox` table + relay + test |

## Mùa 4 · Observability (5 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E12 | Metrics that matter: the RED method on a real service | `spring boot micrometer prometheus` | Grafana dashboard JSON trong repo |
| E13 | How to read a latency graph (averages lie) | `p95 p99 latency` | 1 panel 3 đường p50/p95/p99, giải thích |
| E14 | Logs are data: searching them properly | `sumo logic query tutorial` | 5 query thật + filter/parse trên Sumo |
| E15 | One trace across API → Kafka → consumer | `opentelemetry spring kafka tracing` | trace waterfall trong Grafana Tempo |
| E16 | SLOs and the alert that should actually page you | `slo error budget prometheus` | recording rule + alert rule |

## Mùa 5 · Container & CI (3 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E17 | 800MB → 180MB: a Dockerfile that isn't an accident | `spring boot dockerfile multi stage` | before/after `docker images` |
| E18 | Why your GitHub Actions build takes 12 minutes | `github actions maven cache` | cache config, số phút trước/sau |
| E19 | Push an image safely (GHCR + Trivy + no PAT) | `ghcr github actions docker` | workflow + scan report |

## Mùa 6 · Kubernetes local (4 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E20 | From docker run to a real cluster (k3d in 5 minutes) | `k3d local kubernetes` | cluster + first deploy |
| E21 | Readiness vs liveness: how I caused an outage with both wrong | `kubernetes readiness liveness probe` | tái hiện outage, sửa probe |
| E22 | ConfigMap, Secret, rolling update, rollback | `kubernetes rolling update rollback` | `kubectl rollout undo` trên hình |
| E23 | Load test with k6 and read the numbers | `k6 load test kubernetes hpa` | k6 output + HPA scaling |

## Mùa 7 · GitOps (3 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E24 | ArgoCD on a laptop: GitOps without a cloud bill | `argocd local cluster` | Argo UI sync xanh |
| E25 | I changed the cluster by hand — ArgoCD reverted it | `argocd drift selfheal` | drift → selfHeal demo |
| E26 | Sync waves and app-of-apps | `argocd sync waves` | 3 app con, thứ tự deploy |

## Mùa 8 · AI trong công việc (4 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E27 | I gave Claude Code a ticket, then reviewed the diff | `claude code spring boot` | PR do agent tạo + review của bạn |
| E28 | Connect an agent to Kafka and Postgres (MCP), safely | `mcp server postgres kafka` | MCP config + giới hạn quyền |
| E29 | How I package my workflow into a reusable skill | `claude skill SKILL.md` | `skills/*/SKILL.md` + demo agent dùng |
| E30 | What the agent must never touch (guardrails) | `ai coding agent guardrails` | allowlist, review checklist, cost log |

## Mùa 9 · Bảo mật (4 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E31 | Secrets: from .env to SOPS/age (and why not plain Secret) | `kubernetes secrets sops age` | Secret mã hoá trong git |
| E32 | Supply chain: SBOM, Trivy, pinned digests | `container sbom trivy` | SBOM + bảng CVE |
| E33 | Least privilege in a cluster people forget | `kubernetes rbac network policy` | Role + NetworkPolicy chặn thử |
| E34 | AWS without long-lived keys (OIDC) | `github actions aws oidc` | IAM role + workflow không secret |

## Mùa 10 · Vận hành & tổng kết (3 video)

| # | Tiêu đề | Từ khoá | Artifact |
|---|---|---|---|
| E35 | I broke it live and diagnosed it with dashboards | `incident postmortem backend` | postmortem viết thật |
| E36 | What this costs in the cloud (and how to pay less) | `aws cost small project` | bảng chi phí |
| E37 | Capstone: commit → CI → image → Argo → dashboard, one take | `ci cd pipeline spring boot kubernetes` | không cắt, chạy thật |

---

## Cách dùng bảng này

1. **Không đổi thứ tự.** Mùa sau dùng artifact mùa trước; đổi là phải làm lại.
2. **Một video = một PR.** Người xem xem được lịch sử thật, đây là khác biệt so với video dạy suông.
3. **Nếu một video không tái hiện được lỗi trên hình → đổi đề tài,** đừng giải thích bằng miệng.
