package reader;
import java.nio.file.*;
import java.util.zip.*;
class Check {
 public static void main(String[] args) throws Exception {
  Path dir=Files.createTempDirectory("reader-check");
  Path repo=dir.resolve("example");
  Path root=Path.of("library/src/main/java");
  Path file=repo.resolve(root).resolve("demo/target/Example.java");
  Files.createDirectories(file.getParent());
  Files.writeString(file, "package demo.target; class Example {}");
  var snapshot=new Snapshot(dir.resolve("copy"));
  snapshot.read(repo,()->{});
  if (snapshot.count!=1 || !snapshot.roots.equals(java.util.Set.of(snapshot.base.resolve(root))))
   throw new AssertionError("Unexpected source roots: " + snapshot.roots);
  for (String entry : new String[]{"demo/Hello.kt","../escaped.java"}) {
   var jar=dir.resolve("sources.jar");
   try(var out=new ZipOutputStream(Files.newOutputStream(jar))){
    out.putNextEntry(new ZipEntry(entry)); out.write("package demo\nclass Hello".getBytes());
   }
   var s=new Snapshot(dir.resolve("archive"));
   try {s.read(jar,()->{}); if(entry.startsWith("..") || !s.roots.contains(s.base)) throw new AssertionError();}
   catch(java.io.IOException ex){if(!entry.startsWith("..") || Files.exists(dir.resolve("escaped.java"))) throw ex;}
  }
 }
}
