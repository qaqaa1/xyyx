## Why

本地生活服务需要统一的用户身份、店铺展示、限时抢券与智能客服能力；缺少一体化可部署的全栈基座会拖慢迭代。本变更交付可运行的 MVP：JWT 鉴权、店铺 API、Redis 原子秒杀领券、基于 pgvector 的客服 RAG 雏形，便于后续接支付与运营后台。

## What Changes

- 新增 **Java Spring Boot** 后端，REST API `/api/**`，集成 MySQL、Redis、PostgreSQL（pgvector）。
- 新增 **React + Vite** Web 前端：登录/注册、店铺列表与详情、秒杀领券、客服对话页。
- 新增 **docker-compose** 编排开发依赖（MySQL、Redis、PG+vector），密码与密钥由环境变量注入。
- 新增 OpenSpec **能力规格**（user-auth、merchant-stores、coupon-seckill、chat-agent）与实现任务清单。

## Capabilities

### New Capabilities

- `user-auth`: 用户注册、登录、JWT 访问令牌、角色（USER/MERCHANT/ADMIN）与受保护路由。
- `merchant-stores`: 店铺创建与查询、公开列表与详情、地理位置与描述字段。
- `coupon-seckill`: 优惠券模板与秒杀库存；Redis 原子扣减；领券记录落库 MySQL。
- `chat-agent`: 多轮对话入口；知识块存 PG；向量检索 + OpenAI 生成回答（可降级）。

### Modified Capabilities

- （无）当前 `openspec/specs/` 下无既有能力。

## Impact

- 新增仓库目录 `backend/`、`frontend/`、根级 `docker-compose.yml` 与 `.env.example`。
- 运行时依赖：MySQL 8、Redis 7、PostgreSQL 16+（pgvector）、可选 OpenAI API Key。
- 无 **BREAKING** 对既有代码的变更（绿field 项目）。
