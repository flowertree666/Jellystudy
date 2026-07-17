# JellyStudy Dubbo Split

JellyStudy has been split into three Spring Boot applications and one shared API module:

- `jellystudy-api`: shared Dubbo interfaces, DTOs, and MongoDB document models
- `jellystudy-knowledge-app`: knowledge point application
- `jellystudy-question-app`: question and answer application
- `jellystudy-evaluation-app`: DeepSeek-based question and answer evaluation application
- `jellystudy-growth-app`: community growth, tasks, leaderboard summary, and AI growth analysis application

## Architecture

- Knowledge point REST APIs are provided by `jellystudy-knowledge-app` on `http://localhost:8081`
- Question and load-test REST APIs are provided by `jellystudy-question-app` on `http://localhost:8082`
- AI evaluation is invoked through `jellystudy-question-app` REST endpoints and executed by `jellystudy-evaluation-app`
- Growth REST APIs are provided by `jellystudy-growth-app` on `http://localhost:8085`
- Knowledge point services are exposed through Dubbo Triple on `tri://127.0.0.1:50051`
- Question and load-test services are exposed through Dubbo Triple on `tri://127.0.0.1:50052`
- Evaluation services are exposed through Dubbo Triple on `tri://127.0.0.1:50053`
- Growth services are exposed through Dubbo Triple on `tri://127.0.0.1:50055`
- Trace data is exported to Zipkin at `http://localhost:9411`

`QuestionController`, `LoadTestController`, and `KnowledgePointController` now call Dubbo services instead of local Spring services.

`jellystudy-question-app` additionally demonstrates Nacos config access through `GET /api/system/runtime` and `GET /api/system/nacos-config`.
`jellystudy-growth-app` demonstrates Nacos config access through `GET /api/growth/system/runtime` and consumes RabbitMQ events published by `jellystudy-question-app`.

## Modules

### `jellystudy-api`

- Shared Dubbo interfaces:
  - `KnowledgePointDubboService`
  - `QuestionDubboService`
  - `LoadTestDubboService`
  - `EvaluationDubboService`
- Shared DTOs and MongoDB documents used by both applications

### `jellystudy-knowledge-app`

- Owns `knowledge_points`
- Exposes the knowledge point Dubbo service
- Calls the question Dubbo service to refresh `questionCount` and validate delete operations

### `jellystudy-question-app`

- Owns `questions`
- Exposes question and load-test Dubbo services
- Calls the knowledge point Dubbo service to resolve and refresh knowledge points
- Forwards AI evaluation REST requests to the evaluation Dubbo service

### `jellystudy-evaluation-app`

- Calls DeepSeek chat completions for question and answer assessment
- Writes latest question or answer evaluation results back into the `questions` collection
- Stores each evaluation run in the `evaluation_records` collection

### `jellystudy-growth-app`

- Owns `growth_accounts`, `growth_records`, and `ai_growth_reports`
- Consumes question, answer, comment, and answer-like events through RabbitMQ
- Exposes growth summary and task APIs
- Generates AI growth analysis using DeepSeek or a local fallback summary

## Run

Make sure MongoDB is available at:

```text
mongodb://admin:123456@localhost:27017/jellystudy?authSource=admin
```

The repository root `docker-compose.yml` is used here to start tracing, registry infrastructure, and containerized business services:

- MongoDB
- Redis
- Redis Insight
- RabbitMQ
- Nacos
- Zipkin
- `jellystudy-knowledge-app`
- `jellystudy-evaluation-app`
- `jellystudy-question-app` instance 1
- `jellystudy-question-app` instance 2
- `jellystudy-growth-app`

MongoDB can be provided either by Docker or by a local server already running on `localhost:27017`.

Before using Docker-based startup, make sure Docker Desktop is running.

Build all modules:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
mvn -q -DskipTests package
```

Configure the DeepSeek API key before starting the evaluation service:

```powershell
$env:DEEPSEEK_API_KEY='your-deepseek-api-key'
```

Publish the sample Nacos config:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\publish-nacos-config.ps1
```

The sample Nacos config item used for verification is:

```properties
jellystudy.system.notice=JellyStudy question-app config from Nacos
```

## One-command Local Startup

Start Nacos, Zipkin, and all three business applications:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\start-jellystudy-stack.ps1 -DeepSeekApiKey 'your-deepseek-api-key'
```

The startup script now attempts to publish `nacos-config/jellystudy-question-app.properties` and `nacos-config/jellystudy-growth-app.properties` to Nacos automatically.

## Docker Packaging

Build all modules first:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
mvn -s .mvn-mirror-settings.xml -q -DskipTests package
```

Start the full Docker stack:

```powershell
docker compose up -d --build
```

After startup:

- `question-app-1`: `http://localhost:8082`
- `question-app-2`: `http://localhost:8084`
- `knowledge-app`: `http://localhost:8081`
- `evaluation-app`: `http://localhost:8083`
- `growth-app`: `http://localhost:8085`
- Nacos console: `http://localhost:8848/nacos`
- RabbitMQ console: `http://localhost:15672`
- Runtime config endpoint: `http://localhost:8082/api/system/runtime`
- Nacos notice endpoint: `http://localhost:8082/api/system/nacos-config`
- Growth runtime config endpoint: `http://localhost:8085/api/growth/system/runtime`

Use `http://localhost:8082/api/system/runtime` and `http://localhost:8084/api/system/runtime` to verify that one service image is running as two instances and both can fetch `jellystudy.system.notice` from Nacos.
Use `http://localhost:8082/api/system/nacos-config` to verify that the application has fetched the Nacos-managed value of `jellystudy.system.notice`.
Use `http://localhost:8085/api/growth/users/{userId}/summary` to verify that growth records are generated from RabbitMQ events.

Stop the three applications:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop-jellystudy-stack.ps1
```

Stop applications and Docker infrastructure:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop-jellystudy-stack.ps1 -StopInfra
```

Start the knowledge point application:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
java -jar .\jellystudy-knowledge-app\target\jellystudy-knowledge-app-0.0.1-SNAPSHOT.jar
```

Start the question application:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
java -jar .\jellystudy-question-app\target\jellystudy-question-app-0.0.1-SNAPSHOT.jar
```

Start the evaluation application:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
java -jar .\jellystudy-evaluation-app\target\jellystudy-evaluation-app-0.0.1-SNAPSHOT.jar
```

Start the growth application:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
java -jar .\jellystudy-growth-app\target\jellystudy-growth-app-0.0.1-SNAPSHOT.jar
```

## Trace Viewing

- Open Zipkin UI: `http://localhost:9411`
- Open Redis Insight UI: `http://localhost:5540`
- Trigger question creation or answer creation through `jellystudy-question-app`
- Query traces in Zipkin to inspect the `question-app -> evaluation-app` Dubbo call chain
- Logs now include `traceId` and `spanId` correlation fields for the knowledge, question, and evaluation applications

Start order recommendation:

1. MongoDB
2. Redis
3. `jellystudy-knowledge-app`
4. `jellystudy-question-app`
5. `jellystudy-evaluation-app`
