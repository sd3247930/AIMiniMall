#!/usr/bin/env node
/**
 * 生图脚本 — 调用阿里云百炼 qwen-image-3.0（文生图 T2I / 图生图 I2I）
 *
 * 用法:
 *   node imagegen.js "<提示词>"
 *   node imagegen.js --ref <参考图路径或URL> [--ref ...] "<提示词>"
 *
 * 可选参数:
 *   --size 1024*1024      输出分辨率（512*512 ~ 2048*2048）
 *   --n 2                 生成数量（1-6）
 *   --negative "..."      反向提示词
 *   --seed 42             随机种子
 *   --out <目录>          保存目录（默认: 生成图）
 *   --no-extend           关闭提示词智能改写（默认开启）
 *
 * 配置（.env 或环境变量）:
 *   DASHSCOPE_API_KEY / IMAGE_MODEL / DASHSCOPE_IMAGE_URL
 */

const fs = require("fs");
const path = require("path");
const https = require("https");
const http = require("http");

// 尝试加载 .env（先当前目录，再脚本所在目录）
try { require("dotenv").config(); } catch {}
try { require("dotenv").config({ path: path.resolve(__dirname, ".env") }); } catch {}

const API_KEY = process.env.DASHSCOPE_API_KEY || "";
const MODEL = process.env.IMAGE_MODEL || "qwen-image-3.0";
const IMAGE_URL = process.env.DASHSCOPE_IMAGE_URL || "https://dashscope.aliyuncs.com/api/v1/services/aigc/multimodal-generation/generation";

function parseArgs(argv) {
  const opts = { refs: [], size: null, n: null, negative: null, seed: null, outDir: null, name: null, extend: true };
  const promptParts = [];
  for (let i = 0; i < argv.length; i++) {
    const a = argv[i];
    if (a === "--ref" && argv[i + 1]) opts.refs.push(argv[++i]);
    else if (a === "--size" && argv[i + 1]) opts.size = argv[++i];
    else if (a === "--n" && argv[i + 1]) opts.n = parseInt(argv[++i], 10);
    else if (a === "--negative" && argv[i + 1]) opts.negative = argv[++i];
    else if (a === "--seed" && argv[i + 1]) opts.seed = parseInt(argv[++i], 10);
    else if (a === "--out" && argv[i + 1]) opts.outDir = argv[++i];
    else if (a === "--name" && argv[i + 1]) opts.name = argv[++i];
    else if (a === "--no-extend") opts.extend = false;
    else if (!a.startsWith("--")) promptParts.push(a);
  }
  opts.prompt = promptParts.join(" ");
  return opts;
}

