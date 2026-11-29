# Kiến trúc CampaignFlow

Một hệ thống nhỏ, chạy thật trên máy cá nhân, dựng lại hình dạng của một nền tảng tiếp cận khách hàng
(campaign / outreach). Tám tầng dưới đây là bản đồ của cả series.

> Đây là **một hệ thống để học**, không phải thiết kế mẫu. Mọi lựa chọn ở đây đều có cái giá, và cái giá
> được nói ra trên hình ở đúng tập liên quan.

## Tám tầng

| Tầng | Thành phần | Trách nhiệm |
|---|---|---|
| 1. Client / Edge | api-gateway | một cửa vào, rate limit, auth |
| 2. Ứng dụng | contacts-api, segment-worker, action-worker, outreach-worker | mỗi service một domain, giao tiếp bằng event |
| 3. Dữ liệu | Postgres 16, schema riêng từng service, Liquibase, partition theo thời gian | dữ liệu có chủ, DDL là file |
| 4. Event | Kafka (KRaft), topics `contacts.v1`…, consumer group, DLT | ghép lỏng, at-least-once |
| 5. Nền tảng | Docker, k3d, kustomize, ArgoCD, GitHub Actions, GHCR | cluster state lấy từ git |
| 6. Quan sát | Micrometer, Prometheus, Grafana, OpenTelemetry, Sumo Logic | metrics, log, trace |
| 7. AI | Claude Code, MCP, skills | agent có ranh giới rõ |
| 8. Bảo mật | SOPS/age, Trivy, RBAC, NetworkPolicy, OIDC | secret ngoài git, quyền tối thiểu |

## Luồng chính

```mermaid
flowchart LR
  C[Client] --> GW[api-gateway]
  GW --> CT[contacts-api]
  CT -->|Liquibase| DB1[(contacts)]
  CT -->|ContactImported| K{{Kafka}}
  K -->|contacts.v1| SG[segment-worker]
  SG -->|SegmentAssigned| K
  K -->|segments.v1| NA[action-worker]
  NA --> DB2[(actions + history)]
  K -->|actions.v1| OU[outreach-worker]
  OU -->|sync| VENDOR[vendor / channel]
  VENDOR -->|response| OU
  OU -->|OutreachSent| K
  K -.->|DLT| DLT[(dead letter)]
  CT -.->|metrics| DD[Datadog / Prometheus]
  SG -.->|logs| SUMO[Sumo Logic]
  OU -.->|traces| OTEL[OTel / Tempo]
  BATCH[batch window 23:00] -.->|x50 traffic| K
```

## Ba ràng buộc đặc thù — phải nằm trên hình

**1. Cửa sổ batch cuối ngày.** Tải không đều: bình thường vài chục event/giây, tới 23:00 dồn lên
hàng chục lần khi file của khách được import. Mọi bài tối ưu (partition, pool, thread, HPA) phải được
kiểm ở cửa sổ này, không phải ở giờ thường.

**2. Ba tầng DNC.** Cùng một luật "không liên hệ" tồn tại ở ba nơi: file DNC của khách, cấp contact,
cấp program. Bỏ sót một tầng là gửi nhầm người.

**3. Hai nguồn trạng thái.** `actions.state` và `action_history` có thể trôi khỏi nhau sau REMOVE/MOVE
hoặc sau một lần xử lý dở dang. Đây là sự cố tốn thời gian nhất, và là lý do mùa 4 tồn tại.

## Ba môi trường

dev → test → prod bằng **kustomize overlay**, cùng một artifact. Promote là đổi overlay, không build lại.

## Cái gì KHÔNG có ở đây, và vì sao

| Không có | Vì sao | Học ở |
|---|---|---|
| Service mesh | 4 service không cần; thêm vào là thêm thứ phải vận hành | — |
| Sharding | 1 Postgres đủ cho quy mô demo; sharding là bài toán khác | — |
| Exactly-once | Không tồn tại end-to-end; dạy idempotent thay vì bán ảo tưởng | E10 |
| Multi-region | Ngoài phạm vi; nói rõ là ngoài phạm vi | — |

## Quyết định thiết kế

Xem [`adr/`](adr/) — mỗi quyết định một file, ghi cả cái giá.
