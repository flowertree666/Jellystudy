# JellyStudy Dubbo 改造实验报告

## 1. 实验目标

本实验的目标是将 JellyStudy 项目改造成基于 Dubbo 的分布式问答系统，完成以下工作：

1. 将原有 Service 改造为 Dubbo Service。
2. 将 Controller 接口调用改为通过 Dubbo Service 完成。
3. 将系统拆分为两个独立应用：知识点应用与问答应用。
4. 引入 Nacos 作为注册中心，MongoDB 作为数据存储。

## 2. 项目代码结构说明

项目当前采用 Maven 多模块结构，核心目录如下：

```text
JellyStudy
├─ jellystudy-api
│  └─ src/main/java/com/jellystudy/mongodb/api
│     ├─ KnowledgePointDubboService.java
│     ├─ QuestionDubboService.java
│     └─ LoadTestDubboService.java
├─ jellystudy-knowledge-app
│  └─ src/main/java/com/jellystudy/mongodb/knowledge
│     ├─ JellyStudyKnowledgeApplication.java
│     ├─ controller/KnowledgePointController.java
│     └─ service/KnowledgePointDubboServiceImpl.java
├─ jellystudy-question-app
│  └─ src/main/java/com/jellystudy/mongodb/question
│     ├─ JellyStudyQuestionApplication.java
│     ├─ controller/QuestionController.java
│     ├─ controller/LoadTestController.java
│     ├─ service/QuestionDubboServiceImpl.java
│     └─ service/LoadTestDubboServiceImpl.java
├─ report-assets
│  ├─ 01-runtime-summary.png
│  └─ 02-nacos-registration.png
└─ pom.xml
```

### 2.1 各模块职责

`jellystudy-api`

- 存放 Dubbo 共享接口。
- 存放 DTO、MongoDB 文档模型等公共结构。
- 作用是为两个应用提供统一的服务契约。

`jellystudy-knowledge-app`

- 作为知识点应用。
- 提供知识点相关 REST 接口。
- 通过 `@DubboService` 暴露 `KnowledgePointDubboService`。
- 在业务中通过 `@DubboReference` 调用问答应用提供的 Dubbo 服务。

`jellystudy-question-app`

- 作为问答应用。
- 提供问题、回答、评论、压测相关 REST 接口。
- 通过 `@DubboService` 暴露 `QuestionDubboService` 和 `LoadTestDubboService`。
- 在业务中通过 `@DubboReference` 调用知识点应用提供的 Dubbo 服务。

### 2.2 关键实现说明

应用入口：

- [JellyStudyKnowledgeApplication.java](./jellystudy-knowledge-app/src/main/java/com/jellystudy/mongodb/knowledge/JellyStudyKnowledgeApplication.java)
- [JellyStudyQuestionApplication.java](./jellystudy-question-app/src/main/java/com/jellystudy/mongodb/question/JellyStudyQuestionApplication.java)

两个应用都使用 `@EnableDubbo` 开启 Dubbo 能力。

Dubbo 服务接口：

- [KnowledgePointDubboService.java](./jellystudy-api/src/main/java/com/jellystudy/mongodb/api/KnowledgePointDubboService.java)
- [QuestionDubboService.java](./jellystudy-api/src/main/java/com/jellystudy/mongodb/api/QuestionDubboService.java)
- [LoadTestDubboService.java](./jellystudy-api/src/main/java/com/jellystudy/mongodb/api/LoadTestDubboService.java)

Dubbo 服务提供者：

- [KnowledgePointDubboServiceImpl.java](./jellystudy-knowledge-app/src/main/java/com/jellystudy/mongodb/knowledge/service/KnowledgePointDubboServiceImpl.java)
- [QuestionDubboServiceImpl.java](./jellystudy-question-app/src/main/java/com/jellystudy/mongodb/question/service/QuestionDubboServiceImpl.java)
- [LoadTestDubboServiceImpl.java](./jellystudy-question-app/src/main/java/com/jellystudy/mongodb/question/service/LoadTestDubboServiceImpl.java)

Controller 通过 Dubbo 接口消费：

- [KnowledgePointController.java](./jellystudy-knowledge-app/src/main/java/com/jellystudy/mongodb/knowledge/controller/KnowledgePointController.java)
- [QuestionController.java](./jellystudy-question-app/src/main/java/com/jellystudy/mongodb/question/controller/QuestionController.java)
- [LoadTestController.java](./jellystudy-question-app/src/main/java/com/jellystudy/mongodb/question/controller/LoadTestController.java)

这三个 Controller 当前都使用 `@DubboReference(check = false)` 注入接口，已经满足“通过 Dubbo 接口消费”的要求。

