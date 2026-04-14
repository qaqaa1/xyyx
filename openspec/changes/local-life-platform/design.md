## Context

变更在单仓内交付单体后端与 SPA 前端；数据按读写特征拆分：事务型数据在 MySQL，热点秒杀在 Redis，语义检索在 PostgreSQL + pgvector。密钥与密码由部署环境提供，不落库。

## Goals / Non-Goals

**Goals:**

- 可本地 `docker compose up` + 启动后端/前端完成联调。
- 鉴权、店铺、秒杀、客服主路径可测；接口契约清晰便于扩展。
- 向量扩展与表结构可通过迁移或启动脚本初始化。

**Non-Goals:**

- 支付、退款、物流、小程序、完整运营后台。
- 生产级 WAF、多活、全链路压测报告。

## Decisions

1. **后端框架**：Spring Boot 3.x + Spring Security 6 + JJWT，无会话状态，JWT 放 `Authorization: Bearer`。
2. **主从数据**：JPA + Flyway 仅针对 MySQL；PostgreSQL 使用独立 `DataSource` + `JdbcTemplate`，避免混合在一个持久化单元。
3. **秒杀**：Redis `DECR` 做原子扣减；扣减成功后同步写入 Kafka 主题 `seckill.claim`（`acks=all`），消费者异步写入 `user_coupon` 并更新 `coupon_templates.remaining_stock`；Redis 预热与库存 key 仍由 `RedisCouponWarmup` 与 `ensureRedis` 维护。Redis `seckill:dedup:{userId}:{templateId}` 防异步窗口内重复提交。
4. **RAG**：知识块存 PostgreSQL + pgvector（Spring AI `PgVectorStore`，表名见 `spring.ai.vectorstore.pgvector.table-name`）。文档主键列为 `uuid`；Spring AI 的 `VectorStore.delete(List<String>)` 会对每个 id 执行 `UUID.fromString`，**不得**传入非 UUID 字符串（例如 `xyyx-seed-s01-a`）。演示种子使用 `UUID.nameUUIDFromBytes(固定 key)` 生成稳定 UUID；清理旧行时优先用 `JdbcTemplate` 执行 `DELETE ... WHERE id = CAST(? AS uuid)`，避免依赖 `VectorStore.delete` 的解析行为。检索用相似度搜索；无有效 API Key/额度时 Embedding 失败应记录告警且业务库仍可写入。
5. **前端**：Vite + React + TS，Token 存 `localStorage`，axios 拦截器附加 Bearer。
6. **读缓存与限流**：券模板列表、店铺列表使用 Caffeine（L1）+ Redis JSON（L2）二级缓存；秒杀异步落库后淘汰券列表缓存，新建店铺后淘汰店铺列表缓存。热点接口使用 Redis ZSET 滑动窗口限流（AOP + 注解），按登录用户 ID 或 IP 区分。

## Risks / Trade-offs

- [Risk] OpenAI 不可用 → [Mitigation] 配置缺失时明确错误信息，文档说明降级行为。
- [Risk] Redis 与 MySQL 库存短暂不一致 → [Mitigation] 活动创建时同步初始库存到 Redis；定时或管理接口可对账（后续迭代）。
- [Risk] 双数据源增加运维复杂度 → [Mitigation] 开发环境 compose 一键起；配置分前缀清晰。

## Migration Plan

1. 启动依赖容器 → 2. 配置环境变量 → 3. 运行后端 Flyway → 4. PG 扩展与表由应用启动脚本执行 → 5. 启动前端。

## Open Questions

- 生产环境是否合并为单一数据库（仅 PG）需产品决策；当前按需求保留 MySQL + PG。
