---
name: project-setup
description: 检测 Node.js/npm 与 JDK/Maven 环境，安装前端 npm 依赖与后端 Maven 依赖，并确认前后端均可构建。当用户说“初始化项目”“安装依赖”“配置环境”时使用。
---

# 项目环境初始化

## 工作流程

1. 检查环境：node -v、npm -v、java -version、mvn -v；缺失时给出安装指引（README「环境要求」章节）。
2. 安装前端依赖：`cd frontend && npm install`。
3. 安装后端依赖：`cd backend && mvn -q dependency:go-offline`（或首次 `mvn -q -DskipTests compile`）。
4. 构建验证：
   - 前端：`cd frontend && npm run build`
   - 后端：`cd backend && mvn -q -DskipTests package`
5. 用中文汇报环境状态与下一步建议（如“运行项目”）。

## 注意事项

- 安装依赖耗时较长，需耐心等待；网络异常时提示重试或使用国内镜像。
- 不修改 package.json / pom.xml 内容，除非用户明确要求。
- 本机无 JDK/Maven 时，可参照 README 安装便携工具链或使用 IDE 内置工具。
