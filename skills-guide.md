# Mini Mall —— Codex 技能包（鲲鹏记账迁移 + Superpowers 开源包）

> **文档版本**：v1.2
> **适用项目**：Mini Mall（Vue 3 + Spring Boot 全栈 Web 应用）
> **用途**：将常用开发操作封装为中文触发的 Codex 技能，降低操作门槛，提升开发效率。

## 一、技能概览（完整列表，位于 `.codex/skills/`，共 28 个）

### 1.1 中文技能包（迁移自鲲鹏记账项目 + 适配，14 个）

| 技能名称（文件夹名） | 中文触发词 | 功能简述 |
| --- | --- | --- |
| `code-review` | “审查代码”、“检查代码质量” | 执行完整代码审查（Java/Vue/JS），输出带优先级和修复建议的报告。 |
| `comments-check` | “检查注释”、“注释质量” | 检查代码注释是否缺失、与代码匹配、对小白友好，输出中文报告。 |
| `security-audit` | “安全检查”、“安全审计” | 检查敏感信息泄露、SQL 注入、Spring Boot 安全配置等，输出中文审计报告。 |
| `unit-testing` | “单元测试”、“跑测试”、“测试报告” | 后端 JUnit 5 + 前端 Vitest 单元测试，汇总通过率生成测试报告。 |
| `run-project` | “运行项目”、“启动项目”、“跑起来” | 自动检查并安装依赖，启动后端（8080）与前端（5173）。 |
| `project-setup` | “初始化项目”、“安装依赖” | 检测 Node/JDK/Maven 环境，安装前后端全部依赖。 |
| `generate-docs` | “生成文档”、“更新产品文档” | 根据当前代码状态同步更新 README、docs、开发提示词文档。 |
| `packaging-optimizer` | “优化打包”、“减小体积” | 分析并优化前端 dist/ 与后端 jar 的构建体积。 |
| `repackage-app` | “重新打包”、“生成新安装包” | 清理旧产物并重新构建前后端，支持交互式版本号更新。 |
| `git-manager` | “初始化git”、“查看状态”、“回滚版本” | Git 初始化、提交、状态查看和需确认的回滚。 |
| `git-save` | “存档”、“提交代码” | 纯存档提交（质量门禁由 pre-commit 钩子把关）。 |
| `upload-github` | “上传到GitHub”、“推送到远程” | 将项目完整上传至 GitHub（支持新建或关联已有仓库）。 |
| `claude-vision-skill` | 发图片、截图、“识图” | 调用阿里云百炼视觉模型把图片转为文字描述（无原生识图时的兜底）。 |
| `api-crud-generator` | “生成CRUD”、“生成接口”、“生成管理页面” | 按 Vue 3 + Spring Boot 技术栈为一个业务实体生成完整 CRUD（后端五件套 + 前端管理页 + 路由菜单）。 |

### 1.2 Superpowers 技能包（来自 https://github.com/obra/superpowers，14 个）

| 技能名称 | 功能简述 |
| --- | --- |
| `using-superpowers` | 总入口：会话开始时先判断该用哪个技能 |
| `brainstorming` | 创意/需求探索：实现任何功能前先厘清需求与设计 |
| `writing-plans` | 编写可执行的实施计划文档 |
| `executing-plans` | 按计划逐步实施，并及时更新计划状态 |
| `test-driven-development` | 测试驱动开发：先写测试再写实现 |
| `systematic-debugging` | 系统性调试：根因定位、防御式排查 |
| `dispatching-parallel-agents` | 并行派发子代理处理独立任务 |
| `subagent-driven-development` | 子代理驱动开发流程 |
| `requesting-code-review` / `receiving-code-review` | 请求/接收代码评审 |
| `using-git-worktrees` | 使用 Git worktree 并行开发 |
| `finishing-a-development-branch` | 收尾合并分支（测试、文档、提交） |
| `verification-before-completion` | 完成前的验收与验证 |
| `writing-skills` | 编写新技能 |

> 说明：Superpowers 是一套英文工作流技能（Claude Code 生态），已按 Codex 项目级技能目录结构
> 原样装入 `.codex/skills/`，可直接被 Codex 发现与调用；触发词见各 SKILL.md 的 description。

## 二、使用方法

技能安装完成后，只需在 Codex 对话框中说出**中文触发词**，即可自动执行对应操作。

| 您说的话 | Codex 执行的操作 |
| --- | --- |
| “运行项目” | 启动后端（8080）与前端（5173） |
| “审查代码” | 输出完整代码审查报告 |
| “单元测试” | 运行后端 JUnit + 前端 Vitest，输出测试报告 |
| “安全检查” | 输出安全审计报告 |
| “提交代码” | 先测试与质量检查，再按规范提交本地 Git |
| “上传到GitHub” | 发布项目到远程仓库 |
| “优化打包” | 分析并优化前后端构建体积 |

## 三、Agent 代理（位于 `.codex/agents/`）

| 代理 | 职责 | 触发场景 |
| --- | --- | --- |
| `tester` | 创建并运行单元测试，写测试通行证 | 用户要求跑测试/测试报告 |
| `reviewer` | 代码审查，输出审查报告 | 用户要求审查代码/找 Bug |
| `quality-engineer` | 安全审计 + 注释检查，写质量通行证 | 提交前的质量检查环节 |
| `gitcommit-agent` | 测试 → 质量检查 → 刷新通行证 → 存档提交 | 用户要求提交代码 |

## 四、质量门禁（`.githooks/` + `.codex/hooks/`）

- pre-commit 钩子校验两张通行证（tester-pass.json / quality-pass.json），指纹需与工作区一致。
- Codex 的 PreToolUse 钩子（`.codex/config.toml`）作为第二道防线，拦截无通行证的 `git commit`。
- 通行证由 tester / quality-engineer 代理在检查通过后写入 `.quality-gate/`（已被 .gitignore 排除）。

## 五、技能开发规范

### 5.1 文件夹结构

```text
.codex/skills/
├── skill-name/
│   ├── SKILL.md
│   ├── agents/openai.yaml（可选，代理界面配置）
│   ├── scripts/（可选，配套脚本）
│   └── references/（可选，详细判据）
```

### 5.2 技能设计原则

- 单一职责：每个技能只做一件事
- 用户确认：破坏性操作前必须征求用户同意
- 中文优先：触发词和反馈信息全部使用中文
- 错误友好：异常时给出清晰的错误解释和解决建议

## 六、常见问题

**Q1：技能无法触发怎么办？**

- 确认触发词与 SKILL.md 的 description 描述一致（或包含）
- 尝试使用 `/skill <技能名称>` 手动调用

**Q2：提交被质量门禁拦截怎么办？**

- 运行 `gitcommit-agent`（或依次运行 tester、quality-engineer 代理生成两张通行证），再重新提交

**Q3：如何删除不需要的技能？**

- 直接删除 `.codex/skills/<技能名称>/` 文件夹即可
