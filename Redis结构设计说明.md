# JellyStudy Redis 结构设计说明

## 1. 设计目标

JellyStudy 在 `jellystudy-question-app` 中引入 Redis，主要服务于三个场景：

1. 最近最受欢迎问题排行榜
2. 最近最常查看问题缓存
3. 用户最近浏览问题记录

Redis 的职责不是替代 MongoDB 的持久化，而是承担高频读、短周期聚合统计和最近行为记录，降低数据库读取压力并提升排行榜、热点查询的响应速度。

## 2. 设计原则

- MongoDB 仍然是问题、回答、评论等业务数据的最终数据源
- Redis 负责最近窗口内的热点统计与缓存
- 所有 Redis Key 都使用统一前缀 `jellystudy:question:`
- 排行场景优先用 `ZSET`
- 详情缓存优先用 `String`
- 最近历史优先用 `ZSET`
- 所有“最近”能力都带 TTL 或窗口裁剪，避免无限增长

## 3. Key 结构总览

| Key 模式 | 类型 | 作用 | TTL / 保留策略 |
| --- | --- | --- | --- |
| `jellystudy:question:detail:{questionId}` | `String` | 问题详情 JSON 缓存 | 30 分钟 |
| `jellystudy:question:popular:{yyyyMMdd}` | `ZSET` | 某一天的问题热度分桶 | 8 天 |
| `jellystudy:question:view:{yyyyMMdd}` | `ZSET` | 某一天的问题浏览量分桶 | 4 天 |
| `jellystudy:question:popular:last-activity` | `Hash` | 记录问题最近一次热度事件时间戳 | 长期保留，删题时清理 |
| `jellystudy:question:view:history:{viewerUserId}` | `ZSET` | 用户最近浏览记录 | 30 天，且最多保留 20 条 |
| `jellystudy:question:aggregate:popular:{uuid}` | `ZSET` | 临时聚合的热门榜查询结果 | 2 分钟 |
| `jellystudy:question:aggregate:most-viewed:{uuid}` | `ZSET` | 临时聚合的最近高浏览查询结果 | 2 分钟 |

## 4. 各结构详细说明

### 4.1 问题详情缓存

**Key**

```text
jellystudy:question:detail:{questionId}
```

**类型**

```text
String
```

**Value**

序列化后的 `QuestionDocument` JSON。

**用途**

- 支撑 `GET /api/questions/{id}/detail`
- 详情读取时先查 Redis
- 未命中时回源 MongoDB，再写回 Redis

**TTL**

- 30 分钟

**设计原因**

- 问题详情属于高频读、低频改
- 单题缓存最适合 `String`
- 回源后回填，可以显著降低 Mongo 详情查询频率

### 4.2 最近最受欢迎问题排行榜

**Key**

```text
jellystudy:question:popular:{yyyyMMdd}
```

示例：

```text
jellystudy:question:popular:20260519
```

**类型**

```text
ZSET
```

**Member**

- `questionId`

**Score**

- 问题在当天累计得到的热度分值

**热度定义**

当前实现使用加权事件模型：

| 事件 | 分值 |
| --- | ---: |
| 查看问题详情 | +1 |
| 点赞问题 | +8 |
| 点赞回答 | +6 |
| 点赞评论 | +3 |
| 新增回答 | +10 |
| 新增评论 | +4 |

**更新策略**

- 查看问题详情时：`ZINCRBY +1`
- 点赞问题时：`ZINCRBY +8`
- 点赞回答时：`ZINCRBY +6`
- 点赞评论时：`ZINCRBY +3`
- 新增回答时：`ZINCRBY +10`
- 新增评论时：`ZINCRBY +4`
- 取消点赞时：按对应权重做负向回退

**为什么按天分桶**

- 便于实现“最近 7 天热门”
- 避免所有历史数据落到同一个大 Key
- 可以通过 union 临时聚合，查询成本可控

**最近榜查询流程**

1. 取最近 7 天的 `popular` 分桶
2. 用 Redis `ZUNIONSTORE` 合并成临时聚合 Key
3. 对聚合 Key 执行 `ZREVRANGE WITHSCORES`
4. 按返回的 `questionId` 去 MongoDB / 缓存补全问题详情

### 4.3 最近最常查看问题

**Key**

```text
jellystudy:question:view:{yyyyMMdd}
```

示例：

```text
jellystudy:question:view:20260519
```

**类型**

```text
ZSET
```

**Member**

- `questionId`

**Score**

- 当天问题详情的累计浏览次数

**热问题定义**

