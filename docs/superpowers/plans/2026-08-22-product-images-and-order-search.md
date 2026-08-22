# 商品图批量生成与订单号搜索 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为 12 个示例商品批量生成 AI 商品图并接入商城展示；同时为管理端订单列表新增“订单号模糊搜索”。

**Architecture:** 商品图以静态资源形式放入 `frontend/public/images/products/`（product-1.png ~ product-12.png），数据库 `products.image` 字段指向 `/images/products/product-N.png`；订单搜索在 `OrderSpecs` 中用 Specification 组合“状态 + 订单号模糊”条件，前端管理页加搜索框。

**Tech Stack:** Vue 3 + Vite + Element Plus；Spring Boot 3.2 + Spring Data JPA；阿里云百炼 qwen-image-3.0（`.codex/skills/claude-vision-skill/imagegen.js`）。

**Spec:** 用户本次需求（演示 Superpowers 工作流 + 批量生成 AI 商品图）+ [docs/change-product-images.md](../../change-product-images.md)。

## Global Constraints

- 图片规格：1024×1024 正方形，浅灰/浅色纯色背景，电商产品摄影风格，无文字、无水印、无品牌 Logo。
- 图片命名：`product-1.png` ~ `product-12.png`，与现有商品 ID 一一对应。
- 数据库图片路径统一为 `/images/products/product-N.png`。
- 测试红线：后端 `mvn test` 与前端 `npm test` 必须全绿；涉及金额/搜索逻辑必须带测试。
- 中文注释与文案保持 UTF-8；不提交任何 API Key（`.env` 已被 gitignore 排除）。

---

### Task 1: 管理端订单号模糊搜索（TDD）

**Files:**
- Create: `backend/src/main/java/com/minimall/repository/OrderSpecs.java`
- Create: `backend/src/test/java/com/minimall/OrderSpecsTest.java`
- Modify: `backend/src/main/java/com/minimall/service/OrderService.java`（adminPage 增加 keyword 参数）
- Modify: `backend/src/main/java/com/minimall/controller/AdminOrderController.java`
- Modify: `frontend/src/api/admin.js`、`frontend/src/views/admin/OrderManage.vue`

**Interfaces:**
- Consumes: 现有 `OrderRepository.findAll(Specification, Pageable)`、`Order` 实体（orderNo/status/user）
- Produces: `OrderSpecs.build(String status, String keyword)` 返回 `Specification<Order>`；`OrderService.adminPage(String status, String keyword, int page, int size)`；`AdminOrderController.list(page, size, status, keyword)`；前端 `adminOrders({ page, size, status, keyword })`

- [x] **Step 1: 写失败测试（RED）**

`OrderSpecsTest.java`（@DataJpaTest + H2）：保存用户与两笔订单（orderNo 分别为 `202608220001`/`202608220002`，状态 `PAID`/`PENDING_PAYMENT`），断言 `OrderSpecs.build(null, "0001")` 只查出一笔。

```java
package com.minimall;

import com.minimall.entity.Order;
import com.minimall.entity.User;
import com.minimall.repository.OrderRepository;
import com.minimall.repository.OrderSpecs;
import com.minimall.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

// 订单搜索条件单元测试（@DataJpaTest 使用 H2 内存库）
@DataJpaTest
class OrderSpecsTest {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    // 用例：按订单号模糊搜索只返回匹配订单
    void 按订单号模糊搜索() {
        User user = new User();
        user.setUsername("search_user");
        user.setPassword("x");
        user.setRole("USER");
        userRepository.save(user);

        Order o1 = order("202608220001", "PAID", user);
        Order o2 = order("202608220002", "PENDING_PAYMENT", user);
        orderRepository.save(o1);
        orderRepository.save(o2);

        var page = orderRepository.findAll(OrderSpecs.build(null, "0001"), PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
        assertEquals("202608220001", page.getContent().get(0).getOrderNo());
    }

    @Test
    // 用例：状态 + 订单号组合过滤
    void 状态与订单号组合过滤() {
        User user = new User();
        user.setUsername("search_user2");
        user.setPassword("x");
        user.setRole("USER");
        userRepository.save(user);

        orderRepository.save(order("202608220003", "PAID", user));
        orderRepository.save(order("202608220004", "PENDING_PAYMENT", user));

        var page = orderRepository.findAll(OrderSpecs.build("PAID", "0003"), PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
    }

    private Order order(String orderNo, String status, User user) {
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setStatus(status);
        order.setUser(user);
        order.setTotalAmount(BigDecimal.ONE);
        return order;
    }
}
```

