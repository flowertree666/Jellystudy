# JellyStudy Redis 接入

## 一、实验目标

本实验在 JellyStudy 项目中引入 Redis，完成以下三类能力：

1. 构建最近最受欢迎问题排行榜
2. 构建最近最常查看问题的 Redis 缓存，降低 MongoDB 读取压力
3. 设计一个额外的 Redis 使用场景

本次实验还要求：

- 给出 Redis 结构设计说明
- 绘制关键时序图
- 展示项目运行效果截图

## 二、实验环境

### 2.1 软件环境

- 操作系统：Windows
- JDK：21
- 构建工具：Maven
- 数据库：MongoDB
- 缓存：Redis 7.2
- 注册中心：Nacos 2.4.3
- 链路追踪：Zipkin
- 微服务调用：Dubbo 3.3.1
- AI 服务：DeepSeek

### 2.2 运行方式

JellyStudy 当前采用以下运行结构：

- `mongodb`：Docker 容器
- `jellystudy-redis`：Docker 容器
- `jellystudy-nacos-2x`：Docker 容器
- `jellystudy-zipkin`：Docker 容器
- `jellystudy-knowledge-app`：Spring Boot 应用
- `jellystudy-question-app`：Spring Boot 应用
- `jellystudy-evaluation-app`：Spring Boot 应用

## 三、系统设计概述

Redis 的接入位置集中在 `jellystudy-question-app`，原因是：

- 热门榜和浏览缓存都围绕“问题”展开
- 问题详情访问链路主要经过 `question-app`
- 问题点赞、回答、评论等热度事件也都由 `question-app` 负责处理

因此，Redis 在系统中的定位是：

- 作为问题热点与浏览行为的近实时缓存层
- 作为最近行为记录层
- 与 MongoDB 形成“Mongo 持久化 + Redis 快速访问”的组合

## 四、Redis 结构设计说明

## 4.1 设计目标

Redis 的设计重点不是替代 MongoDB，而是：

- 记录最近窗口内的热点分值
- 缓存问题详情
- 保存最近浏览历史
- 为排行榜和高频读取场景提供更快响应

## 4.2 Key 设计总览

| Key 模式 | 类型 | 作用 | TTL / 保留策略 |
| --- | --- | --- | --- |
| `jellystudy:question:detail:{questionId}` | `String` | 问题详情 JSON 缓存 | 30 分钟 |
| `jellystudy:question:popular:{yyyyMMdd}` | `ZSET` | 每日热门榜分值分桶 | 8 天 |
| `jellystudy:question:view:{yyyyMMdd}` | `ZSET` | 每日浏览量分桶 | 4 天 |
| `jellystudy:question:popular:last-activity` | `Hash` | 记录问题最近热度事件时间 | 持续保留，删题清理 |
| `jellystudy:question:view:history:{viewerUserId}` | `ZSET` | 用户最近浏览记录 | 30 天，最多 20 条 |
| `jellystudy:question:aggregate:popular:{uuid}` | `ZSET` | 热门榜临时聚合结果 | 2 分钟 |
| `jellystudy:question:aggregate:most-viewed:{uuid}` | `ZSET` | 浏览榜临时聚合结果 | 2 分钟 |

## 4.3 功能一：最近最受欢迎问题排行榜

### 4.3.1 最受欢迎问题定义

最近最受欢迎问题采用“最近 7 天加权热度分值”定义，而不是只用点赞数。

当前权重设计如下：

| 事件 | 分值 |
| --- | ---: |
| 查看问题详情 | +1 |
| 点赞问题 | +8 |
| 点赞回答 | +6 |
| 点赞评论 | +3 |
| 新增回答 | +10 |
| 新增评论 | +4 |

这种设计的目的在于：

- 体现“最近活跃度”
- 避免只按单一点赞排序
- 让真实互动更容易反映到榜单中

### 4.3.2 缓存内容设计

Redis 使用按天分桶的 `ZSET`：

```text
jellystudy:question:popular:20260520
```

- `member`：`questionId`
- `score`：当天累计热度值

读取排行榜时：

1. 取最近 7 天的 `popular` 分桶
2. 使用 `ZUNIONSTORE` 聚合
3. 对聚合结果执行倒序读取
4. 再根据 `questionId` 补齐问题详情

### 4.3.3 更新策略设计

发生以下事件时会立即更新 Redis：

- 查看问题详情
- 点赞问题
- 点赞回答
- 点赞评论
- 新增回答
- 新增评论
- 取消点赞时对应回退分值

## 4.4 功能二：最近最常查看问题缓存

### 4.4.1 最热问题定义

最近最常查看问题定义为：

- 最近 3 天内，详情访问次数最高的问题

### 4.4.2 缓存内容设计

该场景由两类 Redis 数据共同支撑：

1. 问题详情缓存  
   `jellystudy:question:detail:{questionId}`

