# aws-java-project

Spring Boot scaffold with a web UI plus AWS SQS, SNS, and DynamoDB
integration and health checks — a starting point for learning DevOps
basics (containers, health checks, config via env vars) that you'll later
deploy to Kubernetes.

## What's here

- **Spring Boot 3.3 (Java 17)** web app with Actuator.
- **A static web page** (`src/main/resources/static/index.html`) served at
  `/` — plain HTML/JS/CSS, no build step, calls the REST endpoints below via
  `fetch()`. Shows live health status and has buttons to send/receive SQS
  messages, publish SNS notifications, and put/get/list DynamoDB items.
- **AWS SDK v2 clients** for SQS, SNS, and DynamoDB (`AwsConfig`), configured
  via `application.yml` / environment variables — no hardcoded credentials.
  Uses the default AWS credential provider chain (env vars,
  `~/.aws/credentials`, instance/task role, etc. — this matters once you're
  on k8s: IRSA/pod identity plugs in with zero code changes).
- **Custom health indicators** registered under Actuator — each checks real
  connectivity to its AWS resource and shows up as its own component at
  `/actuator/health`:
  - `sqs` — reads the queue's `ApproximateNumberOfMessages` attribute.
  - `sns` — fetches the topic's attributes.
  - `dynamodb` — describes the table and reports DOWN unless it's `ACTIVE`.
