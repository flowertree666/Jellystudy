# JellyStudy REST APIs

## Knowledge Point Application

Base URL: `http://localhost:8081`

- `POST /api/knowledge-points`
- `GET /api/knowledge-points`
- `GET /api/knowledge-points/search?keyword={keyword}`
- `GET /api/knowledge-points/{id}`
- `PUT /api/knowledge-points/{id}`
- `DELETE /api/knowledge-points/{id}`

## Question Application

Base URL: `http://localhost:8082`

- `POST /api/questions`
- `GET /api/questions?limit=100`
- `GET /api/questions/{id}`
- `GET /api/questions/{id}/detail?viewerUserId={userId}`
- `PUT /api/questions/{id}`
- `DELETE /api/questions/{id}?operatorUserId={userId}`

### Answers

- `POST /api/questions/{id}/answers`
- `PUT /api/questions/{questionId}/answers/{answerId}`
- `DELETE /api/questions/{questionId}/answers/{answerId}?operatorUserId={userId}`

### Comments

- `POST /api/questions/{id}/comments`
- `PUT /api/questions/{questionId}/comments/{commentId}`
- `DELETE /api/questions/{questionId}/comments/{commentId}?operatorUserId={userId}`

### Supports

- `POST /api/questions/{id}/supports`
- `DELETE /api/questions/{id}/supports`

### Statistics

- `GET /api/questions/statistics/count`
- `GET /api/questions/statistics/hottest`
- `GET /api/questions/statistics/popular?limit=10`
- `GET /api/questions/statistics/most-viewed?limit=10`
- `GET /api/questions/statistics/top-answers?limit=10`

### View History

- `GET /api/questions/history/recent?viewerUserId={userId}&limit=10`

### Recommendations and Knowledge Point Queries

- `GET /api/questions/recommendations`
- `GET /api/questions/knowledge-points/{knowledgePointId}`
- `GET /api/questions/knowledge-points/search?keyword={keyword}`

### AI Evaluation

- `POST /api/questions/{id}/evaluations/question`
- `GET /api/questions/{id}/evaluations/question/records?limit=10`
- `POST /api/questions/{questionId}/answers/{answerId}/evaluations`
- `GET /api/questions/{questionId}/answers/{answerId}/evaluations/records?limit=10`

### Load Test

- `POST /api/load-test/questions?count=1000000&batchSize=5000&token=JELLY_LOAD_TEST`
- `GET /api/load-test/questions/count?token=JELLY_LOAD_TEST`
- `DELETE /api/load-test/questions?token=JELLY_LOAD_TEST`

### System Config

- `GET /api/system/runtime`
- `GET /api/system/nacos-config`

## Notes

- Controllers call Dubbo services rather than local Spring service classes.
- Question creation and update resolve knowledge points through the knowledge point Dubbo service.
- Knowledge point delete and `questionCount` refresh rely on the question Dubbo service.
- AI evaluation requests are forwarded from `jellystudy-question-app` to the standalone `jellystudy-evaluation-app` Dubbo service.
- `POST /api/questions` now auto-triggers question evaluation after the question is stored.
- `POST /api/questions/{id}/answers` now auto-triggers answer evaluation after the answer is stored.
- `jellystudy-question-app`, `jellystudy-knowledge-app`, and `jellystudy-evaluation-app` now export tracing data to Zipkin at `http://localhost:9411`.
- Answer evaluation request body example: `{"scoreType":"HUNDRED_POINT"}` or `{"scoreType":"FIVE_POINT"}`
- `jellystudy-question-app` now depends on Redis at `127.0.0.1:6379`.
- `GET /api/system/nacos-config` returns the Nacos-managed config item `jellystudy.system.notice`.

## Redis Design

### 1. Recent Popular Question Leaderboard

- Definition: popularity is based on recent interaction events within the last 7 days.
- Event weights: question view `+1`, question support `+8`, answer support `+6`, comment support `+3`, new answer `+10`, new comment `+4`.
- Cache design: daily Redis `ZSET` buckets store per-question scores, and a short-lived aggregate `ZSET` is used for leaderboard reads.
- Update strategy: detail page views and write operations update the relevant score immediately.

### 2. Most Viewed Question Cache

- Definition: hottest viewed questions are the questions with the highest view counts in the last 3 days.
- Cache design: question detail JSON is cached with a 30-minute TTL, while daily view counters are stored in Redis `ZSET`.
- Update strategy: question detail requests first try Redis, fall back to MongoDB on miss, then write back to Redis.
- Sync strategy: every successful question/answer/comment/support mutation refreshes the cached question JSON; deleting a question removes the cached detail and Redis ranking entries.

### 3. Additional Redis Scenario: Recent View History

- Scenario: provide each user with a fast "recently viewed questions" list.
- Cache design: one Redis `ZSET` per user, using the latest view timestamp as the score.
- Update strategy: when `viewerUserId` is passed to the detail API, the viewed question is inserted or moved to the top.
- Retention strategy: keep the latest 20 items per user and expire the history after 30 days.
