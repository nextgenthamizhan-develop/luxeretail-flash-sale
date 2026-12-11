# LuxeRetail Flash Sale — Case Study 4 (AWS)

Two Spring Boot microservices for a 24-hour global flash sale:

- **inventory-service** — stock management with atomic reservation (`POST /api/inventory/{sku}/reserve`, 409 when sold out)
- **order-service** — accepts orders (202 + SQS enqueue), then asynchronously reserves stock and marks orders CONFIRMED/REJECTED

## Architecture (AWS)
CloudFront → Route 53 + ALB + WAF → ECS Fargate (2 services, auto-scaling) → ElastiCache Redis (hot reads), SQS (checkout decoupling), Aurora PostgreSQL. Secrets in AWS Secrets Manager via IAM task roles. DevSecOps: GitHub Actions → Maven tests → SonarCloud Quality Gate → Docker → Trivy (fail on CRITICAL) → ECR → ECS blue/green deploy.

## Run locally
`docker compose up --build` (order-service needs a real SQS_QUEUE_URL + AWS credentials for queue processing).

## Demo flow
1. `POST /api/inventory` {"sku":"SALE-001","name":"Flash Phone","stock":100}
2. `POST /api/orders` {"sku":"SALE-001","quantity":2,"customerEmail":"buyer@example.com"} → 202 PENDING
3. `GET /api/orders/{id}` → CONFIRMED (stock reserved via SQS worker)
4. Order beyond stock → REJECTED (no overselling)
