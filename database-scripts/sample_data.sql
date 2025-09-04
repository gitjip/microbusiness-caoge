-- 微商系统示例数据脚本
USE micro_business;

-- 清空现有数据（如果需要重新插入）
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE order_items;
TRUNCATE TABLE orders;
TRUNCATE TABLE cart_items;
TRUNCATE TABLE system_logs;
TRUNCATE TABLE users;
TRUNCATE TABLE products;
SET FOREIGN_KEY_CHECKS = 1;

-- 插入示例用户（使用BCrypt加密密码）
INSERT INTO users (
    username, password, email, full_name, phone, address, 
    gender, birth_date, status, role, email_verified, phone_verified
) VALUES 
-- 管理员账户
(
    'admin', 
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFBdUr7kKN5R1YLQRW5XqVe', -- BCrypt加密的'admin123'
    'admin@microbusiness.com', 
    '系统管理员', 
    '13800138000', 
    '北京市朝阳区科技园区管理员大厦1号楼',
    'MALE',
    '1985-01-01',
    'ACTIVE',
    'ADMIN',
    TRUE,
    TRUE
),
-- 经理账户
(
    'manager1', 
    '$2a$10$rQ7r6mOUmEq8kQNZHqJ/LOxXqS4HvyWgJ6FqHvJ5/2QJfV8B3JZ8e', -- BCrypt加密的'manager123'
    'manager1@microbusiness.com', 
    '李经理', 
    '13800138001', 
    '上海市浦东新区陆家嘴金融中心88号',
    'MALE',
    '1988-03-15',
    'ACTIVE',
    'MANAGER',
    TRUE,
    TRUE
),
-- 普通用户
(
    'zhangsan', 
    '$2a$10$rQ7r6mOUmEq8kQNZHqJ/LOxXqS4HvyWgJ6FqHvJ5/2QJfV8B3JZ8e', -- BCrypt加密的'password123'
    'zhangsan@example.com', 
    '张三', 
    '13811111111', 
    '上海市浦东新区张江高科技园区888号',
    'MALE',
    '1995-03-15',
    'ACTIVE',
    'USER',
    TRUE,
    TRUE
),
(
    'lisi', 
    '$2a$10$rQ7r6mOUmEq8kQNZHqJ/LOxXqS4HvyWgJ6FqHvJ5/2QJfV8B3JZ8e', -- BCrypt加密的'password123'
    'lisi@example.com', 
    '李四', 
    '13822222222', 
    '广州市天河区珠江新城CBD中心区168号',
    'FEMALE',
    '1992-07-20',
    'ACTIVE',
    'USER',
    TRUE,
    FALSE
),
(
    'wangwu', 
    '$2a$10$rQ7r6mOUmEq8kQNZHqJ/LOxXqS4HvyWgJ6FqHvJ5/2QJfV8B3JZ8e', -- BCrypt加密的'password123'
    'wangwu@example.com', 
    '王五', 
    '13833333333', 
    '深圳市南山区科技园南区科苑路168号',
    'MALE',
    '1988-11-10',
    'ACTIVE',
    'USER',
    FALSE,
    TRUE
),
(
    'zhaoliu', 
    '$2a$10$rQ7r6mOUmEq8kQNZHqJ/LOxXqS4HvyWgJ6FqHvJ5/2QJfV8B3JZ8e', -- BCrypt加密的'password123'
    'zhaoliu@example.com', 
    '赵六', 
    '13844444444', 
    '杭州市西湖区文三路508号天苑大厦',
    'FEMALE',
    '1993-05-08',
    'ACTIVE',
    'USER',
    TRUE,
    TRUE
),
(
    'customer_vip', 
    '$2a$10$rQ7r6mOUmEq8kQNZHqJ/LOxXqS4HvyWgJ6FqHvJ5/2QJfV8B3JZ8e', -- BCrypt加密的'vip123'
    'vip@example.com', 
    'VIP客户', 
    '13877777777', 
    '西安市雁塔区高新技术产业开发区科技路168号',
    'FEMALE',
    '1987-02-14',
    'ACTIVE',
    'USER',
    TRUE,
    TRUE
);

-- 更新用户登录信息
UPDATE users SET 
    last_login_at = DATE_SUB(NOW(), INTERVAL 1 DAY),
    last_login_ip = '192.168.1.100',
    login_count = 15
WHERE username = 'zhangsan';

UPDATE users SET 
    last_login_at = DATE_SUB(NOW(), INTERVAL 3 HOUR),
    last_login_ip = '192.168.1.101',
    login_count = 8
WHERE username = 'lisi';

UPDATE users SET 
    last_login_at = DATE_SUB(NOW(), INTERVAL 1 WEEK),
    last_login_ip = '192.168.1.102',
    login_count = 25
WHERE username = 'admin';

