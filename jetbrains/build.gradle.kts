plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.0.21"
    id("org.jetbrains.intellij.platform") version "2.2.1"
}

group = "com.tokenlens"
version = "0.2.0"

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

dependencies {
    // Java 版 tiktoken,支持 o200k_base / cl100k_base
    implementation("com.knuddels:jtokkit:1.1.0")
    intellijPlatform {
        // 针对 GoLand 开发;改成 intellijIdeaCommunity("2024.2") 可面向 IDEA
        goland("2024.2")
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "TokenLens"
        ideaVersion {
            sinceBuild = "242"
            untilBuild = provider { null }
        }
    }
}

kotlin { jvmToolchain(17) }

// ── 自动化发布配置:全部从环境变量读取,由 GitHub Actions 注入 ──
intellijPlatform {
    publishing {
        token = providers.environmentVariable("JETBRAINS_PUBLISH_TOKEN")
    }
    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }
}
