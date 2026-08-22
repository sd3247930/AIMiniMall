# 🛒 Mini Mall 微型商城

> 前后端分离的全栈电商学习项目：**Vue 3 + Spring Boot 3**
> 覆盖商品浏览、搜索筛选、用户注册登录、购物车、下单与模拟支付、心悦会员、后台管理等电商核心模块。

![Vue 3](https://img.shields.io/badge/Vue-3.5-42b883?logo=vuedotjs)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6db33f?logo=springboot)
![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Element Plus](https://img.shields.io/badge/Element%20Plus-2.14-409eff)
![H2](https://img.shields.io/badge/H2-File%20DB-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479a1?logo=mysql)
![Tests](https://img.shields.io/badge/tests-43%2F43-green)

## ✨ 功能特性

**买家端**

- 商品列表：分页展示、关键词搜索、按分类筛选
- 商品详情：AI 生成商品图、价格、描述、数量选择、加入购物车 / 立即购买
- 用户体系：注册、登录（JWT）、退出登录
- 购物车：加入、修改数量、删除、清空
- 订单：收货信息下单、模拟支付（支付宝/微信/银行卡/余额）、取消订单、状态跟踪
- 会员中心：心悦等级展示、升级进度、等级权益说明

**管理端（需管理员账号）**

- 控制台：用户数、商品数、订单数、销售额统计
- 商品管理：增删改查、上下架
- 分类管理：增删改、排序、启停用
- 订单管理：按状态/订单号筛选、发货 / 完成 / 取消

**通用能力**

- 统一响应结构 `{ code, message, data }`
- BCrypt 密码加密、JWT 认证、角色权限控制（USER / ADMIN）
- 心悦会员体系：按累计消费自动升级（9.8 / 9.5 / 9 折）
- 参数校验、全局异常处理、跨域配置、Swagger 接口文档
- 项目级 Codex 开发工作流：28 个技能 + 4 个代理 + 质量门禁钩子

## 🧰 技术栈

| 层面 | 选型 |
| --- | --- |
| 前端 | Vue 3（Composition API）+ Vite + Vue Router + Pinia + Axios + Element Plus |
| 后端 | Java 17 + Spring Boot 3.2 + Spring Security + JWT + Spring Data JPA |
| 数据库 | 默认 H2 文件库（零安装、重启数据不丢）；支持 MySQL 8.0 |
| 构建 | 前端 npm / Vite，后端 Maven |

## 🚀 快速开始

### 环境要求

- JDK 17+、Maven 3.9+（后端）
- Node.js 18+（前端）
- MySQL 8.0（可选，默认 H2 无需安装）

### 1. 启动后端（默认 H2 文件库）

```bash
cd backend
mvn spring-boot:run
```

- 后端地址：http://localhost:8080
- Swagger 文档：http://localhost:8080/swagger-ui.html
- H2 控制台：http://localhost:8080/h2-console（JDBC URL `jdbc:h2:file:./data/minimall`，用户 `sa`，密码留空）
- 首次启动自动建表并写入 6 个分类、12 个商品、2 个测试账号；数据保存在 `backend/data/`，重启不丢失，删除该目录即重置

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

- 访问 http://localhost:5173，`/api` 已由 Vite 代理到后端 8080

### 3. 切换 MySQL 8.0

```bash
java -jar backend/target/minimall-backend-1.0.0.jar --spring.profiles.active=dev
```

连接信息见 `backend/src/main/resources/application-dev.yml`，可用环境变量 `MINIMALL_DB_URL / MINIMALL_DB_USERNAME / MINIMALL_DB_PASSWORD` 覆盖。

## 🔑 测试账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 普通用户 | `demo` | `demo123` |

两个账号首次启动自动创建；管理员登录后导航栏直接显示“管理后台”入口。

## 🎖 心悦会员体系

| 等级 | 升级门槛（累计消费） | 后续订单折扣 |
| --- | --- | --- |
| 心悦1级 | ≥ 8000 元 | 9.8 折 |
| 心悦2级 | ≥ 80000 元 | 9.5 折 |
| 心悦3级 | ≥ 800000 元 | 9 折 |

支付成功即时升级，下一笔订单生效；订单保存原价/折扣率/等级快照，会员中心页展示升级进度。

## 📷 商品示例图（AI 生成）

![无线蓝牙耳机 Pro](frontend/public/images/products/product-1.png)
![智能手表 S8](frontend/public/images/products/product-2.png)
![空气炸锅 5L](frontend/public/images/products/product-5.png)
![云南高山咖啡豆](frontend/public/images/products/product-9.png)

图片更换教程见 [docs/change-product-images.md](docs/change-product-images.md)。

## 📡 主要接口

| 模块 | 方法与路径 | 权限 |
| --- | --- | --- |
| 注册 / 登录 | `POST /api/auth/register`、`POST /api/auth/login` | 公开 |
| 商品列表 / 详情 | `GET /api/products`、`GET /api/products/{id}` | 公开 |
| 分类列表 | `GET /api/categories` | 公开 |
| 会员等级规则 | `GET /api/member/levels` | 公开 |
| 我的会员信息 | `GET /api/member/me` | 登录 |
| 购物车 | `GET/POST/PUT/DELETE /api/cart...` | 登录 |
| 订单 | `POST/GET /api/orders`、`POST /api/orders/{id}/pay`、`POST /api/orders/{id}/cancel` | 登录 |
| 后台管理 | `/api/admin/**`（商品/分类/订单/统计） | 管理员 |

完整接口可在 Swagger UI 中查看调试。

## 📁 目录结构（精简）

```text
AIMiniMall/
├── frontend/        # Vue 3 前端（api / views / stores / router / layouts）
├── backend/         # Spring Boot 后端（controller / service / repository / entity / dto）
├── .codex/          # 项目级 Codex 配置：4 个代理 + 28 个技能
├── .githooks/       # 质量门禁 git 钩子
├── docs/            # 使用与设计文档
└── AGENTS.md        # 项目规则（Codex 会话自动读取）
```

## ⚙️ Codex 开发工作流

- **28 个技能**：14 个中文工作流技能（代码审查、安全审计、单元测试、CRUD 生成、识图/生图等）+ 14 个 [Superpowers](https://github.com/obra/superpowers) 工作流技能
- **4 个代理**：tester / reviewer / quality-engineer / gitcommit-agent
- **质量门禁**：提交前必须通过单元测试与质量检查（通行证 + 指纹校验），见 [skills-guide.md](skills-guide.md)

## ✅ 测试与质量

- 后端 39 个 + 前端 4 个 = 43 个单元测试，全部通过
- 安全扫描（敏感信息 / SQL 注入 / XSS 等）零命中

## 📄 文档

- [商品图更换教程](docs/change-product-images.md)
- [技能使用指南](skills-guide.md)
- [Superpowers 实施计划示例](docs/superpowers/plans/2026-08-22-product-images-and-order-search.md)
