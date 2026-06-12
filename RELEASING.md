# 发布指南(RELEASING)

本仓库通过 GitHub Actions 实现一键发布:**推送一个 `v*` 形式的 tag**,
自动完成 VSCode 扩展发布(VS Marketplace + Open VSX)、JetBrains 插件
发布(JetBrains Marketplace),并创建附带产物的 GitHub Release。

```bash
# 发版三步曲
# 1. 同步修改两端版本号:vscode/package.json 与 jetbrains/build.gradle.kts 的 version
# 2. 提交后打 tag(必须与 package.json 版本一致,workflow 会校验)
git tag v0.2.0
# 3. 推送 tag,剩下交给 Actions
git push origin v0.2.0
```

---

## 一、必须配置的 GitHub Secrets

进入仓库 **Settings → Secrets and variables → Actions → New repository secret**,逐项添加:

### 1. `VSCE_PAT` —— VS Marketplace 发布令牌(必需)

1. 先创建发布者:访问 https://marketplace.visualstudio.com/manage ,
   用 Microsoft 账号登录,**Create publisher**,记下 publisher ID。
2. 把 `vscode/package.json` 里的 `"publisher": "local-user"` 改成你的 publisher ID。
3. 生成令牌:访问 https://dev.azure.com → 右上角 User settings →
   **Personal Access Tokens** → New Token:
   - Organization 选 **All accessible organizations**(重要,否则发布会 401)
   - Scopes 选 **Custom defined → Marketplace → Manage**
4. 把生成的 token 存为 Secret `VSCE_PAT`。

> 注意:Azure PAT 最长有效期一年,过期后发布会失败,记得续期并更新 Secret。

### 2. `JETBRAINS_PUBLISH_TOKEN` —— JetBrains Marketplace 令牌(必需)

1. 访问 https://plugins.jetbrains.com → 登录 → 右上角头像 → **My Tokens**
   → Generate Token,存为 Secret `JETBRAINS_PUBLISH_TOKEN`。
2. ⚠️ **首个版本必须手动上传**:JetBrains 规定新插件要先在网页上
   Upload plugin 创建插件页(并通过约 1–2 个工作日的人工审核),
   之后 `publishPlugin` 才能自动更新版本。首发流程:
   本地 `./gradlew buildPlugin` → 把 `build/distributions/*.zip`
   手动传到 Marketplace → 审核通过后,后续 tag 全自动。

### 3. JetBrains 插件签名三件套(强烈建议)

Marketplace 要求第三方插件签名。生成密钥:

```bash
# 生成私钥(会要求设置密码)
openssl genpkey -aes-256-cbc -algorithm RSA -out private.pem -pkeyopt rsa_keygen_bits:4096
# 生成自签证书链
openssl req -key private.pem -new -x509 -days 3650 -out chain.crt
```

| Secret 名 | 内容 |
|---|---|
| `JB_PRIVATE_KEY` | `private.pem` 的完整文本内容 |
| `JB_CERTIFICATE_CHAIN` | `chain.crt` 的完整文本内容 |
| `JB_PRIVATE_KEY_PASSWORD` | 生成私钥时设置的密码 |

不配这三项的话 `publishPlugin` 会跳过签名,部分情况下 Marketplace 会拒收。

## 二、可选配置

### `OVSX_PAT` —— Open VSX 令牌(可选但推荐)

Open VSX 是 VSCodium、Gitpod、code-server 等开源编辑器使用的扩展商店,
开源项目顺手发一份覆盖面更广:

1. 访问 https://open-vsx.org → GitHub 登录 → Settings →
   **Access Tokens** → Generate New Token。
2. 还需先在 https://open-vsx.org/user-settings/namespaces 申请与
   publisher 同名的 namespace。
3. 存为 Secret `OVSX_PAT`。**不配置则该步骤自动跳过**,不会导致发布失败。

### `GITHUB_TOKEN`

无需配置,Actions 自动注入,用于创建 GitHub Release
(workflow 已声明 `permissions: contents: write`)。

## 三、首次推仓库前的检查清单

- [ ] `vscode/package.json`:`publisher` 改为你的 ID;`repository` 字段
      填仓库地址(vsce 强制要求),例如:
      ```json
      "repository": { "type": "git", "url": "https://github.com/<你>/tokenlens" }
      ```
- [ ] `jetbrains/plugin.xml`:`<vendor>` 改为你的名字/邮箱/主页
- [ ] `jetbrains/` 下生成并提交 Gradle Wrapper(Actions 依赖它):
      ```bash
      cd jetbrains && gradle wrapper --gradle-version 8.10
      git add gradlew gradlew.bat gradle/
      ```
- [ ] 根目录 LICENSE 已就位(MIT),`vsce` 的 `--skip-license`
      参数可在补充 `vscode/LICENSE` 后移除
- [ ] 完成上文 Secrets 配置
- [ ] JetBrains 首版手动上传并通过审核

## 四、发布流水线概览

```
git push origin v0.2.0
        │
        ├─► vscode job:     校验版本号 → npm ci → esbuild → vsce package
        │                   → vsce publish(VS Marketplace)
        │                   → ovsx publish(Open VSX,可选)
        │
        ├─► jetbrains job:  gradlew buildPlugin → 签名 → publishPlugin
        │                   (JetBrains Marketplace)
        │
        └─► github-release: 收集两端产物 → 创建 GitHub Release
                            (自动生成 changelog)
```

## 五、常见故障排查

| 现象 | 原因 |
|---|---|
| vsce publish 返回 401 | PAT 的 Organization 没选 All accessible organizations,或已过期 |
| vsce 报 publisher 不匹配 | package.json 的 publisher ≠ PAT 所属发布者 |
| publishPlugin 报 plugin not found | 首版未手动上传,见上文 |
| Release job 版本校验失败 | tag 与 package.json 版本不一致,重打 tag |
| jetbrains job 找不到 gradlew | 忘记提交 Gradle Wrapper |