- [x] **Step 2: 运行测试确认失败（编译失败 = RED）**

Run: `cd backend && mvn -q test -Dtest=OrderSpecsTest`
Expected: FAIL（`OrderSpecs` 不存在，编译错误）

- [x] **Step 3: 实现 OrderSpecs（GREEN）**

```java
package com.minimall.repository;

import com.minimall.entity.Order;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

// 订单动态查询条件构造器
public final class OrderSpecs {

    private OrderSpecs() {
    }

    // status 为空表示不过滤；keyword 对订单号做模糊匹配
    public static Specification<Order> build(String status, String keyword) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (keyword != null && !keyword.isBlank()) {
                predicates.add(cb.like(root.get("orderNo"), "%" + keyword.trim() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
```

- [x] **Step 4: 运行测试确认通过（GREEN）**

Run: `cd backend && mvn -q test -Dtest=OrderSpecsTest`
Expected: PASS

- [x] **Step 5: 接线服务层、控制器与前端**

`OrderService.adminPage` 改为 `adminPage(String status, String keyword, int page, int size)`，内部调用 `OrderSpecs.build(status, keyword)`；`AdminOrderController.list` 增加 `@RequestParam(required = false) String keyword`；前端 `adminOrders` 传 keyword，`OrderManage.vue` 加“订单号搜索”输入框。

- [x] **Step 6: 全量回归**

Run: `cd backend && mvn -q test` 与 `cd frontend && npm test`
Expected: 全部通过

- [x] **Step 7: Commit**

```bash
git add -A
git commit -m "feat: 管理端订单支持按订单号模糊搜索"
```

---

### Task 2: 批量生成 AI 商品图并接入

**Files:**
- Generate: `frontend/public/images/products/product-1.png` ~ `product-12.png`
- Modify: `backend/src/main/resources/db/data.sql`（image 字段 svg → png）
- Modify: `backend/src/main/java/com/minimall/service/DataInitializer.java`（图片路径同步）
- Modify: `docs/change-product-images.md`（示例图扩展名说明）

**Interfaces:**
- Consumes: `imagegen.js`（DashScope qwen-image-3.0，key 从全局 claude-vision-skill 的 .env 读取，不写入项目）
- Produces: 12 张 1024×1024 PNG；数据库路径 `/images/products/product-N.png`

- [x] **Step 1: 配置生图环境（不落盘 key）**

从 `C:\Users\Administrator\.codex\skills\claude-vision-skill\.env` 读取 `DASHSCOPE_API_KEY` 设为进程环境变量；`IMAGE_MODEL=qwen-image-3.0`。

- [x] **Step 2: 循环调用 imagegen.js 生成 12 张商品图**

对每个商品执行：

```bash
node ".codex/skills/claude-vision-skill/imagegen.js" --size 1024*1024 --name product-1 --out 生成图 "专业电商产品摄影，浅灰色纯色背景，柔和影棚灯光，产品居中，细节清晰，无文字无水印：<商品描述>"
```

商品描述清单：1 白色无线蓝牙耳机及充电盒 / 2 黑色智能手表 / 3 深灰色机械键盘 / 4 轻薄便携显示器 / 5 米白色空气炸锅 / 6 不锈钢电热水壶 / 7 叠放的浅色纯棉T恤 / 8 白色运动跑鞋 / 9 咖啡豆与咖啡杯 / 10 每日坚果混合装包装 / 11 氨基酸洁面乳软管 / 12 保湿修护面膜盒装。

- [x] **Step 3: 校验生成结果**

用 Python 读取 PNG IHDR 头，确认 12 张均为 1024×1024 且文件非空；失败的重新生成一次。

- [x] **Step 4: 复制到项目并更新引用**

把 `生成图/product-N.png` 复制到 `frontend/public/images/products/`；`data.sql` 与 `DataInitializer` 中 image 改为 `/images/products/product-N.png`；删除旧 SVG 示例图；更新 `docs/change-product-images.md`。

- [x] **Step 5: 验收**

Run: `cd backend && mvn -q -DskipTests package` → 重启后端 → 请求 `/api/products` 确认 image 字段为新路径且文件存在；`cd frontend && npm run build` 确认构建通过。

- [x] **Step 6: Commit**

```bash
git add -A
git commit -m "feat: 批量生成 AI 商品图并接入商城"
```
