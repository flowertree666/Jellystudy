# JellyStudy 实验报告：Docker 双实例部署与 Nacos 配置获取

## 一、系统设计

本次实验围绕两个目标展开：

1. 在 JellyStudy 中引入 Docker 打包，实现一个服务两个实例运行。
2. 在 Nacos 中实现至少一项配置参数并完成项目内获取。

JellyStudy 当前采用 Spring Boot + Dubbo + MongoDB + Redis + Nacos 的微服务结构。为了满足实验要求，本实验选取 `jellystudy-question-app` 作为“双实例运行”的目标服务，因为该服务同时包含 REST 接口、Dubbo 服务调用、Redis 访问和 MongoDB 读写，能够较完整体现多实例部署效果。

系统通过 Docker 镜像统一打包，通过 `docker-compose.yml` 一次性启动基础设施服务和业务服务。其中，`jellystudy-question-app` 使用同一份镜像启动两个独立实例，通过环境变量区分实例名称和端口。

### 1.1 系统总体结构

![JellyStudy 系统总体结构图](./report-assets/system-overview.svg)

### 1.2 Docker 双实例设计

本实验使用一个通用 Dockerfile 为不同模块构建镜像。业务服务中：

- `knowledge-app` 启动 1 个实例
- `evaluation-app` 启动 1 个实例
- `question-app` 启动 2 个实例

`question-app` 的两个实例使用同一份代码、同一份镜像、同一个 JAR 包，只通过运行参数区分：

- `question-app-1`
  - `INSTANCE_NAME=question-app-1`
  - `SERVER_PORT=8080`
  - `DUBBO_PORT=50052`
  - 宿主机映射端口 `8082`
- `question-app-2`
  - `INSTANCE_NAME=question-app-2`
  - `SERVER_PORT=8080`
  - `DUBBO_PORT=50054`
  - 宿主机映射端口 `8084`

该设计说明“一个服务两个实例运行”的含义是：同一个服务被同时启动两次，形成两个独立进程，共同提供相同功能。

### 1.3 Nacos 配置中心设计

本实验在 Nacos 中定义一项集中配置参数：

```properties
jellystudy.system.notice=JellyStudy question-app config from Nacos
```

该配置通过以下标识存储：

- `dataId`: `jellystudy-question-app.properties`
- `group`: `DEFAULT_GROUP`

`jellystudy-question-app` 内新增了 Nacos 配置读取服务和运行信息接口：

- 配置读取服务：`NacosConfigFetchService`
- 运行信息接口：`GET /api/system/runtime`

该接口返回：

- 当前实例名称
- 当前服务端口
- 当前 Dubbo 端口
- Nacos 地址
- 配置项内容
- 配置原始文本

### 1.4 设计图

#### 1.4.1 Docker 部署结构图

```text
docker compose
|
|-- mongodb
|-- redis
|-- redisinsight
|-- nacos
|-- zipkin
|-- knowledge-app
|-- evaluation-app
|-- question-app-1
|-- question-app-2
```

#### 1.4.2 Nacos 配置获取流程图

```text
在 Nacos 中发布配置
        |
        v
question-app 启动后连接 nacos:8848
        |
        v
NacosConfigFetchService 调用 ConfigService.getConfig(...)
        |
        v
解析 properties 配置
        |
        v
通过 /api/system/runtime 返回配置值
```

---

## 二、数据记录和处理（或设计效果）

### 2.1 核心代码实现

本实验涉及的主要文件如下：

- `Dockerfile`
- `docker-compose.yml`
- `jellystudy-question-app/src/main/resources/application.yml`
- `jellystudy-knowledge-app/src/main/resources/application.yml`
- `jellystudy-evaluation-app/src/main/resources/application.yml`
- `jellystudy-question-app/src/main/java/com/jellystudy/mongodb/question/config/NacosConfigProperties.java`
- `jellystudy-question-app/src/main/java/com/jellystudy/mongodb/question/service/NacosConfigFetchService.java`
- `jellystudy-question-app/src/main/java/com/jellystudy/mongodb/question/controller/SystemConfigController.java`
- `scripts/publish-nacos-config.ps1`
- `nacos-config/jellystudy-question-app.properties`

