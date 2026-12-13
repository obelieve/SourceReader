package reader;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileChooser.*;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.progress.*;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import java.nio.file.*;
import java.util.UUID;

public final class Add extends AnAction {
    static final Path HOME = Path.of(System.getProperty("user.home"),".source-reader");
    public void actionPerformed(AnActionEvent event) {
        var project = event.getProject();
        if (project == null) return;
        var descriptor = new FileChooserDescriptor(true,true,true,false,false,false);
        descriptor.setTitle("选择源码目录、sources.jar 或 ZIP");
        var selected = FileChooser.chooseFile(descriptor,project,null);
        if (selected == null) return;
        Path input = Path.of(selected.getPath());
        String name = "Reader-" + selected.getName().replaceAll("[^\\p{L}0-9_-]","_")
            + "-" + UUID.randomUUID().toString().substring(0,8);
        Path dir = HOME.resolve(name);
        Snapshot snapshot = new Snapshot(dir.resolve("src"));
        new Task.Backgroundable(project,"SourceReaderPlugin · 导入源码",true) {
            public void run(ProgressIndicator indicator) {
                try {
                    Files.createDirectories(HOME);
                    Files.createDirectory(dir);
                    snapshot.read(input, indicator::checkCanceled);
                    var root = LocalFileSystem.getInstance().refreshAndFindFileByPath(snapshot.base.toString());
                    if (root == null) throw new java.io.IOException("无法加载源码目录");
                    root.refresh(false,true);
                } catch (java.io.IOException ex) { throw new RuntimeException(ex.getMessage(),ex); }
            }
            public void onThrowable(Throwable t) {
                Messages.showErrorDialog(project,String.valueOf(t.getMessage()),"SourceReaderPlugin");
            }
            public void onSuccess() {
                if (project.isDisposed()) return;
                try {
                    ApplicationManager.getApplication().runWriteAction(() -> {
                        var manager = ModuleManager.getInstance(project);
                        var module = manager.newModule(dir.resolve(name+".iml").toString(),"JAVA_MODULE");
                        try {
                            var model = ModuleRootManager.getInstance(module).getModifiableModel();
                            try {
                                model.inheritSdk();
                                var content = model.addContentEntry("file://" + snapshot.base);
                                for (Path path : snapshot.roots) content.addSourceFolder("file://" + path,false);
                                model.commit();
                            } finally { if (!model.isDisposed()) model.dispose(); }
                        } catch (RuntimeException ex) { manager.disposeModule(module); throw ex; }
                    });
                } catch (RuntimeException ex) { onThrowable(ex); return; }
                Messages.showInfoMessage(project,"已添加 " + snapshot.count + " 个文件。切换到 Project 视图，等待索引完成。\n"
                    + name + "\n源码快照保存在 " + dir,"SourceReaderPlugin");
            }
        }.queue();
    }
}
