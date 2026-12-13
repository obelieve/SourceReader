# SourceReaderPlugin

**English** | [简体中文](./README.zh-CN.md)

Import Java and Kotlin source folders, source JARs, or ZIP archives into an existing IntelliJ IDEA or Android Studio project. Each import creates a separate module you can search within the **Project** scope without building the original project.

## Installation and usage

1. Build `SourceReaderPlugin.zip` using the instructions below.
2. Go to **Settings → Plugins → ⚙ → Install Plugin from Disk**, select the ZIP, and restart the IDE if prompted.
3. Open a project and choose **Tools → SourceReaderPlugin → 添加源码目录或 Sources JAR** (Add source folder or sources JAR). Select a folder or archive.
4. In the **Project** view, expand the module whose name starts with `Reader-`. Wait for indexing to finish before searching for usages.
5. To detach a module, choose **Tools → SourceReaderPlugin → 移除阅读模块** (Remove reader module).

## Build and test

You need JDK 17 or later, Bash, zip, and a local IDE installation. Run one of the following commands from the repository root.

```bash
# Default Android Studio installation on macOS
bash build.sh

# Alternatively, specify an application directory containing Contents/lib
bash build.sh "/Applications/IntelliJ IDEA CE.app"
```

Run the standalone tests after building.

```bash
javac -cp build/classes -d build/check Check.java
java -cp build/classes:build/check reader.Check
```

The tests cover source root detection, archive imports, and rejection of paths outside the destination directory. Verify menus and code navigation separately in the IDE.

## Limitations

- Each import copies the source files to `~/.source-reader/`. Reimport after switching branches in the original repository. Removing a module leaves its snapshot on disk.
- The plugin does not resolve Maven or Gradle dependencies. Missing dependencies and duplicate class names can affect Find Usages and navigation.
- Use a dedicated reading project to avoid conflicts with classes in your application.

## Publishing to JetBrains Marketplace

Before the first release, review the plugin ID, version, vendor (currently the placeholder `Local Tools`), and description in `resources/META-INF/plugin.xml`. Submit the first ZIP through the JetBrains Marketplace website and provide the requested license and vendor details. Keep the plugin ID unchanged after publication.

Subsequent releases use the [Marketplace upload API](https://plugins.jetbrains.com/docs/marketplace/plugin-upload.html).

1. Create a token under **My Tokens** in your Marketplace profile. In your GitHub repository, go to **Settings → Secrets and variables → Actions** and add a repository secret named `PUBLISH_TOKEN`. Keep the token out of source control.
2. Update the version in `plugin.xml`, then build and test the plugin. For version `1.0.1`, create a GitHub Release tagged `v1.0.1` and attach `SourceReaderPlugin.zip`.
3. Open **GitHub Actions → Publish to JetBrains Marketplace → Run workflow**. Select the trusted `main` branch and enter the version without the leading `v`. The workflow defaults to the custom `beta` channel. Select `stable` to omit the channel parameter and publish to the default release channel. Pushing commits does not trigger publication.
4. Run `bash publish.sh beta 1.0.1 --check` to verify the ZIP's plugin ID and version offline. Uploading requires a Marketplace account with permission to update the plugin.