### 2.2 Docker 打包核心实现

通用 Dockerfile 如下：

```dockerfile
FROM m.daocloud.io/docker.io/library/eclipse-temurin:21-jre

ARG APP_JAR

WORKDIR /app
COPY ${APP_JAR} app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

实现特点如下：

- 使用 Java 21 运行时镜像执行 Spring Boot JAR。
- 通过 `ARG APP_JAR` 复用到不同服务模块。
- 一个 Dockerfile 同时服务于 `knowledge-app`、`question-app`、`evaluation-app`。

### 2.3 一个服务两个实例的核心编排

`docker-compose.yml` 中为 `question-app` 定义两个实例，核心结构如下：

```yaml
question-app-1:
  environment:
    INSTANCE_NAME: question-app-1
    SERVER_PORT: 8080
    DUBBO_PORT: 50052
  ports:
    - "8082:8080"
    - "50052:50052"

question-app-2:
  environment:
    INSTANCE_NAME: question-app-2
    SERVER_PORT: 8080
    DUBBO_PORT: 50054
  ports:
    - "8084:8080"
    - "50054:50054"
```

这里的数据处理方式并不是复制两套代码，而是：

- 同一个镜像启动两次
- 使用不同实例名
- 使用不同对外端口
- 两个实例都注册到 Nacos

### 2.4 Nacos 配置获取核心代码

配置文件内容如下：

```properties
jellystudy.system.notice=JellyStudy question-app config from Nacos
```

在服务中通过 Nacos API 拉取配置：

```java
String rawContent = getConfigService().getConfig(
        nacosConfigProperties.getDataId(),
        nacosConfigProperties.getGroup(),
        nacosConfigProperties.getTimeoutMs()
);
```

再解析为 `Properties`：

```java
Properties properties = new Properties();
properties.load(new StringReader(rawContent));
String notice = properties.getProperty("jellystudy.system.notice");
```

然后通过接口返回：

```java
@GetMapping("/runtime")
public RuntimeConfigResponse runtimeConfig() {
    NacosConfigFetchService.NacosConfigSnapshot snapshot = nacosConfigFetchService.fetchQuestionAppConfig();
    return new RuntimeConfigResponse(
            instanceName,
            serverPort,
            dubboPort,
            snapshot.nacosServerAddr(),
            snapshot.dataId(),
            snapshot.group(),
            snapshot.entries().get("jellystudy.system.notice"),
            snapshot.configLoaded(),
            snapshot.errorMessage(),
            snapshot.rawContent()
    );
}
```

### 2.5 数据结构实现

本实验中使用的核心数据结构包括：

- `NacosConfigProperties`
  - 保存 `dataId`、`group`、`timeoutMs`
- `Map<String, String>`
  - 保存 Nacos 配置项键值对
- `NacosConfigSnapshot`
  - 保存一次配置读取快照
  - 包含 Nacos 地址、配置内容、读取状态、错误信息
- `RuntimeConfigResponse`
  - 保存接口返回结果
  - 包含实例名、端口、配置值等运行信息

### 2.6 运行要求

运行环境要求如下：

- 操作系统：Windows
- JDK：21
- Maven：可正常执行
- Docker Desktop：已启动

运行步骤如下：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
mvn -s .mvn-mirror-settings.xml -q -DskipTests package
powershell -ExecutionPolicy Bypass -File .\scripts\publish-nacos-config.ps1
docker compose up -d --build
```

### 2.7 数据记录方式

本实验的验证数据主要来自以下几个方面：

- `docker ps` 输出容器运行状态
- `http://localhost:8082/api/system/runtime` 返回结果
- `http://localhost:8084/api/system/runtime` 返回结果
- Nacos 配置发布结果

---

## 三、实验结果与分析（或设计成效分析）

### 3.1 Docker 双实例运行结果

项目启动后，容器运行结果如下：

