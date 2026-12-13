package reader;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.zip.*;
import java.util.regex.Pattern;

final class Snapshot {
    final Path base;
    final Set<Path> roots = new TreeSet<>();
    int count;
    long bytes;
    static final Set<String> skip = Set.of("node_modules",".git",".gradle",".idea",".repo",".source-reader","GlideReader","SourceReaderPlugin");
    static final Pattern pkg = Pattern.compile("(?m)^\\s*package\\s+([\\w.$]+)");
    Snapshot(Path base) { this.base = base; }

    void read(Path input, Runnable check) throws IOException {
        if (Files.isDirectory(input)) {
            Files.walkFileTree(input, new SimpleFileVisitor<Path>() {
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    check.run();
                    return !dir.equals(input) && (dir.startsWith(base) || skip.contains(dir.getFileName().toString()))
                        ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
                }
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    check.run();
                    if (file.toString().matches(".*/src/[^/]+/resources/.*")) return FileVisitResult.CONTINUE;
                    if (attrs.isRegularFile() && source(file.toString()))
                        try (InputStream in = Files.newInputStream(file)) { copy(input.relativize(file).toString(), in); }
                    return FileVisitResult.CONTINUE;
                }
            });
        } else {
            try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(input))) {
                for (ZipEntry e; (e = zip.getNextEntry()) != null;) {
                    check.run();
                    if (!e.isDirectory() && source(e.getName())) copy(e.getName(), zip);
                }
            }
        }
        if (count == 0) throw new IOException("未找到 .java 或 .kt 文件，请选择源码目录或源码包。");
        if (roots.size()>1 && roots.stream().anyMatch(p -> p.endsWith("src/main/java") || p.endsWith("src/main/kotlin")))
            roots.remove(base);
        Set<Path> all = new HashSet<>(roots);
        roots.removeIf(r -> {
            for (Path p = r.getParent(); p != null; p = p.getParent())
                if (all.contains(p)) return true;
            return false;
        });
    }

    static boolean source(String s) { return s.endsWith(".java") || s.endsWith(".kt"); }

    void copy(String name, InputStream in) throws IOException {
        Path file = base.resolve(name).normalize();
        if (!file.startsWith(base) || Path.of(name).isAbsolute() || name.contains("\\"))
            throw new IOException("非法路径 " + name);
        byte[] data = in.readNBytes(16*1024*1024+1);
        if (data.length > 16*1024*1024 || (bytes += data.length) > 1024L*1024*1024 || ++count > 100000)
            throw new IOException("源码过大，请分目录导入。");
        Files.createDirectories(file.getParent());
        Files.write(file, data, StandardOpenOption.CREATE_NEW);
        Path root = file.getParent();
        for (Path p = root; !p.equals(base); p = p.getParent()) {
            if (Set.of("java","kotlin").contains(p.getFileName().toString()) &&
                p.getParent().getParent() != null && p.getParent().getParent().endsWith("src")) {
                roots.add(p);
                return;
            }
        }
        var match = pkg.matcher(new String(data, java.nio.charset.StandardCharsets.UTF_8));
        if (match.find()) {
            Path suffix = Path.of(match.group(1).replace('.', '/'));
            if (base.relativize(root).endsWith(suffix))
                for (int i=0;i<suffix.getNameCount();i++) root=root.getParent();
            else root=file.getParent();
        } else if (file.getFileName().toString().equals("module-info.java")) root=base;
        roots.add(root);
    }
}
