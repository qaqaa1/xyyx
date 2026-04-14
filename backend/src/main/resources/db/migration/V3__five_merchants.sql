-- 补充演示商家 2～5（与 Java MysqlBusinessSeeder 一致；密码均为 password123）

INSERT INTO users (email, password_hash, role)
SELECT 'merchant2@demo.com',
       '$2a$10$ZKMrcXQU9mKwlJZyvMq8.exsdSvN9Gg17KMtoxg8ZCCC6MFsAwvJm',
       'MERCHANT'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.email = 'merchant2@demo.com');

INSERT INTO users (email, password_hash, role)
SELECT 'merchant3@demo.com',
       '$2a$10$ZKMrcXQU9mKwlJZyvMq8.exsdSvN9Gg17KMtoxg8ZCCC6MFsAwvJm',
       'MERCHANT'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.email = 'merchant3@demo.com');

INSERT INTO users (email, password_hash, role)
SELECT 'merchant4@demo.com',
       '$2a$10$ZKMrcXQU9mKwlJZyvMq8.exsdSvN9Gg17KMtoxg8ZCCC6MFsAwvJm',
       'MERCHANT'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.email = 'merchant4@demo.com');

INSERT INTO users (email, password_hash, role)
SELECT 'merchant5@demo.com',
       '$2a$10$ZKMrcXQU9mKwlJZyvMq8.exsdSvN9Gg17KMtoxg8ZCCC6MFsAwvJm',
       'MERCHANT'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.email = 'merchant5@demo.com');

INSERT INTO stores (owner_user_id, name, description, address, latitude, longitude)
SELECT u.id,
       '老城烧烤铺',
       '炭火现烤，夜宵档口营业至凌晨。',
       '示例市老城区步行街88号',
       30.52,
       104.05
FROM users u
WHERE u.email = 'merchant2@demo.com'
  AND NOT EXISTS (SELECT 1 FROM stores s WHERE s.owner_user_id = u.id);

INSERT INTO stores (owner_user_id, name, description, address, latitude, longitude)
SELECT u.id,
       '鲜味火锅城',
       '鸳鸯锅底，牛羊肉现切，包间可预订。',
       '示例市锦江区春熙路200号',
       30.48,
       104.08
FROM users u
WHERE u.email = 'merchant3@demo.com'
  AND NOT EXISTS (SELECT 1 FROM stores s WHERE s.owner_user_id = u.id);

INSERT INTO stores (owner_user_id, name, description, address, latitude, longitude)
SELECT u.id,
       '轻食沙拉坊',
       '低脂沙拉、全麦卷，适合健身与办公午餐。',
       '示例市高新区天府三街66号',
       30.51,
       104.07
FROM users u
WHERE u.email = 'merchant4@demo.com'
  AND NOT EXISTS (SELECT 1 FROM stores s WHERE s.owner_user_id = u.id);

INSERT INTO stores (owner_user_id, name, description, address, latitude, longitude)
SELECT u.id,
       '便民超市站',
       '日用百货、饮料零食，支持到店自提与短距配送。',
       '示例市成华区建设路120号',
       30.49,
       104.10
FROM users u
WHERE u.email = 'merchant5@demo.com'
  AND NOT EXISTS (SELECT 1 FROM stores s WHERE s.owner_user_id = u.id);

INSERT INTO coupon_templates (name, description, discount_cents, total_stock, remaining_stock, starts_at, ends_at)
SELECT '烧烤夜宵满减券',
       '烧烤类订单满80元可用',
       800,
       80,
       80,
       DATE_SUB(NOW(), INTERVAL 1 DAY),
       DATE_ADD(NOW(), INTERVAL 365 DAY)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM coupon_templates c WHERE c.name = '烧烤夜宵满减券');

INSERT INTO coupon_templates (name, description, discount_cents, total_stock, remaining_stock, starts_at, ends_at)
SELECT '火锅双人券',
       '指定套餐立减，周末可用',
       1200,
       50,
       50,
       DATE_SUB(NOW(), INTERVAL 1 DAY),
       DATE_ADD(NOW(), INTERVAL 365 DAY)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM coupon_templates c WHERE c.name = '火锅双人券');

INSERT INTO coupon_templates (name, description, discount_cents, total_stock, remaining_stock, starts_at, ends_at)
SELECT '轻食健康券',
       '沙拉与轻食满减',
       600,
       120,
       120,
       DATE_SUB(NOW(), INTERVAL 1 DAY),
       DATE_ADD(NOW(), INTERVAL 365 DAY)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM coupon_templates c WHERE c.name = '轻食健康券');

INSERT INTO coupon_templates (name, description, discount_cents, total_stock, remaining_stock, starts_at, ends_at)
SELECT '日用满减券',
       '超市日用百货满减',
       300,
       200,
       200,
       DATE_SUB(NOW(), INTERVAL 1 DAY),
       DATE_ADD(NOW(), INTERVAL 365 DAY)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM coupon_templates c WHERE c.name = '日用满减券');
