.DEFAULT_GOAL := help
SHELL := /bin/bash
APP := campaignflow-contacts-api
TOPIC := contacts.v1

help: ## Danh sách lệnh
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN{FS=":.*?## "}{printf "  \033[36m%-14s\033[0m %s\n", $$1, $$2}'

up: ## Bật hạ tầng local (postgres, kafka, ui, prometheus, grafana)
	docker compose up -d
	@echo "Grafana http://localhost:3000 (admin/admin) · Kafka UI http://localhost:8090"

down: ## Tắt hạ tầng
	docker compose down

clean: ## Tắt và xoá volume (mất dữ liệu local)
	docker compose down -v

logs: ## Log hạ tầng
	docker compose logs -f --tail=50

app: ## Chạy contacts-api ở local
	mvn -q spring-boot:run -Dspring-boot.run.profiles=local

test: ## Chạy test
	mvn -q test

build: ## Build jar
	mvn -q -DskipTests package

liquibase: ## Xem trạng thái changelog (kiểm tra lock)
	docker compose exec postgres psql -U campaignflow -d campaignflow \
	  -c "select id, author, exectype, dateexecuted from databasechangelog order by orderexecuted desc limit 5;" \
	  -c "select * from databasechangeloglock;"

topics: ## Tạo topic (idempotent)
	docker compose exec kafka /opt/kafka/bin/kafka-topics.sh \
	  --bootstrap-server localhost:9092 --create --if-not-exists \
	  --topic $(TOPIC) --partitions 3 --replication-factor 1

lag: ## Xem consumer lag
	docker compose exec kafka /opt/kafka/bin/kafka-consumer-groups.sh \
	  --bootstrap-server localhost:9092 --describe --all-groups

smoke: ## Gọi thử API
	@curl -s -o /dev/null -w "health %{http_code}\n" localhost:8080/actuator/health
	@curl -s -X POST localhost:8080/contacts -H 'content-type: application/json' \
	  -d '{"externalRef":"c-0001","email":"demo@example.com","programId":"prog-1"}' -w "\ncreate %{http_code}\n"

k3d-up: ## Tạo cluster k8s local (cần k3d + helm)
	k3d cluster create campaignflow --agents 1 -p "8081:80@loadbalancer" --wait

k3d-down: ## Xoá cluster
	k3d cluster delete campaignflow

argocd-install: ## Cài ArgoCD vào cluster local
	kubectl create namespace argocd --dry-run=client -o yaml | kubectl apply -f -
	kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

.PHONY: help up down clean logs app test build liquibase topics lag smoke k3d-up k3d-down argocd-install
