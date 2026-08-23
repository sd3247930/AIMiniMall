# 项目可公开性安全审计报告

> 检查日期：2026-08-23 | 范围：全仓库（工作区 + git 历史 + 已推送 GitHub 内容）| 整体风险评级：**中**

> **处理结果（2026-08-23）**：已按建议清单修复并提交；随后执行历史重写，将根目录截图 `1.png`~`5.png` 与 `提示词.txt` 从**全部历史提交**中移除，并强推覆盖 GitHub 远程。本地旧历史已备份为 bundle 文件（可找回）。

## 概览

按“密码/Token、个人隐私、本地绝对路径、临时文件、测试垃圾文件、不应公开内容”六类检查，结合 security-audit 技能脚本（scan_secrets.py / scan_risks.py）与人工复核完成。

## 1. 密码 / Token

| 级别 | 位置 | 说明 |
| --- | --- | --- |
| 🟢 通过 | 全仓库 | 脚本零命中；git 历史中无 `sk-ws` / `ghp_` / `AKIA` 等真实密钥；`.env` 真实 API Key 从未进入版本库（仅有 `.env.example` 占位） |
| 🟡 提示 | `backend/src/main/resources/application.yml` | JWT 密钥有默认占位值（`minimall-secret-key-change-me-...`），生产必须用环境变量 `MINIMALL_JWT_SECRET` 覆盖（README 已说明） |
| 🟡 提示 | `application-dev.yml` | MySQL 默认 root/root 属演示配置，README 已注明需修改 |
| 🟡 提示 | `DataInitializer.java` | 内置测试账号 admin/admin123、demo/demo123（有意为之） |

## 2. 个人隐私

| 级别 | 位置 | 说明 |
| --- | --- | --- |
| 🔴 严重 | 根目录 `1.png` ~ `5.png` | 5 张 Snipaste 截图（约 3MB），**已跟踪并推送到 GitHub**；画面含本机文字（命中路径与邮箱模式），内容为个人截图，需确认后移除 |
| 🟡 建议 | git 历史中的 `提示词.txt` | 已取消跟踪并加入 .gitignore，但仍在历史提交中（已推送），浏览历史仍可见；彻底清除需历史重写 |
| 🟢 通过 | 代码/测试数据 | 手机号均为虚构（13800138000 等），无真实个人信息 |

## 3. 本地绝对路径

| 级别 | 位置 | 说明 |
| --- | --- | --- |
| 🟡 建议 | `.codex/agents/*.toml`（5 个文件，10 处） | `path = "D:/codex code/AIMiniMall/.codex/skills/..."` 绝对路径，暴露本机目录且换机失效 |
| 🟡 建议 | `.codex/config.toml`（1 处） | `command_windows` 写死 `D:/codex code/AIMiniMall/...` |
| 🟡 建议 | `.codex/skills/claude-vision-skill/SKILL.md`、`CLAUDE.md`（5 处） | node 命令与 cd 使用 `D:\codex code\AIMiniMall\...` 绝对路径 |

建议统一改为相对路径或 `$(git rev-parse --show-toplevel)` 动态拼接。

## 4. 临时文件

| 级别 | 位置 | 说明 |
| --- | --- | --- |
| 🔴 严重 | 根目录 `AIMiniMall提示词.txt`（未跟踪，16KB） | 文件名异常、来源不明（内容为提示词练习）；**不在 .gitignore 中**，`git add -A` 会被误提交 |
| 🟢 通过 | `backend.log` / `vite.log` / `backend/data/` / `backend/target/` / `frontend/dist/` / `node_modules/` / `.quality-gate/` | 均已 gitignore，未推送 |
| 🟢 通过 | 无 `*.tmp` / `*.bak` / `*.orig` 等杂散文件；`backend.zip`、`生成图/` 已清理 |

## 5. 测试垃圾文件

| 级别 | 位置 | 说明 |
| --- | --- | --- |
| 🟢 通过 | 无垃圾测试文件 | `target/surefire-reports` 已忽略；`test-report.md`、`quality-report.md` 为有意保留的交付文档；`member.test.js` 等为真实测试 |

## 6. 不应公开的内容

| 级别 | 位置 | 说明 |
| --- | --- | --- |
| 🔴 严重 | `1.png` ~ `5.png` | 个人截图已推送，建议移除（含历史重写选项） |
| 🟡 建议 | git 历史中的 `提示词.txt` | 练习文件，建议从历史清除 |
| 🟡 建议 | `.codex/` 中的绝对路径 | 暴露本地目录结构 |
| 🟢 通过 | `MiniMall_Dev_Prompt.md` | 项目开发提示词，无敏感信息 |

## 综合评价与建议修复清单

1. **优先**：确认并移除根目录 `1.png` ~ `5.png`（当前内容为个人截图），必要时连同历史一起重写；将 `AIMiniMall提示词.txt` 删除或加入 .gitignore。
2. **建议**：把 `.codex/` 内的绝对路径改为相对/动态路径。
3. **可选**：如需彻底从 GitHub 历史移除 `提示词.txt`，做一次历史重写（破坏性操作，需用户确认）。
4. 已推送内容中无真实密码、Token 或 API Key 泄露；默认演示凭据与占位密钥均有文档说明。
