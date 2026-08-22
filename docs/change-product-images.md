# Mini Mall 商品示例图更换教程

## 一、图片存在哪里

- **本地示例图**：`frontend/public/images/products/`，共 12 张（product-1.svg ~ product-12.svg），目前是渐变底色的 SVG 占位图。
- **图片路径**：数据库 `products.image` 字段保存路径，例如 `/images/products/product-1.svg`。
- **前端展示**：商品卡片/详情页用 `<img :src="product.image">` 渲染；以 `/images/...` 开头的路径由前端静态资源目录提供，以 `http(s)://` 开头则直接加载网络图片。

示例图与商品的对应关系（data.sql 初始化数据）：

| 商品 ID | 默认图片路径 |
| --- | --- |
| 1 | /images/products/product-1.svg |
| 2 | /images/products/product-2.svg |
| … | …（以此类推） |

## 二、三种更换方式（按需选择）

### 方式一：直接覆盖同名文件（最简单，推荐）

1. 准备新图片（建议正方形 1:1，600×600 ~ 1024×1024，PNG / JPG / WebP / SVG 均可）。
2. 用新图片**直接覆盖** `frontend/public/images/products/product-1.svg`（要换第几个商品就覆盖第几张）。
3. 刷新页面：
   - 开发模式（`npm run dev`）：浏览器强刷（Ctrl+F5）即可；
   - 生产模式：先 `cd frontend && npm run build` 再部署 `dist/`。

> 注意：覆盖时**保持文件名不变**（如 product-1.svg），数据库里的路径就不用改。
> 如果换成了 png/jpg，需同步把数据库 `image` 字段改成 `/images/products/product-1.png`（见方式二）。

### 方式二：新增图片文件 + 修改商品图片地址（保留原图）

1. 把新图片放到 `frontend/public/images/products/`，例如 `my-product.jpg`。
2. 把商品的 `image` 字段改成 `/images/products/my-product.jpg`，二选一：

   **a. 管理后台改（推荐，无需动数据库）**
   1. 浏览器打开前端（http://localhost:5173）→ 用管理员账号登录（admin / admin123）；
   2. 右上角用户菜单 → 管理后台 → 商品管理 → 找到目标商品 → 点“编辑”；
   3. “图片地址”输入框填 `/images/products/my-product.jpg` → 保存。

   **b. 改初始化脚本（适合想改默认示例数据的场景）**
   1. 编辑 `backend/src/main/resources/db/data.sql`，把对应商品的 image 值改掉；
   2. 重启后端即可生效（data.sql 使用幂等 `MERGE INTO`，只更新示例商品，不会影响注册用户与订单数据）；
   3. 若想连用户/订单数据一起重置，删除 `backend/data` 目录后重启。

### 方式三：使用网络图片 URL（不需要本地文件）

1. 管理后台 → 商品管理 → 编辑商品；
2. “图片地址”填完整 URL，例如 `https://example.com/images/shoes.jpg`；
3. 保存后刷新页面。

> 注意：网络图片依赖外网连通，图片服务不可用时商品图会显示为空白/占位。

## 三、图片规格建议

- 尺寸：正方形 1:1（600×600 以上），保证商品卡片与详情页不变形。
- 风格：电商常见做法是浅色/纯色背景、商品主体居中、留白充足。
- 体积：单张尽量 < 500KB，WebP 体积最优，其次 JPG/SVG（SVG 适合图标与简单图形）。
- 后台新增商品时，图片地址规则同上（本地 `/images/...` 或完整 URL）。

## 四、常见问题

- **改了图片页面没变化**：浏览器缓存，先 Ctrl+F5 强刷；生产环境需重新 `npm run build`。
- **改了 data.sql 重启后图片没变**：确认改的是对应商品 ID 的 image 字段，且后端已重启。
- **图片不显示**：检查路径前缀（本地必须 `/images/` 开头）、文件是否存在于 `frontend/public/`、网络图是否可达。
