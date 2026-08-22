# 识图能力

你的底层模型不具备原生识图能力。遇到图片时，**不要用 Read 工具**，改用 vision.js：

```
node "D:\codex code\AIMiniMall\.codex\skills\claude-vision-skill\vision.js" "<图片路径>" "用中文描述这张图片"
```

## 触发场景

- 用户分享图片路径（本地或网络 URL）
- 消息中出现 "Saved attachments:" 并列出图片
- 用户要求分析、描述、识别图片内容

## 首次使用

1. `cd "D:\codex code\AIMiniMall\.codex\skills\claude-vision-skill" && npm install`
2. 把 `.env.example` 复制为 `.env`，填入 `DASHSCOPE_API_KEY`（阿里云百炼）
3. `.env` 禁止提交；也支持用同名环境变量传入

## 配置好之后

用户直接发图片，自动识图，无需手动打命令。

## 重要：不要把图片作为附件直接发给底层模型

底层模型（DeepSeek / CCX 代理 localhost:3688）是纯文本模型，只接受 `text` 内容。如果在 Codex 里以“附件”方式发图，请求会带上 `image_url` 图片内容，被 DeepSeek 拒绝并报错：

`Failed to deserialize the JSON body into the target type: messages[7]: unknown variant 'image_url', expected 'text'`

正确做法：让用户把图片的**本地路径或 URL** 写进消息（不要用附件），再用 vision.js 识图，把文字描述接续到对话中。
