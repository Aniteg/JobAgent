# AiJobReport

AI 简历报告服务 - 基于 Spring Boot 的 AI 生成职位报告管理系统

## 项目简介

AiJobReport 是一个轻量级的 Spring Boot 应用，用于管理和查询 AI 生成的职位报告。该项目采用 MyBatis Plus 作为 ORM 框架，提供简洁的 RESTful API 接口。

## 技术栈

- **Java 17**
- **Spring Boot 2.7.18**
- **MyBatis Plus 3.5.15**
- **MySQL**
- **Lombok**

## 项目结构

```
AiJobReport/
├── src/
│   ├── main/
│   │   ├── java/com/acx/ai/chat/aijobreport/
│   │   │   ├── common/          # 通用响应类
│   │   │   ├── config/          # 配置类
│   │   │   ├── controller/      # 控制器层
│   │   │   ├── entity/          # 实体类
│   │   │   ├── mapper/          # 数据访问层
│   │   │   └── service/         # 服务层
│   │   └── resources/
│   │       └── application.yml  # 配置文件
│   └── test/                    # 测试目录
├── pom.xml
└── README.md
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+

### 安装步骤

1. **克隆项目**

```bash
git clone https://github.com/An_itgeg/AiJobReport.git
cd AiJobReport
```

2. **创建数据库**

```sql
CREATE DATABASE aijob DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **创建数据表**

执行 `src/main/resources/schema.sql` 中的建表脚本：

```sql
CREATE TABLE `ai_resume_report` (
  `id` int NOT NULL AUTO_INCREMENT,
  `rpid` varchar(64) DEFAULT NULL COMMENT '报告唯一标识',
  `report` text COMMENT '报告内容',
  `create_time` varchar(50) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_rpid` (`rpid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

4. **配置数据库连接**

复制配置模板并修改：

```bash
cp src/main/resources/application-example.yml src/main/resources/application.yml
```

编辑 `application.yml`，填入你的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/aijob?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
    username: your-username
    password: your-password
```

5. **运行项目**

```bash
mvn spring-boot:run
```

或者打包后运行：

```bash
mvn clean package
java -jar target/AiJobReport-0.0.1-SNAPSHOT.jar
```

服务将在 `http://localhost:8086` 启动。

## API 接口

### 获取报告

**POST** `/report/boss`

**请求参数：**

| 参数名 | 类型   | 必填 | 说明         |
|--------|--------|------|--------------|
| rpid   | String | 是   | 报告唯一标识 |

**响应示例：**

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "id": 0,
    "rpid": "xxx",
    "report": "报告内容...",
    "createTime": "2024-01-01 12:00:00"
  }
}
```

## 配置说明

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| server.port | 服务端口 | 8086 |
| spring.datasource.url | 数据库连接地址 | - |
| spring.datasource.username | 数据库用户名 | - |
| spring.datasource.password | 数据库密码 | - |

## 开发指南

### 代码规范

- 遵循 Java 命名规范
- 使用 Lombok 简化代码
- Controller 负责请求处理，Service 负责业务逻辑

### 扩展开发

1. 新增实体类在 `entity` 包下
2. 创建对应的 Mapper 接口
3. 实现 Service 层
4. 添加 Controller 接口

## 注意事项

1. **数据库配置**：请确保数据库连接信息正确，生产环境建议使用环境变量或配置中心管理敏感信息
2. **端口冲突**：如遇端口冲突，请修改 `application.yml` 中的 `server.port`
3. **CORS 配置**：项目已配置允许跨域，生产环境请根据实际需求调整
4. **日志级别**：MyBatis SQL 日志默认开启，生产环境建议关闭

## 许可证

本项目采用 [MIT License](LICENSE) 开源协议。

## 作者

An_itgeg

## 贡献

欢迎提交 Issue 和 Pull Request！

## 更新日志

### v0.0.1-SNAPSHOT
- 初始版本
- 实现基本的报告查询功能