- 最近 3 天内累计浏览次数最高的问题

**更新策略**

- 每次访问 `GET /api/questions/{id}/detail` 时：
  - 对当天浏览分桶执行 `ZINCRBY 1`
  - 同时刷新最近热门榜的热度值 `+1`

**查询流程**

1. 取最近 3 天的浏览分桶
2. `ZUNIONSTORE` 成临时聚合 Key
3. `ZREVRANGE WITHSCORES` 取 Top N
4. 按 `questionId` 读缓存 / Mongo 补全问题详情

### 4.4 最近活动时间索引

**Key**

```text
jellystudy:question:popular:last-activity
```

**类型**

```text
Hash
```

**Field**

- `questionId`

**Value**

- 最近一次热度事件发生时间戳，单位毫秒

**用途**

- 在排行榜返回时补充 `lastActivityAt`
- 便于在分数相近时辅助展示“最近活跃”

### 4.5 用户最近浏览记录

**Key**

```text
jellystudy:question:view:history:{viewerUserId}
```

示例：

```text
jellystudy:question:view:history:u10001
```

**类型**

```text
ZSET
```

**Member**

- `questionId`

**Score**

- 最后一次浏览该问题的时间戳，单位毫秒

**更新策略**

- 调用 `GET /api/questions/{id}/detail?viewerUserId={userId}` 时更新
- 若用户再次查看同一问题，则直接覆盖该题目的 score，使其回到顶部

**裁剪策略**

- 每个用户最多保留最近 20 条
- 记录整体 TTL 为 30 天

**用途**

- 支撑“最近浏览”
- 为后续个性化推荐、学习回顾入口提供数据基础

## 5. 缓存与数据库同步策略

## 5.1 读路径

问题详情读取流程：

1. 先查 `jellystudy:question:detail:{questionId}`
2. 命中则直接返回
3. 未命中则回源 MongoDB
4. 把 Mongo 结果回写 Redis
5. 记录浏览量与浏览历史

## 5.2 写路径

以下操作成功后会刷新问题详情缓存：

- 更新问题
- 新增回答
- 修改回答
- 删除回答
- 新增评论
- 修改评论
- 删除评论
- 点赞
- 取消点赞
- AI 评估成功写回问题后

## 5.3 删除路径

删除问题时会做两类清理：

1. 删除问题详情缓存
2. 从热门榜 / 浏览榜 / 最近活动索引中移除该问题

说明：

- 用户历史浏览记录里的旧 `questionId` 不逐个反查删除
- 查询最近浏览记录时会再次校验问题是否仍有效
- 这样可以减少删除操作对 Redis 的扫描成本

## 6. TTL 与窗口设计理由

### 6.1 详情缓存 30 分钟

- 兼顾命中率和数据新鲜度
- 由于写操作还会主动刷新，所以实际脏数据窗口更短

### 6.2 热门榜按 7 天统计

- 适合“最近受欢迎”这个实验目标
- 避免历史高热题目长期霸榜

### 6.3 浏览榜按 3 天统计

- 更强调“最近常查看”
- 对突发热点问题响应更快

### 6.4 历史浏览保留 20 条 / 30 天

- 控制单用户 Key 大小
- 足够覆盖常见回看场景

## 7. 当前实现对应的主要接口

| 接口 | Redis 作用 |
| --- | --- |
| `GET /api/questions/{id}/detail?viewerUserId={userId}` | 读详情缓存、记浏览量、记最近浏览 |
| `GET /api/questions/statistics/popular?limit=10` | 查最近 7 天热门问题 |
| `GET /api/questions/statistics/most-viewed?limit=10` | 查最近 3 天高浏览问题 |
| `GET /api/questions/history/recent?viewerUserId={userId}&limit=10` | 查用户最近浏览记录 |

## 8. 优点与取舍

### 优点

- 查询热点榜单不再依赖 Mongo 聚合
- 问题详情读取显著减轻 Mongo 压力
- 数据结构简单，适合作为课程实验展示
- 支持时间窗口化的“最近”统计

### 取舍

- 热度分值是经验权重，不是严格业务真值
- 热门榜与浏览榜是近实时，不是强一致
- 用户历史删除采用“查询时过滤”，而不是写时全量清理

## 9. 后续可扩展方向

- 对热门榜加入时间衰减函数
- 给不同课程、不同知识点分别做局部排行榜
- 把最近浏览记录扩展为“最近学习轨迹”
- 引入布隆过滤器或本地缓存，进一步减少缓存穿透
- 把排行榜查询结果定时预聚合，降低高并发下的临时 union 开销
