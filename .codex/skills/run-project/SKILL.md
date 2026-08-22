---
name: run-project
description: 自动检查并安装项目依赖，然后启动 Mini Mall 全栈应用（Vue 3 + Spring Boot）：后端 8080、前端 5173。当用户说“运行项目”“启动项目”“跑起来”“npm start”或要求打开/运行本应用时使用。
---

# 运行项目

## 工作流程

1. 检查环境：node -v / npm -v / java -version / mvn -v；缺失时按 README「环境要求」章节安装（本项目 Windows 开发机曾使用便携 JDK/Maven，位于 C:\Users\Administrator\devtools）。
2. 检查依赖：
   - 前端 `frontend/node_modules` 不存在时执行 `cd frontend && npm install`
   - 后端首次执行 `cd backend && mvn -q -DskipTests compile` 触发依赖下载
3. 启动后端：`cd backend && mvn spring-boot:run`（或打包后 `java -jar target/minimall-backend-1.0.0.jar`），确认日志出现 `Tomcat started on port 8080`。
4. 启动前端：`cd frontend && npm run dev`，等待 Vite 输出 `Local: http://localhost:5173/`。
5. 用中文向用户反馈：前端地址 http://localhost:5173、后端 http://localhost:8080、Swagger 文档 http://localhost:8080/swagger-ui.html、默认管理员 admin/admin123。
6. 若启动失败，查看报错并修复（常见：端口 8080/5173 被占用、JDK 版本不是 17+、Maven 依赖下载失败、rolldown 原生绑定异常需 npm rebuild）。

## 注意事项

- 启动前先检查 8080/5173 是否已被占用，避免端口冲突。
- 全程中文反馈，操作前简述意图。
