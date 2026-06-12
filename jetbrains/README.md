# TokenLens for GoLand / JetBrains IDEs

VSCode 版 TokenLens 的 JetBrains 移植:选中文本,状态栏显示
`Tokens: N (o200k)`,点击切换 o200k_base ↔ cl100k_base。

## 构建(需要本地联网,首次会下载 GoLand SDK)
```bash
./gradlew buildPlugin        # 产物在 build/distributions/tokenlens-0.2.0.zip
./gradlew runIde             # 起一个沙箱 GoLand 调试
```
没有 gradlew?装好 Gradle 后先跑 `gradle wrapper --gradle-version 8.10`。

## 安装
GoLand → Settings → Plugins → ⚙ → Install Plugin from Disk →
选 build/distributions 下的 zip。

## 适配其他 JetBrains IDE
插件只依赖 platform API,把 build.gradle.kts 里的
`goland("2024.2")` 换成 `intellijIdeaCommunity("2024.2")` /
`pycharmCommunity(...)` 等即可。

## 技术要点
- 分词:JTokkit(Java 版 tiktoken),`countTokens` 不构建完整
  token 数组,比 encode 更省内存
- 选区监听:EditorFactory 的 eventMulticaster,150ms Alarm 防抖
- 多光标:遍历 allCarets 合并 selectedText
