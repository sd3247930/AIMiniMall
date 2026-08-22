package com.minimall.service;

import com.minimall.entity.Category;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import com.minimall.repository.CategoryRepository;
import com.minimall.repository.ProductRepository;
import com.minimall.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 启动数据初始化：
 * 1. 首次启动自动创建管理员账号（admin / admin123）
 * 2. 数据库为空时写入示例分类与商品（MySQL 环境兜底）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${minimall.admin.username:admin}")
    private String adminUsername;

    @Value("${minimall.admin.password:admin123}")
    private String adminPassword;

    @Value("${minimall.demo.username:demo}")
    private String demoUsername;

    @Value("${minimall.demo.password:demo123}")
    private String demoPassword;

    @Override
    @Transactional
    public void run(String... args) {
        initAdmin();
        initDemoUser();
        initSampleData();
    }

    /** 创建初始管理员账号 */
    private void initAdmin() {
        if (userRepository.count() > 0) {
            return;
        }
        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setNickname("超级管理员");
        admin.setRole("ADMIN");
        userRepository.save(admin);
        log.info("已创建管理员账号：{} / {}", adminUsername, adminPassword);
    }

    /** 创建普通用户测试账号（幂等：已存在则跳过） */
    private void initDemoUser() {
        if (userRepository.existsByUsername(demoUsername)) {
            return;
        }
        User demo = new User();
        demo.setUsername(demoUsername);
        demo.setPassword(passwordEncoder.encode(demoPassword));
        demo.setNickname("普通用户");
        demo.setRole("USER");
        userRepository.save(demo);
        log.info("已创建普通用户测试账号：{} / {}", demoUsername, demoPassword);
    }

    /** 分类与商品为空时写入示例数据（与 data.sql 保持一致） */
    private void initSampleData() {
        if (categoryRepository.count() > 0) {
            return;
        }
        Category[] categories = {
                category("手机数码", 1),
                category("电脑办公", 2),
                category("家用电器", 3),
                category("服饰鞋包", 4),
                category("食品生鲜", 5),
                category("美妆个护", 6)
        };
        categoryRepository.saveAll(List.of(categories));

        product(categories[0], "无线蓝牙耳机 Pro", "主动降噪，30 小时续航，支持快充与双设备连接。", "199.00", 120, "/images/products/product-1.png");
        product(categories[0], "智能手表 S8", "1.9 英寸高清屏，血氧心率监测，14 天超长续航。", "1299.00", 50, "/images/products/product-2.png");
        product(categories[1], "机械键盘 87 键", "Gasket 结构，全键热插拔，三模连接，办公游戏两相宜。", "329.00", 80, "/images/products/product-3.png");
        product(categories[1], "便携显示器 15.6 英寸", "2.5K 高刷屏，Type-C 一线连，出差办公神器。", "899.00", 30, "/images/products/product-4.png");
        product(categories[2], "空气炸锅 5L", "360° 热风循环，少油低脂，一键预设多种食谱。", "399.00", 60, "/images/products/product-5.png");
        product(categories[2], "电热水壶 1.7L", "316 不锈钢内胆，双层防烫，快速沸腾自动断电。", "129.00", 100, "/images/products/product-6.png");
        product(categories[3], "纯棉圆领 T 恤", "新疆长绒棉，透气亲肤，多色可选，四季百搭。", "79.00", 200, "/images/products/product-7.png");
        product(categories[3], "轻便运动跑鞋", "缓震回弹，透气网面，日常慢跑与通勤皆宜。", "259.00", 90, "/images/products/product-8.png");
        product(categories[4], "云南高山咖啡豆 500g", "中度烘焙，坚果与焦糖风味，现磨现冲更香醇。", "88.00", 150, "/images/products/product-9.png");
        product(categories[4], "每日坚果混合装 30 袋", "六种坚果科学配比，独立小包装，锁鲜更便携。", "69.00", 5, "/images/products/product-10.png");
        product(categories[5], "氨基酸洁面乳", "温和清洁不紧绷，敏感肌适用，泡沫绵密细腻。", "59.00", 180, "/images/products/product-11.png");
        product(categories[5], "保湿修护面膜 20 片", "玻尿酸精华深层补水，舒缓修护，熬夜急救必备。", "99.00", 130, "/images/products/product-12.png");

        log.info("已写入示例分类 {} 个、商品 {} 个", categories.length, productRepository.count());
    }

    private Category category(String name, int sort) {
        Category category = new Category();
        category.setName(name);
        category.setSort(sort);
        return category;
    }

    private void product(Category category, String name, String description, String price, int stock, String image) {
        Product product = new Product();
        product.setCategory(category);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setImage(image);
        product.setStatus(true);
        productRepository.save(product);
    }
}
