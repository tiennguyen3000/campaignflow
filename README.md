# CampaignFlow — dự án demo để quay video

Một hệ thống nhỏ **chạy thật** trên máy cá nhân, dựng lại đúng hình dạng công việc của một
backend engineer làm hệ thống chiến dịch tiếp cận: contact → segment → action group → outreach.

**Không dùng dữ liệu, tài khoản hay repo của công ty.** Mọi thứ là mã nguồn mở, free tier,
và dữ liệu tổng hợp. Đây là điều kiện để kênh tồn tại.

## Hệ thống

| Thành phần | Vai trò | Trạng thái |
|---|---|---|
| `contacts-api` | Spring Boot REST API, ghi Postgres bằng Liquibase, phát `ContactImported` | có |
| `segment-worker` | Áp rule, gán action group (NAG) | mùa 3–4 |
| `action-worker` | Giữ trạng thái active/history, chống lệch | mùa 3–4 |
| `outreach-worker` | Gửi ra vendor, nhận phản hồi | mùa 3–5 |
| Postgres 16 | dữ liệu | có |
| Kafka 3.9 (KRaft) | event bus, `contacts.v1` | có |
| Kafka UI | xem topic, partition, lag, message | có |
| Prometheus + Grafana | metrics, dashboard | có |
| ArgoCD | GitOps, sync từ repo này | có manifest |
| GitHub Actions + GHCR | build, test, image, scan | có workflow |

## Chạy trong 3 lệnh

```bash
docker compose up -d     # postgres + kafka + ui + prometheus + grafana
make topics              # tạo topic contacts.v1 (3 partition)
make app                 # chạy contacts-api
```

Kiểm tra:

```bash
curl -s localhost:8080/actuator/health | jq
make smoke               # POST một contact thật
curl -s localhost:8080/contacts | jq
make lag                 # consumer lag
make liquibase           # trạng thái changelog + lock
```

Mở: Grafana http://localhost:3000 (admin/admin) · Kafka UI http://localhost:8090 ·
Prometheus http://localhost:9091

## Vì sao Liquibase chứ không phải Flyway

Đây là tool công ty dùng. Ba thứ chỉ Liquibase mới dạy được:
1. **Changelog YAML** review trong PR như code.
2. **`DATABASECHANGELOGLOCK`** — pod chết giữa lúc migrate là lock kẹt, deploy không lên.
   Đây là một sự cố thật, và là một video (E42).
3. **Rollback** khai báo theo từng changeset, nên rollback không phải lý thuyết.

`make liquibase` in cả hai bảng để bạn thấy lock ngay trên màn hình.

## Ánh xạ sang công cụ công ty

| Ở nhà | Ở công ty | Khác gì |
|---|---|---|
| GHCR | JFrog Artifactory | cùng khái niệm: registry + version bất biến; pull theo digest, không theo tag |
| Trivy | JFrog Xray | cùng việc: quét CVE image + thư viện, tạo SBOM |
| Prometheus + Grafana + Tempo | Datadog (APM, profiler, monitor) | cùng chuẩn OTel/Prometheus; Datadog thêm profiler |
| Sumo Logic free tier | Sumo Logic | **giống hệt** — dùng đúng tool thật |
| k3d + kustomize | EKS + kustomize | cùng manifest, khác chỗ chạy |
| Postgres 16 Docker | Postgres managed | cùng engine |

Nguyên tắc: **học đúng khái niệm, nói rõ trên hình khi nào là bản thay thế.** Đừng giả vờ GHCR là JFrog.

## Bản đồ video

[`docs/episode-map.md`](docs/episode-map.md) — bản v1, đã được thay bằng
`content/tool-desk/campaignflow-schedule.xlsx` (45 video, 12 mùa).

## Nguyên tắc

1. Mỗi video = **một PR** trong repo này. Người xem theo dõi được lịch sử thật.
2. Không cảnh nào dựng bằng slide. Nếu phải giải thích, quay màn hình đang chạy.
3. Mọi con số trong video phải đọc được từ dashboard hoặc terminal thật.
4. Không dùng dữ liệu khách hàng. Email trong demo đã hash ngay từ schema.