## 3. 项目执行效果截图


![alt text](image.png)




## 4. 运行拓扑图

根据系统当前运行情况，项目包含两个 Web 服务器、两个 Dubbo 服务节点、一个 MongoDB 和一个 Nacos 服务。拓扑图如下：

```mermaid
graph LR
    User[用户 / 浏览器]

    subgraph KnowledgeApp[知识点应用 jellystudy-knowledge-app]
        KWeb[Web Server 8081]
        KDubbo[Dubbo Triple 50051]
    end

    subgraph QuestionApp[问答应用 jellystudy-question-app]
        QWeb[Web Server 8082]
        QDubbo[Dubbo Triple 50052]
    end

    Nacos[Nacos 2.x 注册中心 8848]
    Mongo[(MongoDB 27017)]

    User --> QWeb
    User --> KWeb

    QWeb --> QDubbo
    KWeb --> KDubbo

    QDubbo <--> KDubbo

    QDubbo --> Mongo
    KDubbo --> Mongo

    QDubbo --> Nacos
    KDubbo --> Nacos
```

### 4.1 拓扑说明

- `jellystudy-question-app` 对外提供问答相关页面与接口，端口为 `8082`。
- `jellystudy-knowledge-app` 对外提供知识点相关接口，端口为 `8081`。
- 两个应用分别通过 Dubbo Triple 暴露服务，端口为 `50052` 与 `50051`。
- Dubbo 服务通过 Nacos 注册与发现。
- 两个应用最终都访问同一个 MongoDB 数据库。

## 5. 请求时序图

这里选取一个典型请求：用户访问问答应用，请求创建问题；问答应用在处理创建问题时，需要通过 Dubbo 调用知识点应用解析知识点，之后访问 MongoDB 保存问题数据，再依次返回结果。

```mermaid
sequenceDiagram
    participant U as 用户/浏览器
    participant QW as 问答应用 Web(8082)
    participant QS as 问答 Dubbo Service(50052)
    participant KS as 知识点 Dubbo Service(50051)
    participant DB as MongoDB

    U->>QW: HTTP POST /api/questions
    QW->>QS: 通过 @DubboReference 调用 QuestionDubboService.create()
    QS->>KS: Triple 调用 KnowledgePointDubboService.resolveKnowledgePoints()
    KS->>DB: 查询/创建知识点数据
    DB-->>KS: 返回知识点结果
    KS-->>QS: 返回知识点列表
    QS->>DB: 保存 QuestionDocument
    DB-->>QS: 返回保存结果
    QS->>KS: Triple 调用 refreshQuestionCount()
    KS->>DB: 更新知识点 questionCount
    DB-->>KS: 返回更新结果
    KS-->>QS: 返回完成状态
    QS-->>QW: 返回创建后的问题对象
    QW-->>U: HTTP 200/201 JSON
```

### 5.1 时序说明

- 请求首先进入问答应用的 Web Controller。
- Controller 通过 Dubbo 接口消费问答 Dubbo 服务。
- 问答 Dubbo 服务再通过 Triple 协议调用知识点 Dubbo 服务。
- 两个服务分别访问 MongoDB 处理自己的数据。
- 处理完成后按调用链反向返回给前端。

## 6. 对三项实验要求的对应检查

### 6.1 Service 改造为 Dubbo Service

已完成。

- `KnowledgePointDubboServiceImpl` 使用 `@DubboService`
- `QuestionDubboServiceImpl` 使用 `@DubboService`
- `LoadTestDubboServiceImpl` 使用 `@DubboService`

### 6.2 Controller 改为使用 Dubbo Service

已完成。

- `KnowledgePointController` 通过 `@DubboReference` 调用 `KnowledgePointDubboService`
- `QuestionController` 通过 `@DubboReference` 调用 `QuestionDubboService`
- `LoadTestController` 通过 `@DubboReference` 调用 `LoadTestDubboService`

### 6.3 系统拆分为两个独立应用

已完成。

- `jellystudy-knowledge-app`：知识点应用
- `jellystudy-question-app`：问答应用
- `jellystudy-api`：共享接口与公共模型模块

## 7. 实验结论

本实验已经完成 JellyStudy 项目的 Dubbo 化改造与应用拆分：

- 原有核心业务服务已经改造为 Dubbo Service。
- Controller 已通过 Dubbo 接口消费服务。
- 系统被拆分为知识点应用与问答应用两个独立 Application。
- Nacos 成功承担注册中心角色，MongoDB 正常承担数据存储角色。
- 两个应用可以通过 Dubbo Triple 完成跨应用调用。