function isUrl(s) { return /^https?:\/\//i.test(s); }

function encodeImage(source) {
  if (isUrl(source)) return source;
  const resolved = path.resolve(source);
  if (!fs.existsSync(resolved)) throw new Error("文件不存在: " + resolved);
  const ext = path.extname(resolved).toLowerCase().replace(".", "");
  const mimeMap = { jpg: "jpeg", jpeg: "jpeg", png: "png", gif: "gif", webp: "webp", bmp: "bmp", tiff: "tiff", tif: "tiff" };
  const data = fs.readFileSync(resolved);
  return "data:image/" + (mimeMap[ext] || "jpeg") + ";base64," + data.toString("base64");
}

function request(payload) {
  const url = new URL(IMAGE_URL);
  const body = JSON.stringify(payload);
  const transport = url.protocol === "https:" ? https : http;
  return new Promise((resolve, reject) => {
    const req = transport.request(url, {
      method: "POST",
      headers: {
        Authorization: "Bearer " + API_KEY,
        "Content-Type": "application/json",
        "Content-Length": Buffer.byteLength(body),
      },
    }, (res) => {
      let data = "";
      res.on("data", (c) => data += c);
      res.on("end", () => {
        if (res.statusCode >= 400) return reject(new Error("API " + res.statusCode + ": " + data.slice(0, 500)));
        try { resolve(JSON.parse(data)); } catch { reject(new Error("响应解析失败: " + data.slice(0, 500))); }
      });
    });
    req.on("error", reject);
    req.write(body);
    req.end();
  });
}

function download(urlStr, dest) {
  return new Promise((resolve, reject) => {
    const url = new URL(urlStr);
    const transport = url.protocol === "https:" ? https : http;
    const req = transport.get(url, (res) => {
      if (res.statusCode >= 400) return reject(new Error("下载失败 " + res.statusCode));
      const ws = fs.createWriteStream(dest);
      res.pipe(ws);
      ws.on("finish", () => ws.close(() => resolve(dest)));
      ws.on("error", reject);
    });
    req.on("error", reject);
  });
}

function friendlyError(err) {
  const msg = String((err && err.message) || err);
  if (/(InvalidApiKey|Invalid API-key|unauthorized|401)/i.test(msg)) {
    return msg + "\n\n提示: 请检查 DASHSCOPE_API_KEY 是否正确、是否有额度，且模型、Endpoint 与 Key 属于同一地域。";
  }
  if (/(ModelNotExist|model.*not.*exist|not found)/i.test(msg)) {
    return msg + "\n\n提示: 请确认 IMAGE_MODEL 名称（当前 " + MODEL + "）可用。";
  }
  return msg;
}

async function main() {
  if (!API_KEY) {
    console.error("请设置 DASHSCOPE_API_KEY 环境变量或在 .env 文件中配置。");
    process.exit(1);
  }
  const opts = parseArgs(process.argv.slice(2));
  if (!opts.prompt) {
    console.error("用法:");
    console.error('  node imagegen.js "<提示词>"');
    console.error('  node imagegen.js --ref "<参考图路径或URL>" "<提示词>"');
    process.exit(1);
  }
  if (opts.refs.length > 3) {
    console.error("I2I 最多支持 3 张参考图");
    process.exit(1);
  }

  const content = [];
  for (const ref of opts.refs) content.push({ image: encodeImage(ref) });
  content.push({ text: opts.prompt });

  const parameters = {};
  if (opts.extend !== false) parameters.prompt_extend = true;
  if (opts.n) parameters.n = opts.n;
  if (opts.size) parameters.size = opts.size;
  if (opts.negative) parameters.negative_prompt = opts.negative;
  if (opts.seed !== null) parameters.seed = opts.seed;

  try {
    console.log("正在生成图像（模型: " + MODEL + "）...");
    const result = await request({ model: MODEL, input: { messages: [{ role: "user", content }] }, parameters });
    const choices = (result && result.output && result.output.choices) || [];
    if (!choices.length) {
      const code = result && result.code;
      const message = result && result.message;
      throw new Error(code ? code + ": " + message : "未返回结果: " + JSON.stringify(result).slice(0, 500));
    }
    const images = [];
    for (const c of choices) {
      const items = (c && c.message && c.message.content) || [];
      for (const x of items) if (x && x.image) images.push(x.image);
    }
    if (!images.length) throw new Error("响应中无图片: " + JSON.stringify(result).slice(0, 500));

    const outDir = path.resolve(opts.outDir || "生成图");
    fs.mkdirSync(outDir, { recursive: true });
    const ts = new Date().toISOString().replace(/[:.]/g, "-").slice(0, 19);
    const saved = [];
    for (let i = 0; i < images.length; i++) {
      const base = opts.name ? opts.name + (images.length > 1 ? "_" + (i + 1) : "") : ts + "_" + (i + 1);
      const dest = path.join(outDir, base + ".png");
      await download(images[i], dest);
      saved.push(dest);
    }
    console.log("生成完成，已保存 " + saved.length + " 张:");
    for (const s of saved) console.log("  " + s);
  } catch (err) {
    console.error("生图失败:\n" + friendlyError(err));
    process.exit(1);
  }
}

main();
