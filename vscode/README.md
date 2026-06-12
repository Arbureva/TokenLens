<p align="center"><img src="icon.png" width="110" alt="TokenLens logo"/></p>

<h1 align="center">TokenLens</h1>
<p align="center"><b>选中即透视 —— 状态栏实时显示选区的 LLM token 数</b></p>

---

字符数 ≠ token 数。LLM 用 BPE 分词:`hello world` 是 11 个字符却只有
2 个 token;「你好,世界!这是一个测试。」13 个汉字在 o200k 词表下是
8 个 token、cl100k 下却是 12 个。VSCode 原生状态栏的「已选择 N」只数
字符,估不准也换不掉算法 —— TokenLens 补上这块。

## ✨ 功能

| 功能 | 说明 |
|---|---|
| 选区实时计数 | 选中文本,右下角立即显示 `Tokens: N (o200k)`,150ms 防抖不卡顿 |
| 多光标多选区 | `Alt+Click` 多处选择,自动合并计数 |
| 词表切换 | 点击状态栏项,在 o200k_base ↔ cl100k_base 间切换 |
| 悬停详情 | 字符数(Unicode 码点)、Token/字符比、当前词表 |
| 整文件统计 | 命令面板 → `TokenLens: 统计整个文件的 token 数` |
| 大文件保护 | 超过 `tokenlens.maxChars`(默认 200 万字符)自动跳过,可调 |

## 🎯 典型用例

**1. 写 Prompt 时控制长度。** System prompt 写到一半,想知道现在多少
token 了?全选一看,3,847 / 预算 4,000,该删了。

**2. 估算 API 成本。** 要批量处理 1 万条客服记录,选中一条典型样本看
token 数,乘以单价和条数,预算立刻有谱。

**3. 上下文窗口装箱。** 往 8K 窗口里塞几段参考文档?逐段选中看大小,
像装行李一样规划哪段放哪段砍。

**4. RAG 切块调参。** chunk_size 设 512 token 合适吗?选中一个 chunk
的实际文本验证切块器的输出是否符合预期。

**5. 中英混排文案评估。** 同样意思,中文版和英文版哪个更省 token?
分别选中对比,o200k 下中文经常比你想象的便宜。

## 📦 安装

```bash
code --install-extension tokenlens-0.2.0.vsix
```

或扩展面板右上角 `…` → **Install from VSIX**。

## ⚙️ 设置

```jsonc
{
  "tokenlens.encoding": "o200k_base", // 或 "cl100k_base"
  "tokenlens.maxChars": 2000000
}
```

## ⚠️ 已知边界

- 词表为 tiktoken 兼容实现,对 **OpenAI 模型精确**;对 Claude、Gemini、
  Llama 等其他分词器仅为数量级近似(通常 ±10–20%)。
- 计数对象是纯文本,不含 chat 模板的角色标记等额外 token
  (每条消息一般另加 3–4 个)。

## 🛠 二次开发

核心只有一个文件 `src/extension.js`。想加新词表?在 `ENCODERS`
映射里加一行即可。`npm run build` 打包,`npx vsce package` 出 vsix。

MIT License
