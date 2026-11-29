# ADR-0001 — Phạm vi hệ thống demo

- **Ngày:** 29/11/2026
- **Trạng thái:** accepted

## Bối cảnh

Cần một hệ thống đủ nhỏ để chạy trên laptop 16 GB, nhưng đủ thật để mọi khái niệm production xuất hiện
tự nhiên: transaction, idempotency, retry, DLQ, consumer lag, outbox, SLO, drift, migration lock.

## Quyết định

Bốn service lõi, một Postgres, một Kafka broker, chạy local:

| Service | Trách nhiệm |
|---|---|
| `contacts-api` | nhận contact từ file, ghi DB, phát `ContactImported` |
| `segment-worker` | áp rule, gán action group |
| `action-worker` | giữ trạng thái active/history, chống lệch |
| `outreach-worker` | gửi ra vendor, nhận phản hồi |

Không dùng service mesh, không sharding, không multi-region.

## Cái giá

- **4 service không chứng minh được vấn đề của 15 service.** Cái mất: chi phí vận hành theo số service,
  quy ước đặt tên topic khi có 45 topic, và việc một service chết làm nghẽn cả chuỗi. Series nói rõ
  giới hạn này thay vì giả vờ.
- **Một broker nghĩa là không có replication.** Không dạy được `min.insync.replicas`, mất broker, hay
  leader election. Đó là chủ đề của một hệ thống khác.
- **Postgres đơn lẻ** bỏ qua read replica, failover, connection pooling ở tầng proxy.

## Khi nào xem lại

Nếu series lên tới phần cần chứng minh vấn đề của nhiều service (hoặc người xem yêu cầu), mở rộng
lên 8–10 service trong một cụm k3d lớn hơn — nhưng **không** làm trước khi có 20 tập, vì mỗi service
thêm vào là một môi trường phải giữ cho chạy được.
