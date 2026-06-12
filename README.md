<p align="center"><img src="vscode/icon.png" width="110" alt="TokenLens"/></p>
<h1 align="center">TokenLens</h1>
<p align="center"><b>选中即透视 · See your tokens at a glance</b></p>
<p align="center">选中一段文本,状态栏实时显示它的 LLM token 数。<br/>
Select text, see its LLM token count in the status bar — for VSCode & JetBrains IDEs.</p>

---

字符数 ≠ token 数:`hello world` 是 11 个字符、2 个 token;13 个汉字
在 o200k 词表下是 8 个 token,在 cl100k 下却是 12 个。写 Prompt、控
上下文预算、估 API 费用时,TokenLens 让你不用再复制到网页分词器。

## 支持平台

| 平台 | 目录 | 状态 |
|---|---|---|
| VSCode | [`vscode/`](vscode/) | ✅ 选区计数 / 词表切换 / 整文件统计 |
| GoLand / IntelliJ 全家桶 | [`jetbrains/`](jetbrains/) | ✅ 同等功能 |

两端均支持 `o200k_base`(GPT-4o/4.1)与 `cl100k_base`(GPT-4/3.5),
点击状态栏项即可切换;多光标多选区自动合并;150ms 防抖。

> ⚠️ 词表为 tiktoken 兼容实现,对 OpenAI 模型精确;对 Claude / Gemini /
> 开源模型为数量级近似(通常 ±10–20%)。

## 安装

- **VSCode**:Marketplace 搜索 TokenLens,或从
  [Releases](../../releases) 下载 `.vsix` 后 `code --install-extension`
- **GoLand**:Plugins 商店搜索 TokenLens,或从 Releases 下载 zip 后
  Install Plugin from Disk

## 本地构建

```bash
# VSCode
cd vscode && npm ci && npm run build && npx @vscode/vsce package

# JetBrains
cd jetbrains && ./gradlew buildPlugin   # 产物在 build/distributions/
```

## 发布

推送 `v*` tag 即自动发布到 VS Marketplace、Open VSX 和
JetBrains Marketplace,详见 [RELEASING.md](RELEASING.md)。

## License

[MIT](LICENSE)
