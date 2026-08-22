-- =============================================================
-- Mini Mall 初始数据脚本（data.sql）
-- 仅初始化分类与商品；管理员账号由应用启动时自动创建
-- =============================================================

-- 使用 MERGE INTO（H2 幂等写入）：文件库重启重复执行也不会产生重复数据
MERGE INTO categories (id, name, sort, status, created_at) KEY(id) VALUES
    (1, '手机数码', 1, TRUE, CURRENT_TIMESTAMP),
    (2, '电脑办公', 2, TRUE, CURRENT_TIMESTAMP),
    (3, '家用电器', 3, TRUE, CURRENT_TIMESTAMP),
    (4, '服饰鞋包', 4, TRUE, CURRENT_TIMESTAMP),
    (5, '食品生鲜', 5, TRUE, CURRENT_TIMESTAMP),
    (6, '美妆个护', 6, TRUE, CURRENT_TIMESTAMP);

MERGE INTO products (id, category_id, name, description, price, stock, image, status, created_at, updated_at) KEY(id) VALUES
    (1, 1, '无线蓝牙耳机 Pro', '主动降噪，30 小时续航，支持快充与双设备连接。', 199.00, 120, '/images/products/product-1.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 1, '智能手表 S8', '1.9 英寸高清屏，血氧心率监测，14 天超长续航。', 1299.00, 50, '/images/products/product-2.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 2, '机械键盘 87 键', 'Gasket 结构，全键热插拔，三模连接，办公游戏两相宜。', 329.00, 80, '/images/products/product-3.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (4, 2, '便携显示器 15.6 英寸', '2.5K 高刷屏，Type-C 一线连，出差办公神器。', 899.00, 30, '/images/products/product-4.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (5, 3, '空气炸锅 5L', '360° 热风循环，少油低脂，一键预设多种食谱。', 399.00, 60, '/images/products/product-5.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (6, 3, '电热水壶 1.7L', '316 不锈钢内胆，双层防烫，快速沸腾自动断电。', 129.00, 100, '/images/products/product-6.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (7, 4, '纯棉圆领 T 恤', '新疆长绒棉，透气亲肤，多色可选，四季百搭。', 79.00, 200, '/images/products/product-7.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (8, 4, '轻便运动跑鞋', '缓震回弹，透气网面，日常慢跑与通勤皆宜。', 259.00, 90, '/images/products/product-8.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (9, 5, '云南高山咖啡豆 500g', '中度烘焙，坚果与焦糖风味，现磨现冲更香醇。', 88.00, 150, '/images/products/product-9.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (10, 5, '每日坚果混合装 30 袋', '六种坚果科学配比，独立小包装，锁鲜更便携。', 69.00, 5, '/images/products/product-10.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (11, 6, '氨基酸洁面乳', '温和清洁不紧绷，敏感肌适用，泡沫绵密细腻。', 59.00, 180, '/images/products/product-11.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (12, 6, '保湿修护面膜 20 片', '玻尿酸精华深层补水，舒缓修护，熬夜急救必备。', 99.00, 130, '/images/products/product-12.png', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
