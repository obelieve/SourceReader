# SourceReaderPlugin 源码阅读插件

[English](./README.md) | **简体中文**

在 IntelliJ IDEA 或 Android Studio 的现有项目中，将 Java、Kotlin 源码目录、源码 JAR 或 ZIP 导入为独立模块，方便在 Project 范围内搜索和阅读。无需构建被阅读的工程。

## 安装与使用

1. 按下方步骤生成 `SourceReaderPlugin.zip`。
2. 打开 Settings → Plugins → 齿轮菜单 → Install Plugin from Disk，选择 ZIP，按提示重启。
3. 打开一个项目，在 Tools → SourceReaderPlugin → 添加源码目录或 Sources JAR 中选择输入。
4. 在 Project 视图展开 Reader 开头的模块，等待 IDE 索引完成。
5. 如需解除关联，使用 Tools → SourceReaderPlugin → 移除阅读模块。

## 构建与测试

需要 JDK 17 或更高版本、Bash、zip 和本地 IDE。默认使用 macOS 的 Android Studio。

```bash
bash build.sh
# 使用其他安装路径时，传入包含 Contents/lib 的应用目录
bash build.sh "/Applications/IntelliJ IDEA CE.app"
```

任选上面一条构建命令后，运行独立测试。

```bash
javac -cp build/classes -d build/check Check.java
java -cp build/classes:build/check reader.Check
```

测试覆盖本地源码根识别、源码包导入和越界路径拒绝。IDE 中的菜单和导航需另行验证。

## 使用限制

- 导入时复制源码到 `~/.source-reader/`。切换原仓库分支后需重新导入。移除模块会保留磁盘快照。
- 不自动解析 Maven 或 Gradle 依赖。缺失依赖或同名类可能影响引用搜索与跳转。
- 建议使用独立阅读项目，避免与业务工程的同名类冲突。

## JetBrains Marketplace 发布

首次上架前，确认 resources/META-INF/plugin.xml 中的插件 ID、版本、发布者（当前占位名 Local Tools）和介绍。使用自己的 JetBrains Marketplace 账号在网页提交首个 ZIP，按页面要求填写许可和发布者信息。发布后保持插件 ID 不变。

后续更新使用 [Marketplace 上传 API](https://plugins.jetbrains.com/docs/marketplace/plugin-upload.html)。

1. 在 Marketplace 个人资料的 My Tokens 创建令牌，在 GitHub 仓库 Settings → Secrets and variables → Actions 添加仓库密钥 `PUBLISH_TOKEN`。不要把令牌写进代码。
2. 更新 plugin.xml 版本并构建、测试。例如版本 `1.0.1` 对应 GitHub Release 标签 `v1.0.1`，将 `SourceReaderPlugin.zip` 作为附件上传到该 Release。
3. 在 GitHub Actions → Publish to JetBrains Marketplace → Run workflow 选择受信任的 main 分支，输入不带 v 的版本号。默认 beta 为自定义测试渠道，stable 省略 channel 参数，提交到默认正式渠道。推送代码不会自动发布。
4. 本地可运行 `bash publish.sh beta 1.0.1 --check` 校验 ZIP 的 ID 和版本，不会联网。实际上传还需要 Marketplace 账号具有插件更新权限。
