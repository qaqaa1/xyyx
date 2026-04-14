## 1. OpenSpec 工件

- [x] 1.1 确认 `proposal.md`、`design.md`、各 `specs/**/spec.md` 与 `tasks.md` 完整

## 2. 后端骨架与配置

- [x] 2.1 创建 `backend/` Maven 工程、Spring Boot 入口、`application.yml`（占位符环境变量）
- [x] 2.2 配置 MySQL JPA + Flyway、Redis、`docker-compose.yml` 与 `.env.example`

## 3. 用户认证

- [x] 3.1 实现 User 实体、注册/登录、BCrypt、JWT 过滤器与 `SecurityFilterChain`

## 4. 店铺模块

- [x] 4.1 Store 实体与 CRUD、公开列表/详情、商户创建店铺接口

## 5. 优惠券秒杀

- [x] 5.1 CouponTemplate、UserCoupon、Redis 原子扣减与领券落库、幂等（同用户同券）

## 6. 智能客服与向量库

- [x] 6.1 PostgreSQL 数据源、`vector` 扩展、`knowledge_chunk`、OpenAI 嵌入与对话客户端、聊天 API

## 7. Web 前端

- [x] 7.1 Vite React TS 工程、路由、登录态、店铺/优惠券/客服页面与 API 联调

## 8. 收尾

- [x] 8.1 根 `README.md`（启动步骤）、演示账号种子数据、核对 `tasks.md` 勾选
