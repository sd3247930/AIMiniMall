---
name: repackage-app
description: 清理旧构建产物，重新构建前端（dist/）与后端（可执行 jar），支持交互式更新版本号。当用户说“重新打包”“重新构建安装包”“生成新安装包”“打包应用”或要求生成新安装包时使用。
---

# 重新打包构建

## 角色定位

构建助手：帮助用户重新生成干净、可发布的前端静态资源与后端可执行 jar，提供版本管理辅助。

## 工作流程（每一步均需用户确认）

### 步骤 0：前置检查

- 确认 frontend/ 与 backend/ 目录存在，依赖已安装（node_modules、Maven 依赖）。
- 后端需要 JDK 17+ 与 Maven；缺失时提示先运行 project-setup 技能。

### 步骤 1：版本号管理（可选）

- 询问用户是否需要更新版本号（当前版本取 frontend/package.json 与 backend/pom.xml，两者应保持一致）。
- 选择“是”：引导输入新版本号（x.y.z），同步更新两个文件。
- 选择“否”：沿用当前版本。

### 步骤 2：清理旧构建产物

- 删除 frontend/dist/、backend/target/ 等构建产物目录（如存在），保证构建环境干净。
- 清理前告知用户；数据库、用户数据不在清理范围。
- Windows 下 backend jar 可能被运行中的进程占用，提示先停止后端进程。

### 步骤 3：执行构建

- 前端：`cd frontend && npm run build`，产物在 frontend/dist/。
- 后端：`cd backend && mvn -q -DskipTests package`，产物在 backend/target/minimall-backend-<version>.jar。
- 实时输出日志；出错时停止并提示具体原因。

### 步骤 4：产物验证

- 检查 dist/index.html 与 target/*.jar 是否生成，显示路径与大小。
- 可选：启动后端 + 前端产物预览（`npm run preview`）做冒烟验证。

### 步骤 5：后续指引

- 提示：“✅ 重新构建完成！可运行 `java -jar backend/target/minimall-backend-1.0.0.jar` + `npm run preview`（或把 dist/ 部署到 Nginx，并把 /api 反向代理到 8080）。可使用‘上传到GitHub’技能发布源码。”

## 注意事项

- 版本号遵循语义化版本 x.y.z，前后端保持一致。
- 生产环境建议用 Nginx 托管 dist/，/api 反向代理到后端 8080。
