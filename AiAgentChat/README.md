# AiAgentChat

AI Agent Chat Application - 基于 DeepSeek API 的智能对话服务

## 技术栈

- Java 17
- Spring Boot 2.7.18
- MyBatis Plus
- MySQL
- WebFlux (WebClient)
- DeepSeek API

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+
- DeepSeek API Key

### 配置

1. 复制配置文件模板：

```bash
cp src/main/resources/application.yml.example src/main/resources/application.yml
```

2. 修改 `application.yml`，配置以下环境变量或直接填入值：

| 配置项 | 说明 | 环境变量 |
|--------|------|----------|
| 数据库地址 | MySQL 连接地址 | `DB_USERNAME` |
| 数据库用户名 | MySQL 用户名 | `DB_PASSWORD` |
| 数据库密码 | MySQL 密码 | - |
| DeepSeek API Key | 从 DeepSeek 平台获取 | `DEEPSEEK_API_KEY` |

### 构建与运行

```bash
# 打包
./mvnw clean package -DskipTests

# 运行
./mvnw spring-boot:run

# 或直接运行 JAR
java -jar target/AiAgentChat-0.0.1-SNAPSHOT.jar
```

## API 接口

### 聊天接口

```
POST /api/chat
Content-Type: application/json

{
  "message": "你好，请介绍一下你自己"
}
```

### 问答接口

```
POST /api/qa
Content-Type: application/json

{
  "question": "什么是人工智能？"
}
```

### 报告生成

```
POST /api/job/report
Content-Type: application/json

{
  "jobName": "测试任务",
  "description": "生成测试报告"
}
```

## 项目结构

```
src/main/java/com/acx/ai/chat/aiagentchat/
├── common/          # 通用类
├── controller/      # 控制器层
├── entity/          # 实体类
├── mapper/          # 数据访问层
├── service/         # 业务逻辑层
└── util/            # 工具类
```

## 许可证

本项目基于 [Apache License 2.0](LICENSE) 开源。

## 作者

An_iteg
