# SourceReader

**English** | [简体中文](./README.md)

Import Java and Kotlin source folders, source JARs, or ZIP archives into an existing IntelliJ IDEA or Android Studio project. Each import creates a separate module you can search within the **Project** scope without building the original project.

## Installation and usage

1. Build `SourceReader.zip` using the instructions below.
2. Go to **Settings → Plugins → ⚙ → Install Plugin from Disk**, select the ZIP, and restart the IDE if prompted.
3. Open a project and choose **Tools → SourceReader → 添加源码目录或 Sources JAR** (Add source folder or sources JAR). Select a folder or archive.
4. In the **Project** view, expand the module whose name starts with `Reader-`. Wait for indexing to finish before searching for usages.
5. To detach a module, choose **Tools → SourceReader → 移除阅读模块** (Remove reader module).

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

## License

SourceReader is licensed under the [Apache License 2.0](./LICENSE).