- `jellystudy-question-app-1`
- `jellystudy-question-app-2`
- `jellystudy-knowledge-app`
- `jellystudy-evaluation-app`
- `jellystudy-mongodb`
- `jellystudy-redis`
- `jellystudy-nacos-2x`
- `jellystudy-zipkin`

其中，两个 `question-app` 实例端口如下：

- `question-app-1`：`8082 -> 8080`
- `question-app-2`：`8084 -> 8080`

说明同一个服务已经成功以两个实例方式运行。

### 3.2 双实例验证结果

访问两个实例的运行时接口，得到如下结果：

- `http://localhost:8082/api/system/runtime`
  - `instanceName = question-app-1`
  - `dubboPort = 50052`
- `http://localhost:8084/api/system/runtime`
  - `instanceName = question-app-2`
  - `dubboPort = 50054`

这说明：

- 两个实例来自同一个服务
- 但运行身份不同
- 两个实例同时提供相同功能

因此，实验要求中的“引入 Docker 打包，实现一个服务两个实例运行”已经完成。

### 3.3 Nacos 配置获取结果

通过发布脚本将配置写入 Nacos 后，访问两个实例接口，返回结果中均包含：

```json
"noticeMessage": "JellyStudy question-app config from Nacos"
```

同时，返回内容中还能看到：

- `dataId = jellystudy-question-app.properties`
- `group = DEFAULT_GROUP`
- `configLoaded = true`

这说明：

- 配置已经成功写入 Nacos
- 两个实例都能从 Nacos 读取同一项配置
- 配置获取功能工作正常

### 3.4 成果分析

本次实验带来的成效主要体现在以下几个方面：

1. 提升了系统部署标准化程度。  
   通过 Docker 镜像和 Compose 编排，项目可以统一构建、统一启动，减少手工配置成本。

2. 验证了服务横向扩展能力。  
   通过同一服务双实例运行，证明 JellyStudy 已具备基础的多实例部署能力，为后续负载均衡和高可用设计打下基础。

3. 实现了配置集中管理。  
   将配置项放入 Nacos，而不是硬编码在本地配置文件中，提高了系统维护性和灵活性。

4. 体现了微服务架构的工程实践价值。  
   Dubbo 注册中心、Docker 编排和 Nacos 配置中心协同工作，使系统更接近真实分布式部署场景。

---

## 四、讨论、总结

### 4.1 实验总结

本次实验完成了 JellyStudy 在两个方面的工程改造：

1. 完成了 Docker 容器化打包，并成功将 `jellystudy-question-app` 以双实例方式运行。
2. 完成了 Nacos 配置参数的发布与项目内读取，实现了至少一项配置参数获取。

从结果看，系统不仅实现了实验要求的功能，而且在部署方式、服务扩展能力和配置管理方式上都得到了提升。

### 4.2 实验心得

通过本次实验，我有以下几点体会：

1. Docker 的核心价值不只是“能运行”，更重要的是统一环境、统一部署方式。
2. “一个服务两个实例”并不是复制两个项目，而是用同一个镜像启动两个独立进程。
3. Nacos 配置中心可以有效实现配置与代码分离，适合微服务场景下的统一管理。
4. 微服务实验中，运行验证非常重要，必须通过容器状态、接口输出和配置读取结果来证明功能真实生效。

### 4.3 存在的问题与后续改进

本次实验虽然完成了目标，但仍有进一步优化空间：

1. 当前是通过接口主动拉取 Nacos 配置，后续可以增加配置变更监听与动态刷新。
2. 当前双实例已成功运行，但尚未引入负载均衡入口，后续可以增加网关或 Nginx。
3. 当前主要验证了运行与配置获取，后续可以继续扩展多实例下的流量分发与容错测试。

### 4.4 结论

综上，本实验成功实现了以下目标：

- JellyStudy 完成 Docker 打包
- `jellystudy-question-app` 实现同一服务双实例运行
- Nacos 中成功配置并获取至少一项参数
- 通过实际运行结果验证功能已经生效

本次实验说明 JellyStudy 已具备进一步演进为更规范微服务部署系统的基础。
