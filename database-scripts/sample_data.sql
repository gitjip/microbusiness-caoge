-- 微商系统示例数据脚本
USE micro_business;

-- 插入示例用户
INSERT INTO users (username, password, email) VALUES
('admin', 'admin123', 'admin@example.com'),
('customer1', 'password1', 'customer1@example.com'),
('customer2', 'password2', 'customer2@example.com'),
('customer3', 'password3', 'customer3@example.com'),
('customer4', 'password4', 'customer4@example.com');

-- 插入示例商品
INSERT INTO products (name, price, stock, description, category, image_url) VALUES
('iPhone 13', 5999.00, 100, '最新款iPhone手机，搭载A15芯片', '手机', '/images/iphone13.jpg'),
('MacBook Pro', 12999.00, 50, '高性能笔记本电脑，适合专业工作', '电脑', '/images/macbookpro.jpg'),
('AirPods Pro', 1999.00, 200, '无线降噪耳机，提供沉浸式音频体验', '耳机', '/images/airpodspro.jpg'),
('iPad Air', 4799.00, 80, '轻薄平板电脑，支持Apple Pencil', '平板', '/images/ipadair.jpg'),
('Apple Watch', 3199.00, 150, '智能手表，健康监测和通知功能', '手表', '/images/applewatch.jpg'),
('华为P50', 4999.00, 120, '华为旗舰手机，卓越的拍照性能', '手机', '/images/huaweip50.jpg'),
('小米笔记本', 6999.00, 70, '高性价比笔记本电脑，适合日常使用', '电脑', '/images/xiaomilaptop.jpg'),
('索尼耳机', 1299.00, 180, '高品质音乐耳机，出色的音质表现', '耳机', '/images/sonyheadphones.jpg'),
('三星平板', 3599.00, 90, '安卓平板电脑，大屏娱乐体验', '平板', '/images/samsungtablet.jpg'),
('华为手表', 2499.00, 130, '智能健康手表，长续航电池', '手表', '/images/huaweiwatch.jpg'),
('一加手机', 3999.00, 110, '高性能安卓手机，流畅的系统体验', '手机', '/images/oneplusphone.jpg'),
('联想笔记本', 5999.00, 60, '商务笔记本电脑，稳定可靠', '电脑', '/images/lenovolaptop.jpg'),
('Bose耳机', 2299.00, 170, '降噪耳机，出色的噪音消除能力', '耳机', '/images/boseheadphones.jpg'),
('微软平板', 4299.00, 85, '二合一平板电脑，支持Windows系统', '平板', '/images/surface.jpg'),
('小米手表', 1299.00, 140, '智能手表，丰富的健康功能', '手表', '/images/xiaomiwatch.jpg');

-- 插入示例购物车项
INSERT INTO cart_items (user_id, product_id, quantity) VALUES
(2, 1, 2),
(2, 3, 1),
(3, 2, 1),
(3, 5, 3),
(4, 6, 1),
(4, 8, 2),
(5, 10, 1),
(5, 12, 1);

-- 插入示例订单
INSERT INTO orders (user_id, total_amount, discount_amount, final_amount, status) VALUES
(2, 13997.00, 1399.70, 12597.30, 'COMPLETED'),
(3, 12797.00, 1279.70, 11517.30, 'PAID'),
(4, 4897.00, 489.70, 4407.30, 'SHIPPED'),
(5, 3798.00, 379.80, 3418.20, 'PENDING');

-- 插入示例订单项
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 1, 2, 5999.00),
(1, 3, 1, 1999.00),
(2, 2, 1, 12999.00),
(2, 5, 3, 3199.00),
(3, 6, 1, 4999.00),
(3, 8, 2, 1299.00),
(4, 10, 1, 2499.00),
(4, 12, 1, 5999.00);

-- 插入系统日志示例
INSERT INTO system_logs (level, message, user_id, ip_address) VALUES
('INFO', '用户登录成功', 2, '192.168.1.100'),
('INFO', '商品添加到购物车', 2, '192.168.1.100'),
('INFO', '订单创建成功', 2, '192.168.1.100'),
('INFO', '用户注册成功', NULL, '192.168.1.101'),
('WARN', '库存不足警告', NULL, '192.168.1.102'),
('ERROR', '数据库连接超时', NULL, '192.168.1.103');

-- 查询示例数据
SELECT '用户数量:' AS description, COUNT(*) AS count FROM users
UNION ALL
SELECT '商品数量:', COUNT(*) FROM products
UNION ALL
SELECT '订单数量:', COUNT(*) FROM orders
UNION ALL
SELECT '购物车项数量:', COUNT(*) FROM cart_items;

-- 显示用户列表
SELECT id, username, email, created_at FROM users;

-- 显示商品列表
SELECT id, name, price, stock, category FROM products ORDER BY category, name;

-- 显示订单统计
SELECT 
    status, 
    COUNT(*) AS order_count, 
    SUM(final_amount) AS total_amount 
FROM orders 
GROUP BY status;

-- 显示热门商品
SELECT 
    p.id,
    p.name,
    p.category,
    SUM(oi.quantity) AS total_sold,
    SUM(oi.quantity * oi.price) AS total_revenue
FROM order_items oi
JOIN products p ON oi.product_id = p.id
GROUP BY p.id, p.name, p.category
ORDER BY total_sold DESC
LIMIT 10;