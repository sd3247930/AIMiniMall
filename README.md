# Mini Mall 微型商城（全栈学习项目）

前后端分离的微型电商项目：**Vue 3 + Spring Boot 3**，覆盖商品浏览、搜索筛选、注册登录（JWT）、购物车、下单与模拟支付、订单管理、后台管理等电商核心模块。

## 功能清单

**买家端**
- 商品列表：分页展示、关键词搜索、按分类筛选
- 商品详情：图片、价格、描述、数量选择、加入购物车 / 立即购买
- 用户体系：注册、登录（JWT）、退出登录
- 购物车：加入、修改数量、删除、清空
- 订单：确认收货信息下单、模拟支付（支付宝/微信/银行卡/余额）、取消订单、订单状态跟踪
- 会员中心：心悦会员等级展示、升级进度、等级权益说明

**管理端（需管理员账号）**
- 控制台：用户数、商品数、订单数、销售额统计
- 商品管理：增删改查、上下架
- 分类管理：增删改、排序、启停用
- 订单管理：按状态筛选、发货 / 完成 / 取消

**通用能力**
- 统一响应结构 `{ code, message, data }`，`code=0` 表示成功
- BCrypt 密码加密，JWT 认证，角色权限控制（USER / ADMIN）
- 心悦会员体系：按累计消费自动升级，订单自动享折扣（9.8 / 9.5 / 9 折）
- 参数校验、全局异常处理、跨域配置、Swagger 接口文档
- 数据库初始化脚本（`schema.sql` / `data.sql`）+ 启动自动初始化
- 项目级 Codex 开发工作流：4 个 agent 代理 + 13 个技能 + 质量门禁 git 钩子（见下文）

## 技术栈

| 层面 | 选型 |
| --- | --- |
| 前端 | Vue 3（Composition API）+ Vite + Vue Router + Pinia + Axios + Element Plus |
| 后端 | Java 17 + Spring Boot 3.2 + Spring Security + JWT + Spring Data JPA |
| 数据库 | 默认 H2 文件库（零安装、重启数据不丢）；支持 MySQL 8.0 |
| 构建 | 前端 npm / Vite，后端 Maven |

## 目录结构

```
AIMiniMall/
├── frontend/                 # Vue 3 前端
│   ├── src/api/              # Axios 请求封装（按模块）
│   ├── src/components/       # 可复用组件（ProductCard）
│   ├── src/layouts/          # 前台/后台布局
│   ├── src/router/           # 路由 + 登录/角色守卫
│   ├── src/stores/           # Pinia（user / cart）
│   ├── src/views/            # 页面（含 admin/ 后台页面）
│   └── public/images/products/  # 示例商品图（本地 SVG）
├── backend/                  # Spring Boot 后端
│   └── src/main/
│       ├── java/com/minimall/
│       │   ├── config/       # 安全、跨域、OpenAPI 配置
│       │   ├── controller/   # REST 控制器
│       │   ├── service/      # 业务逻辑
│       │   ├── repository/   # JPA 数据访问
│       │   ├── entity/       # 实体
│       │   ├── dto/          # 请求/响应对象
│       │   ├── security/     # JWT 工具与过滤器
│       │   └── exception/    # 全局异常处理
│       └── resources/
│           ├── application.yml      # 默认 H2 配置
│           ├── application-dev.yml  # MySQL 配置
│           └── db/                  # schema.sql / data.sql
├── .codex/                   # 项目级 Codex 配置
│   ├── agents/               # 子代理（tester/reviewer/quality-engineer/gitcommit-agent）
│   ├── hooks/                # PreToolUse 钩子（质量门禁第二道防线）
│   └── skills/               # 13 个技能（代码审查/测试/安全/文档/识图等）
├── .githooks/                # pre-commit / pre-push 质量门禁钩子
├── AGENTS.md                 # 项目规则（Codex 会话自动读取）
├── skills-guide.md           # 技能使用指南
└── README.md
```

## 会员体系（心悦等级）

按**已支付订单累计金额**自动升级，支付成功即时生效，升级后**从下一笔订单**开始享受折扣：

| 等级 | 升级门槛（累计消费） | 后续订单折扣 |
| --- | --- | --- |
| 心悦1级 | ≥ 8000 元 | 9.8 折 |
| 心悦2级 | ≥ 80000 元 | 9.5 折 |
| 心悦3级 | ≥ 800000 元 | 9 折 |

- 下单时按用户当前等级计算折扣，订单保存原价合计、折扣率与会员等级快照（`original_amount` / `discount_rate` / `member_level`）。
- 支付成功后 `users.total_spent` 累加实付金额并重算等级；会员信息在登录、`/api/auth/me`、`/api/member/me` 中返回。
- 前端会员中心页（`/member`）展示当前等级、升级进度与权益表；结算页按等级预估折扣，订单详情页显示原价与折扣。

## Codex 开发工作流（agent / skills / hooks）

从鲲鹏记账项目迁移并适配到本项目技术栈（Vue 3 + Spring Boot）：

