---
name: claude-vision-skill
description: 当用户分享、上传图片或要求分析/描述/识别图片内容，而当前模型不具备原生识图能力时，使用 vision.js 调用阿里云百炼视觉模型把图片转为文字描述。Triggers on: 图片, 截图, 识图, 描述图片, 识别图片, analyze image, describe image, Saved attachments.
---

# 识图能力

当前会话的底层模型可能不具备原生识图能力。遇到图片时，不要用 Read 工具直接读取图片二进制内容，改用 vision.js 调用视觉模型：

```
node "D:\codex code\AIMiniMall\.codex\skills\claude-vision-skill\vision.js" "<图片路径>" "请用中文描述这张图片的内容"
```

网络图片用 `--url` 参数：

```
node "D:\codex code\AIMiniMall\.codex\skills\claude-vision-skill\vision.js" --url "<图片URL>" "请用中文描述这张图片的内容"
```

## 触发场景

- 用户分享图片路径（本地或网络 URL）
- 消息中出现 "Saved attachments:" 并列出图片
- 用户要求分析、描述、识别图片内容

## 首次使用（本项目内配置）

```bash
cd "D:\codex code\AIMiniMall\.codex\skills\claude-vision-skill"
npm install            # 安装 dotenv（可选，没有 .env 时可跳过）
copy .env.example .env # 然后编辑 .env 填入真实 DASHSCOPE_API_KEY
```

> ⚠️ `.env` 已被 .gitignore 排除，禁止提交到版本库；泄露的 Key 请到百炼控制台轮换。

## 配置

配置在 skill 目录的 `.env` 中，vision.js 会自动加载：

- `DASHSCOPE_API_KEY`：阿里云百炼 API Key
- `VISION_MODEL`：视觉模型名（如 qwen-vl-max）
- `DASHSCOPE_BASE_URL`：DashScope OpenAI 兼容接口地址

也可用同名环境变量覆盖。

## 配置好之后

用户直接发图片，AI 自动调用 vision.js 识图，无需手动打命令。

## 重要提示（常见报错）

在 Codex/Claude 等客户端里**直接以“附件”方式发图**，如果请求走的是 CCX 代理（localhost:3688）→ DeepSeek（纯文本模型），会报错：

`Failed to deserialize the JSON body into the target type: messages[N]: unknown variant 'image_url', expected 'text'`

处理方式：让用户把图片**路径或 URL** 写进消息（不要附件），然后运行 vision.js 识图。视觉请求的 `DASHSCOPE_BASE_URL` 应保持为 DashScope 官方地址 `https://dashscope.aliyuncs.com/compatible-mode/v1`，不要指向 CCX。

## 生图能力

用户要求生成、绘制、设计图片（电商产品图、海报、配图等）时，使用 imagegen.js 调用阿里云百炼生图模型（当前为 `qwen-image-3.0`）：

文生图（T2I）：
```
node "D:\codex code\AIMiniMall\.codex\skills\claude-vision-skill\imagegen.js" "<详细提示词>"
```

参考图生图/图像编辑（I2I，最多 3 张参考图）：
```
node "D:\codex code\AIMiniMall\.codex\skills\claude-vision-skill\imagegen.js" --ref "<参考图路径或URL>" "<编辑指令>"
```

可选参数：`--size 1024*1024`、`--n 2`、`--negative "..."`、`--seed 42`、`--out <目录>`、`--no-extend`。生成图片默认保存到执行目录下的 `生成图/` 文件夹。

## 生图配置

- `IMAGE_MODEL`：生图模型，当前为 `qwen-image-3.0`
- `DASHSCOPE_IMAGE_URL`：生图 multimodal-generation 接口地址
