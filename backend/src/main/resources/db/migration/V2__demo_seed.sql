-- 演示账号（登录密码均为 password123；哈希由 Spring BCryptPasswordEncoder 生成，与运行时种子一致）
-- 幂等：已存在相同 email / 店铺 / 券名则跳过，可与 DataSeeder 共存

INSERT INTO users (email, password_hash, role)
SELECT 'merchant@demo.com',
       '$2a$10$ZKMrcXQU9mKwlJZyvMq8.exsdSvN9Gg17KMtoxg8ZCCC6MFsAwvJm',
       'MERCHANT'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.email = 'merchant@demo.com');

INSERT INTO users (email, password_hash, role)
SELECT 'user@demo.com',
       '$2a$10$ZKMrcXQU9mKwlJZyvMq8.exsdSvN9Gg17KMtoxg8ZCCC6MFsAwvJm',
       'USER'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.email = 'user@demo.com');

INSERT INTO stores (owner_user_id, name, description, address, latitude, longitude)
SELECT u.id,
       '示例鲜果店',
       '同城30分钟达，满减活动详见优惠券。',
       '示例市高新区科技园1号',
       30.5,
       104.0
FROM users u
WHERE u.email = 'merchant@demo.com'
  AND NOT EXISTS (SELECT 1 FROM stores s WHERE s.owner_user_id = u.id);

INSERT INTO coupon_templates (name, description, discount_cents, total_stock, remaining_stock, starts_at, ends_at)
SELECT '新人立减券',
       '全场通用，限时秒杀',
       500,
       100,
       100,
       DATE_SUB(NOW(), INTERVAL 1 DAY),
       DATE_ADD(NOW(), INTERVAL 365 DAY)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM coupon_templates c WHERE c.name = '新人立减券');