-- 插入示例商品
INSERT INTO products (name, price, stock, description, category, image_url) VALUES
('iPhone 15 Pro', 7999.00, 100, '最新款iPhone手机，搭载A17 Pro芯片，支持USB-C接口', '手机', '/images/iphone15pro.jpg'),
('MacBook Pro M3', 15999.00, 50, '配备M3芯片的高性能笔记本电脑，适合专业工作', '电脑', '/images/macbookpro_m3.jpg'),
('AirPods Pro 2', 2299.00, 200, '第二代无线降噪耳机，提供沉浸式音频体验', '耳机', '/images/airpodspro2.jpg'),
('iPad Air 5', 4799.00, 80, '轻薄平板电脑，支持Apple Pencil第二代', '平板', '/images/ipadair5.jpg'),
('Apple Watch Ultra', 6299.00, 150, '极限运动智能手表，钛金属表壳，超长续航', '手表', '/images/applewatch_ultra.jpg'),
('华为Mate 60 Pro', 6999.00, 120, '华为回归旗舰手机，卓越的拍照性能和5G连接', '手机', '/images/huawei_mate60pro.jpg'),
('小米笔记本Pro 15', 7999.00, 70, '高性价比专业笔记本电脑，2.5K高刷屏', '电脑', '/images/xiaomi_laptop_pro15.jpg'),
('索尼WH-1000XM5', 2699.00, 180, '业界领先的降噪耳机，30小时续航', '耳机', '/images/sony_wh1000xm5.jpg'),
('三星Galaxy Tab S9', 5599.00, 90, '安卓旗舰平板电脑，120Hz AMOLED屏幕', '平板', '/images/samsung_tabs9.jpg'),
('华为Watch GT 4', 1999.00, 130, '智能健康手表，14天超长续航', '手表', '/images/huawei_watchgt4.jpg'),
('一加12', 4299.00, 110, '高性能安卓旗舰手机，哈苏影像系统', '手机', '/images/oneplus12.jpg'),
('联想ThinkPad X1', 12999.00, 60, '商务旗舰笔记本电脑，军工级品质', '电脑', '/images/thinkpad_x1.jpg'),
('Bose QuietComfort 45', 2899.00, 170, '主动降噪耳机，24小时续航', '耳机', '/images/bose_qc45.jpg'),
('微软Surface Pro 9', 7999.00, 85, '二合一平板电脑，支持触控笔和键盘', '平板', '/images/surface_pro9.jpg'),
('小米Watch S2', 1599.00, 140, '智能健康手表，GPS定位和血氧监测', '手表', '/images/xiaomi_watchs2.jpg'),
('OPPO Find X6 Pro', 5999.00, 95, 'OPPO旗舰手机，哈苏人像摄影系统', '手机', '/images/oppo_findx6pro.jpg'),
('戴尔XPS 13', 9999.00, 40, '超轻薄笔记本电脑，4K触控屏', '电脑', '/images/dell_xps13.jpg'),
('森海塞尔Momentum 4', 3299.00, 120, '高端无线耳机，60小时续航', '耳机', '/images/sennheiser_momentum4.jpg'),
('联想小新Pad Pro', 2999.00, 110, '高性价比平板电脑，2.5K护眼屏', '平板', '/images/lenovo_padpro.jpg'),
('荣耀MagicWatch 2', 1299.00, 160, '智能运动手表，14天续航', '手表', '/images/honor_magicwatch2.jpg');

-- 插入示例购物车项
INSERT INTO cart_items (user_id, product_id, quantity) VALUES
(3, 1, 1),  -- zhangsan的购物车：iPhone 15 Pro
(3, 3, 2),  -- zhangsan的购物车：AirPods Pro 2
(4, 2, 1),  -- lisi的购物车：MacBook Pro M3
(4, 5, 1),  -- lisi的购物车：Apple Watch Ultra
(5, 6, 1),  -- wangwu的购物车：华为Mate 60 Pro
(5, 8, 1),  -- wangwu的购物车：索尼耳机
(6, 10, 2), -- zhaoliu的购物车：华为手表
(7, 12, 1), -- customer_vip的购物车：ThinkPad X1
(7, 14, 1); -- customer_vip的购物车：Surface Pro 9

-- 插入示例订单
INSERT INTO orders (user_id, total_amount, discount_amount, final_amount, status, shipping_address, payment_method) VALUES
(3, 12597.00, 1259.70, 11337.30, 'COMPLETED', '上海市浦东新区张江高科技园区888号', '支付宝'),
(4, 22298.00, 2229.80, 20068.20, 'SHIPPED', '广州市天河区珠江新城CBD中心区168号', '微信支付'),
(5, 9698.00, 969.80, 8728.20, 'PAID', '深圳市南山区科技园南区科苑路168号', '信用卡'),
(6, 3998.00, 399.80, 3598.20, 'PENDING', '杭州市西湖区文三路508号天苑大厦', '支付宝'),
(7, 20998.00, 2099.80, 18898.20, 'COMPLETED', '西安市雁塔区高新技术产业开发区科技路168号', '银行转账');