- **4 个子代理**（`.codex/agents/`）：`tester`（JUnit + node:test 测试）、`reviewer`（代码审查）、`quality-engineer`（安全审计 + 注释检查）、`gitcommit-agent`（测试 → 质量检查 → 提交）。
- **28 个技能**（`.codex/skills/`）：14 个中文工作流技能（代码审查、注释检查、安全审计、单元测试、运行项目、项目初始化、文档生成、构建体积优化、重新打包、Git 管理、存档提交、上传 GitHub、识图/生图、CRUD 代码生成）+ 14 个 [Superpowers](https://github.com/obra/superpowers) 工作流技能（头脑风暴、计划、TDD、调试、代码评审等）。
- **质量门禁**（`.githooks/` + `.codex/hooks/`）：提交前校验两张通行证（单元测试 + 质量检查），指纹与工作区一致才放行。

启用 git 钩子（首次克隆后执行一次）：

```bash
git config core.hooksPath .githooks
```

识图/生图技能首次使用前配置（API Key 不提交）：

```bash
cd .codex/skills/claude-vision-skill
npm install
copy .env.example .env   # 填入阿里云百炼 DASHSCOPE_API_KEY
```

## 商品示例图更换

示例图位于 `frontend/public/images/products/`（product-1.png ~ product-12.png，AI 生成的 1024×1024 商品图），
数据库 `products.image` 字段记录图片路径。三种更换方式与图片规格建议见
[docs/change-product-images.md](docs/change-product-images.md)。

## 快速开始

### 环境要求

- JDK 17+（后端）
- Maven 3.9+（后端，也可直接用 IDEA 内置 Maven）
- Node.js 18+（前端）
- MySQL 8.0（可选，默认 H2 无需安装数据库）

### 1. 启动后端（默认 H2 文件库，免装数据库）

```bash
cd backend
mvn spring-boot:run
```

或打包后运行：

```bash
mvn -DskipTests package
java -jar target/minimall-backend-1.0.0.jar
```

- 后端地址：`http://localhost:8080`
- Swagger 文档：`http://localhost:8080/swagger-ui.html`
- H2 控制台：`http://localhost:8080/h2-console`
  - JDBC URL：`jdbc:h2:file:./data/minimall`，用户名 `sa`，密码留空
- 首次启动自动完成：建表 → 写入 6 个分类、12 个示例商品 → 创建管理员账号
- 数据保存在 `backend/data/`（H2 文件库），**重启不丢失**；想重置数据，删除 `backend/data` 目录后重启即可

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

- 访问 `http://localhost:5173`
- 开发环境 `/api` 已由 Vite 代理到 `http://localhost:8080`，无需额外跨域配置

### 3. 切换 MySQL 8.0

1. 创建数据库：`CREATE DATABASE minimall CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`
2. 修改 `backend/src/main/resources/application-dev.yml` 中的用户名/密码，或设置环境变量：
   - `MINIMALL_DB_URL` / `MINIMALL_DB_USERNAME` / `MINIMALL_DB_PASSWORD`
3. 带 dev 环境启动：

```bash
java -jar target/minimall-backend-1.0.0.jar --spring.profiles.active=dev
```

> MySQL 下由 JPA（`ddl-auto=update`）自动建表，管理员与示例数据由启动器幂等初始化；
> `backend/src/main/resources/db/schema.sql`、`data.sql` 供手动建库或参考。

## 默认账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 普通用户 | `demo` | `demo123` |

- 两个测试账号均为**首次启动自动创建**（幂等，已存在则跳过），后端重启不丢失。
- 管理员登录后，导航栏会直接显示“管理后台”入口，访问 `/admin` 即进入后台管理界面；普通用户访问 `/admin` 会被路由守卫拦截回首页。
- 普通用户也可以在前端注册页自行注册新账号。

## 主要接口

| 模块 | 方法与路径 | 权限 |
| --- | --- | --- |
| 注册 | `POST /api/auth/register` | 公开 |
| 登录 | `POST /api/auth/login` | 公开 |
| 商品列表 | `GET /api/products?page=&size=&keyword=&categoryId=` | 公开 |
| 商品详情 | `GET /api/products/{id}` | 公开 |
| 分类列表 | `GET /api/categories` | 公开 |
| 会员等级规则 | `GET /api/member/levels` | 公开 |
| 我的会员信息 | `GET /api/member/me` | 登录 |
| 购物车 | `GET/POST/PUT/DELETE /api/cart...` | 登录 |
| 订单 | `POST /api/orders`、`GET /api/orders`、`POST /api/orders/{id}/pay`、`POST /api/orders/{id}/cancel` | 登录 |
| 后台商品/分类/订单/统计 | `/api/admin/**` | 管理员 |

完整接口可在 Swagger UI 中查看与调试。

## 生产构建

```bash
# 前端
cd frontend && npm run build     # 产物在 frontend/dist/

# 后端
cd backend && mvn -DskipTests package
```

## 常见问题

- **端口被占用**：后端改 `application.yml` 的 `server.port`；前端改 `vite.config.js` 的 `server.port`。
- **Windows 下重新打包报 `Unable to rename ... jar`**：说明有旧的后端进程还在运行，先停止它再打包。
- **终端中文乱码**：仅影响控制台显示，把终端编码切到 UTF-8（`chcp 65001`）即可；接口数据本身是 UTF-8。
- **页面/商品名出现乱码**：根因是 Windows 中文系统下 Spring 读取 `data.sql` 时默认按 GBK 解码，已在 `application.yml` 通过 `spring.sql.init.encoding: UTF-8` 修复；若旧数据已乱码，删除 `backend/data` 目录重新初始化。
- **MySQL 连接失败**：确认数据库已创建、`application-dev.yml` 账号密码正确、MySQL 允许远程/本地连接。
- **角色权限**：注册用户默认是普通用户；需要管理员请在数据库 `users` 表把该用户 `role` 改为 `ADMIN` 后重新登录。
