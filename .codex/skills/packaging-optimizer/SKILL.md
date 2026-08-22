---
name: packaging-optimizer
description: 分析前后端构建产物（Vite 前端 dist/ 与 Spring Boot 可执行 jar），诊断体积膨胀原因，实施依赖精简、chunk 拆分、资源压缩等优化，并重新生成构建产物。当用户说“优化打包”“减小体积”“打包新版本”“生成安装包”时使用。
---

# 构建体积优化

## 工作流程

1. 分析现状：统计 frontend/dist 各资源大小与 chunk 分布、backend/target/*.jar 体积（参考：当前 jar 约 60MB，主要来自内嵌依赖）。
2. 诊断体积膨胀原因，常见检查项：
   - 前端：Element Plus 是否全量引入（考虑按需引入）、路由是否懒加载、是否有重复依赖、是否生成 sourcemap、图片字体是否未压缩。
   - 后端：pom 依赖白名单是否过宽、是否打包了无用资源（测试、文档、示例）、是否有可裁剪的 starter 模块。
3. 实施优化（逐步、可验证）：
   - 前端：`build.chunkSizeWarningLimit` 调优、`manualChunks` 拆分 vendor、路由动态 import、关闭 sourcemap、压缩静态资源。
   - 后端：精简 pom 依赖、排除冗余资源。
4. 重新构建并验证：`cd frontend && npm run build`、`cd backend && mvn -q -DskipTests package`；对比优化前后体积；功能必须完整（商品列表/登录/下单冒烟）。
5. 输出《体积优化分析报告》，说明原因与措施。

## 注意事项

- 打包前先提交代码，避免丢失工作区改动。
- 优化不得削弱任何功能，构建后需冒烟验证。
- 前端 chunk 过大的警告不影响运行，可按需处理。
