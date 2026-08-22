---
name: api-crud-generator
description: 按 Mini Mall 项目现有模式（Vue 3 + Element Plus + Spring Boot 3 + Spring Data JPA）为一个业务实体生成完整 CRUD 模块：后端 Entity/Repository/DTO/Service/Controller + 前端 API 模块与管理页面，并接入路由与后台菜单。触发词：生成CRUD、生成接口、生成管理页面。仅适用于本项目 Vue + Spring Boot 技术栈，不适用于 Next.js/Prisma 等项目。
---

# API CRUD 生成器（Vue 3 + Spring Boot 版）

## 目标

为 Mini Mall 生成一个完整可运行的新业务 CRUD 模块，代码风格与分层严格沿用现有商品/分类模块（`backend/src/main/java/com/minimall/` 与 `frontend/src/`）。

## 前置确认（先问用户，再动手）

- 业务实体与字段：名称、类型、是否必填、枚举/关联关系。
- 接口路径：管理端 API 前缀（如 `/api/admin/banners`）与页面路由（如 `/admin/banners`）；是否需要买家端公开只读接口（如 `/api/banners`）。
- 是否复用已有实体（复用则跳过 Entity 步骤）。

## 生成清单

**后端（`backend/src/main/java/com/minimall/`，包名按实体复数小写）**

- `entity/Xxx.java`：JPA 实体。`@Entity`/`@Table`、字段约束、`@PrePersist` 时间填充、中文注释。
- `repository/XxxRepository.java`：`JpaRepository`，按需添加派生查询方法。
- `dto/XxxRequest.java` + `dto/XxxDto.java`：请求 DTO 带 `jakarta.validation` 注解；响应 DTO 提供静态 `from()` 转换，不含密码/Token 等敏感字段。
- `service/XxxService.java`：`@Service` + `@Transactional`；分页列表（可选筛选用 `Specification`）、详情、创建、更新、删除；业务异常抛 `BusinessException(HttpStatus, message)`。
- `controller/AdminXxxController.java`：`/api/admin/xxx` 的 GET 分页、POST 创建、PUT `/{id}`、DELETE `/{id}`，统一返回 `ApiResponse<T>`；如需要买家端只读，另建 `XxxController` 提供 GET `/api/xxx`。

**前端（`frontend/src/`）**

- `api/xxx.js`：基于 `api/http.js` 的增删改查函数。
- `views/admin/XxxManage.vue`：`el-table` + 搜索/分页 + 新增/编辑 `el-dialog` 表单 + 删除确认，参照 `ProductManage.vue` / `CategoryManage.vue`。
- `router/index.js`：admin 子路由加 `/admin/xxx`；`layouts/AdminLayout.vue` 菜单加一项。
- 如买家端需要展示，按需新增页面与路由。

## 规范与约束

- 统一响应结构 `{ code, message, data }`；管理端接口走 `/api/admin/**`（SecurityConfig 已按 ADMIN 角色放行，无需逐个配置，也不要放到公开段）。
- 查询一律 JPA 参数化，禁止拼接 SQL；金额用 `BigDecimal`；敏感字段绝不进入响应。
- 关键逻辑中文注释；前端使用 `<script setup>`；DTO 用校验注解做输入校验。
- 不覆盖已有文件：目标文件存在时先展示差异或询问用户。
- 新实体的表结构默认由 `ddl-auto=update` 自动创建；如项目要求脚本，同步更新 `backend/src/main/resources/db/schema.sql` 与 `data.sql`。

## 验收

- 后端：`cd backend && mvn -q test` 全绿，`mvn -q -DskipTests package` 通过。
- 前端：`cd frontend && npm test` 通过，`npm run build` 通过。
- 冒烟：启动后管理员登录 → 新管理页完成增删改查；买家端公开只读接口无需登录可访问。
- 汇报：列出生成/修改的文件清单与 API 列表。