2. 浏览量统计  
   `jellystudy:question:view:{yyyyMMdd}`

其中：

- 详情缓存保存完整 `QuestionDocument` JSON
- 浏览榜 `ZSET` 保存最近访问次数

### 4.4.3 更新策略设计

当访问：

```text
GET /api/questions/{id}/detail
```

处理流程如下：

1. 先读详情缓存
2. 未命中则回源 MongoDB
3. 回写详情缓存
4. 浏览榜分桶 `ZINCRBY 1`
5. 同时给热门榜热度加 `+1`

### 4.4.4 缓存 / 数据同步策略

以下操作成功后会主动刷新问题详情缓存：

- 更新问题
- 新增回答
- 修改回答
- 删除回答
- 新增评论
- 修改评论
- 删除评论
- 点赞
- 取消点赞

删除问题时会：

- 删除详情缓存
- 删除热门榜 / 浏览榜中的相关成员

## 4.5 功能三：额外 Redis 场景设计

### 4.5.1 场景定义

设计为“用户最近浏览问题记录”。

### 4.5.2 设计原因

该场景非常适合教学问答系统：

- 方便用户回看近期浏览内容
- 后续可扩展为学习轨迹
- 数据天然适合放在 Redis 中做最近行为缓存

### 4.5.3 数据结构设计

```text
jellystudy:question:view:history:{viewerUserId}
```

类型：

```text
ZSET
```

- `member`：`questionId`
- `score`：最后一次浏览该问题的时间戳

保留策略：

- 最多 20 条
- TTL 30 天

## 五、关键时序图

## 5.1 最近最受欢迎问题排行榜更新时序图

```mermaid
sequenceDiagram
    participant U as 用户
    participant Q as question-app
    participant R as Redis
    participant M as MongoDB

    U->>Q: 查看问题 / 点赞 / 回答 / 评论
    Q->>M: 持久化问题变更
    Q->>R: ZINCRBY jellystudy:question:popular:yyyyMMdd
    Q->>R: HSET jellystudy:question:popular:last-activity
    Q-->>U: 返回最新问题数据
```

## 5.2 最近最常查看问题缓存时序图

```mermaid
sequenceDiagram
    participant U as 用户
    participant Q as question-app
    participant R as Redis
    participant M as MongoDB

    U->>Q: GET /api/questions/{id}/detail
    Q->>R: GET detail cache
    alt 缓存命中
        R-->>Q: 返回问题详情 JSON
    else 缓存未命中
        Q->>M: 查询问题详情
        M-->>Q: 返回问题详情
        Q->>R: SET detail cache
    end
    Q->>R: ZINCRBY jellystudy:question:view:yyyyMMdd
    Q->>R: ZINCRBY jellystudy:question:popular:yyyyMMdd 1
    Q-->>U: 返回问题详情
```

## 5.3 用户最近浏览记录时序图

```mermaid
sequenceDiagram
    participant U as 用户
    participant Q as question-app
    participant R as Redis

    U->>Q: GET /api/questions/{id}/detail?viewerUserId=u1
    Q->>R: ZADD jellystudy:question:view:history:u1
    Q->>R: ZREMRANGEBYRANK 裁剪旧记录
    Q->>R: EXPIRE 30天
    Q-->>U: 返回问题详情
```

## 六、项目执行效果

![alt text](image-1.png)

![alt text](image-2.png)
# 热门榜：
![alt text](image-3.png)

# 最近常看：
![alt text](image-4.png)

# 最近浏览：
![alt text](image-5.png)

## 七、实验结果分析

### 7.1 成果总结

本次实验完成了以下成果：

1. 在 JellyStudy 中接入 Redis
2. 完成热门问题排行榜机制设计与实现
3. 完成最近最常查看问题缓存设计与实现
4. 完成用户最近浏览记录设计与实现
5. 保持 MongoDB 作为主数据源，Redis 作为热点缓存层
6. 在 Docker Desktop 中成功部署独立 Redis 容器

### 7.2 方案优势

- 结构清晰：MongoDB 负责持久化，Redis 负责热点
- 易于扩展：可继续扩展课程榜单、知识点榜单
- 易于观察：Redis 以独立容器运行，可在 Docker Desktop 直接查看
- 易于实验展示：有明确的 key 结构、时序图和运行截图

### 7.3 不足与改进空间

- 当前热门榜主要依赖经验权重，后续可以加入时间衰减函数
- 目前前端尚未专门新增 Redis 榜单展示区，可继续扩展 UI
- 可以进一步增加 Redis Insight 作为图形化观察工具

## 八、结论

本次实验成功在 JellyStudy 中引入 Redis，并完成了：

- 最近最受欢迎问题排行榜
- 最近最常查看问题缓存
- 用户最近浏览记录

同时，Redis 以独立 Docker 容器运行，既符合实际工程部署习惯，也方便在 Docker Desktop 中观察和验证，满足了实验目标与报告要求。