- **Working example endpoints** proving each integration end-to-end:
  - `POST /api/messages` — send a message to the SQS queue.
  - `GET /api/messages` — receive (and delete) up to 5 messages.
  - `POST /api/notifications` — publish a message to the SNS topic.
  - `POST /api/table/items` — write `{ "id": "...", "data": "..." }` to DynamoDB.
  - `GET /api/table/items/{id}` — read an item back by id.
  - `GET /api/table/items` — list up to 25 items (demo-scale, not for
    production — DynamoDB scans don't scale).
  - `GET /api/table/status` — read back the DynamoDB table's status.
- **`Dockerfile`** — multi-stage build (Maven build stage → slim JRE runtime
  stage) so the same image works locally, in CI, and eventually in k8s.

## Requirements

- Java 17+
- Maven 3.8+
- An AWS account with an SQS queue, an SNS topic, and a DynamoDB table
  (single string partition key named `id`), plus credentials available
  locally (e.g. `aws configure`, or env vars).

Create a DynamoDB table quickly with:

```bash
aws dynamodb create-table \
  --table-name my-table \
  --attribute-definitions AttributeName=id,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST
```

## Configuration

Set these via environment variables (or edit `src/main/resources/application.yml`):

| Variable                          | Required | Description                                                     |
|-------------------------------------|----------|-------------------------------------------------------------------|
| `AWS_REGION`                        | yes      | e.g. `us-east-1`                                                  |
| `AWS_SQS_QUEUE_URL`                  | yes      | Full SQS queue URL                                                |
| `AWS_SQS_ENDPOINT_OVERRIDE`          | no       | LocalStack/local SQS endpoint override                           |
| `AWS_SNS_TOPIC_ARN`                  | yes      | SNS topic ARN                                                    |
| `AWS_SNS_ENDPOINT_OVERRIDE`          | no       | LocalStack/local SNS endpoint override                           |
| `AWS_DYNAMODB_TABLE_NAME`            | yes      | DynamoDB table name                                               |
| `AWS_DYNAMODB_ENDPOINT_OVERRIDE`     | no       | LocalStack/local DynamoDB endpoint override                      |

Standard AWS credential env vars also apply: `AWS_ACCESS_KEY_ID`,
`AWS_SECRET_ACCESS_KEY`, `AWS_SESSION_TOKEN` (if using temporary creds).

Each resource's health check only fails if that resource is actually
configured and unreachable — but note the services throw
`IllegalStateException` if you call their endpoints without a queue URL /
topic ARN / table name set, so you'll want all three configured before
running locally, or just avoid clicking the buttons for the ones you're not
using yet (the web page will show the error inline).

## Running locally

```bash
export AWS_REGION=us-east-1
export AWS_SQS_QUEUE_URL=https://sqs.us-east-1.amazonaws.com/123456789012/my-queue
export AWS_SNS_TOPIC_ARN=arn:aws:sns:us-east-1:123456789012:my-topic
export AWS_DYNAMODB_TABLE_NAME=my-table
export AWS_ACCESS_KEY_ID=...
export AWS_SECRET_ACCESS_KEY=...

mvn spring-boot:run
```

Then open **http://localhost:8080** in a browser for the web UI, or hit the
API directly:

```bash
# Health check (includes SQS, SNS, DynamoDB connectivity)
curl http://localhost:8080/actuator/health

# Send / receive an SQS message
curl -X POST http://localhost:8080/api/messages \
  -H "Content-Type: application/json" \
  -d '{"body": "hello from aws-java-project"}'
curl http://localhost:8080/api/messages

# Publish an SNS notification
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{"message": "hello from aws-java-project"}'

# Put / get / list DynamoDB items
curl -X POST http://localhost:8080/api/table/items \
  -H "Content-Type: application/json" \
  -d '{"id": "item-1", "data": "hello"}'
curl http://localhost:8080/api/table/items/item-1
curl http://localhost:8080/api/table/items

# Check DynamoDB table status
curl http://localhost:8080/api/table/status
```

## Building a jar

```bash
mvn clean package
java -jar target/aws-java-project.jar
```

## Running in Docker

```bash
docker build -t aws-java-project .
docker run -p 8080:8080 \
  -e AWS_REGION=us-east-1 \
  -e AWS_SQS_QUEUE_URL=https://sqs.us-east-1.amazonaws.com/123456789012/my-queue \
  -e AWS_SNS_TOPIC_ARN=arn:aws:sns:us-east-1:123456789012:my-topic \
  -e AWS_DYNAMODB_TABLE_NAME=my-table \
  -e AWS_ACCESS_KEY_ID=... \
  -e AWS_SECRET_ACCESS_KEY=... \
  aws-java-project
```

Then browse to http://localhost:8080 the same as running locally. This is
the same image you'll eventually point a Kubernetes Deployment at — the
`ENV`-driven config here maps directly to a k8s `ConfigMap`/`Secret`, and
`/actuator/health` maps directly to liveness/readiness probes (see below).

## Testing without real AWS

The included smoke test mocks `SqsClient`, `SnsClient`, and `DynamoDbClient`
so `mvn test` runs without credentials. For actual local integration
testing, point the `*_ENDPOINT_OVERRIDE` variables at a
[LocalStack](https://www.localstack.cloud/) instance.

## Taking this to Kubernetes later

When you're ready, this project maps onto k8s concepts pretty directly —
useful things to explore when you get there:

- **Deployment** running the Docker image above, with `AWS_*` values coming
  from a `ConfigMap` (non-secret settings like region/queue URL) and a
  `Secret` (credentials) — or better, no static credentials at all if your
  cluster supports IRSA (EKS) / Workload Identity equivalents, since
  `DefaultCredentialsProvider` picks those up automatically.
- **Liveness probe**: `GET /actuator/health/liveness` — restarts the pod if
  the JVM itself is wedged.
- **Readiness probe**: `GET /actuator/health/readiness` — pulls the pod out
  of the Service's load-balancing rotation; combine this with the `sqs` /
  `sns` / `dynamodb` indicators if you want "can't reach AWS" to also mean
  "not ready."
- **Service + Ingress** (or a k8s `LoadBalancer` Service) to expose the web
  UI and API outside the cluster.
- **HorizontalPodAutoscaler** targeting CPU or a custom metric, since this
  app is stateless (all state lives in SQS/SNS/DynamoDB, not in memory).

## Extending this

Natural next steps as you add functionality:

- Add more AWS service clients as `@Bean`s in `AwsConfig` (S3Client, ...) and
  a matching health indicator for each — follow the same pattern as
  `SqsHealthIndicator` / `SnsHealthIndicator` / `DynamoDbHealthIndicator`.
- Add more `@DynamoDbBean` domain classes alongside `Item` as your data
  model grows, following the same `DynamoDbTable<T>` pattern in
  `DynamoDbService`.
- Add a message consumer (e.g. `@Scheduled` poller or Spring Cloud AWS
  messaging listener) if you need to process incoming SQS/SNS messages in
  the background, not just on-demand via the web UI.
- Add `spring-boot-starter-security` if these endpoints need auth before you
  expose them publicly.
- Wire up IAM roles for service accounts (IRSA) or task roles instead of
  static keys once you deploy — the `DefaultCredentialsProvider` picks these
  up automatically, no code changes needed.
