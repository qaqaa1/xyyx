# 本地生活服务平台（local-life-platform）

OpenSpec 变更：`openspec/changes/local-life-platform/`（spec-driven：proposal → specs → design → tasks）。

**栈**：Java 17+、Spring Boot 3、**Spring AI**（OpenAI 兼容网关 + **PgVector**）、MySQL（业务库）、Redis、React + Vite + TypeScript。

- **主数据源**：PostgreSQL（`spring.datasource`），供 Spring AI 向量库表 `travel_rag_vectors` 等使用。
- **MySQL**：`spring.mysql.datasource` + `MySqlJpaConfig`，仅承载用户/店铺/优惠券；Flyway 仅对 MySQL 执行迁移。

## 前置依赖

- JDK 17+
- Maven 3.9+
- Node 20+
- Docker（可选，用于本地中间件）

## 1. 启动中间件

```bash
docker compose up -d
```

复制 `.env.example` 为 `.env`，按本机填写 **MySQL / Redis / PostgreSQL** 密码（与 `docker-compose.yml` 中变量一致）。后端通过环境变量读取配置，可在启动前执行：

```powershell
# PowerShell 示例：从 .env 加载（需自行 export 或使用 IDE 运行配置）
$env:MYSQL_PASSWORD="changeme"
$env:POSTGRES_PASSWORD="changeme"
```

## 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认监听 `http://localhost:8080`，健康检查：`GET /actuator/health`。

首次启动会执行 Flyway（MySQL）；Spring AI 会在 PostgreSQL 上初始化向量表（见 `spring.ai.vectorstore.pgvector`）。若 MySQL 为空，会写入种子用户、店铺、优惠券，并向向量库写入示例文档。

## 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

开发环境访问 `http://localhost:5173`。Vite 将 `/api` 代理到 `http://localhost:8080`。

## 演示账号（种子数据）

| 角色   | 邮箱              | 密码       |
|--------|-------------------|------------|
| 商户   | merchant@demo.com | password123 |
| 用户   | user@demo.com     | password123 |

## Spring AI / 网关密钥（智能客服）

必须设置 **`SPRING_AI_OPENAI_API_KEY`**（与 `application.yml` 中 `spring.ai.openai.api-key` 对应）。未设置时调用 `/api/chat/complete` 会返回 `503`。

Chat / Embedding 模型在 `spring.ai.openai` 下配置（如 `gpt-5.4`、`text-embedding-3-small`）。若远端 PostgreSQL 需要密码，设置 **`PG_PASSWORD`**。

## 主要 API

- `POST /api/auth/register`、`POST /api/auth/login`、`GET /api/auth/me`
- `GET /api/stores`、`GET /api/stores/{id}`、`POST /api/stores`（商户/管理员）
- `GET /api/coupons/templates`、`POST /api/coupons/seckill/{templateId}/claim`
- `POST /api/chat/complete`

## 与 OpenSpec 的衔接

- 实现任务清单：`openspec/changes/local-life-platform/tasks.md`
- 若需归档变更：在仓库根目录使用 `openspec` CLI 按项目流程执行（`openspec archive` 等）