-- 插入示例订单项（包含商品名称快照和总价）
INSERT INTO order_items (order_id, product_id, product_name, quantity, price, total_price) VALUES
-- 订单1的商品
(1, 1, 'iPhone 15 Pro', 1, 7999.00, 7999.00),
(1, 3, 'AirPods Pro 2', 2, 2299.00, 4598.00),
-- 订单2的商品
(2, 2, 'MacBook Pro M3', 1, 15999.00, 15999.00),
(2, 5, 'Apple Watch Ultra', 1, 6299.00, 6299.00),
-- 订单3的商品
(3, 6, '华为Mate 60 Pro', 1, 6999.00, 6999.00),
(3, 8, '索尼WH-1000XM5', 1, 2699.00, 2699.00),
-- 订单4的商品
(4, 10, '华为Watch GT 4', 2, 1999.00, 3998.00),
-- 订单5的商品
(5, 12, '联想ThinkPad X1', 1, 12999.00, 12999.00),
(5, 14, '微软Surface Pro 9', 1, 7999.00, 7999.00);

-- 插入系统日志示例
INSERT INTO system_logs (level, message, user_id, ip_address, user_agent, request_path, response_time) VALUES
('INFO', '用户登录成功', 3, '192.168.1.100', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)', '/api/auth/login', 245),
('INFO', '商品添加到购物车', 3, '192.168.1.100', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)', '/api/cart/add', 120),
('INFO', '订单创建成功', 3, '192.168.1.100', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)', '/api/orders/create', 890),
('INFO', '用户注册成功', 7, '192.168.1.101', 'Mozilla/5.0 (iPhone; CPU iPhone OS 17_0)', '/api/auth/register', 567),
('WARN', '商品库存不足警告', NULL, '192.168.1.102', 'System', '/api/products/stock-check', 45),
('ERROR', '支付接口调用失败', 4, '192.168.1.103', 'Mozilla/5.0 (Android 14)', '/api/payment/process', 5000),
('INFO', '管理员登录', 1, '192.168.1.200', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)', '/admin/login', 156),
('INFO', '商品信息更新', 1, '192.168.1.200', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)', '/admin/products/update', 234);

-- 数据统计查询
SELECT '=== 数据统计 ===' AS info;

SELECT '用户数量' AS description, COUNT(*) AS count FROM users
UNION ALL
SELECT '商品数量', COUNT(*) FROM products
UNION ALL
SELECT '订单数量', COUNT(*) FROM orders
UNION ALL
SELECT '购物车项数量', COUNT(*) FROM cart_items
UNION ALL
SELECT '系统日志数量', COUNT(*) FROM system_logs;

-- 显示用户列表
SELECT '=== 用户列表 ===' AS info;
SELECT 
    id, username, full_name, email, phone, 
    role, status, login_count, created_at 
FROM users 
ORDER BY role, created_at;

-- 显示商品列表
SELECT '=== 商品列表 ===' AS info;
SELECT 
    id, name, price, stock, category 
FROM products 
ORDER BY category, name;

-- 显示订单统计
SELECT '=== 订单统计 ===' AS info;
SELECT 
    status, 
    COUNT(*) AS order_count, 
    ROUND(SUM(final_amount), 2) AS total_amount,
    ROUND(AVG(final_amount), 2) AS avg_amount
FROM orders 
GROUP BY status
ORDER BY 
    CASE status 
        WHEN 'PENDING' THEN 1
        WHEN 'PAID' THEN 2
        WHEN 'SHIPPED' THEN 3
        WHEN 'COMPLETED' THEN 4
        WHEN 'CANCELLED' THEN 5
    END;

-- 显示热门商品
SELECT '=== 热门商品TOP10 ===' AS info;
SELECT 
    p.id,
    p.name,
    p.category,
    p.price,
    COALESCE(SUM(oi.quantity), 0) AS total_sold,
    COALESCE(SUM(oi.total_price), 0) AS total_revenue
FROM products p
LEFT JOIN order_items oi ON p.id = oi.product_id
GROUP BY p.id, p.name, p.category, p.price
ORDER BY total_sold DESC, total_revenue DESC
LIMIT 10;

-- 显示用户购买统计
SELECT '=== 用户购买统计 ===' AS info;
SELECT 
    u.username,
    u.full_name,
    COUNT(o.id) AS order_count,
    COALESCE(SUM(o.final_amount), 0) AS total_spent,
    COALESCE(AVG(o.final_amount), 0) AS avg_order_amount
FROM users u
LEFT JOIN orders o ON u.id = o.user_id
WHERE u.role = 'USER'
GROUP BY u.id, u.username, u.full_name
ORDER BY total_spent DESC;