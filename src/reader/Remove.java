package reader;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.ui.Messages;
import java.util.Arrays;

public final class Remove extends AnAction {
    public void actionPerformed(AnActionEvent e) {
        var project = e.getProject();
        if (project == null) return;
        var manager = ModuleManager.getInstance(project);
        var names = Arrays.stream(manager.getModules())
            .filter(m -> m.getName().startsWith("Reader-") && m.getModuleFilePath().startsWith(Add.HOME + "/"))
            .map(m -> m.getName()).sorted().toArray(String[]::new);
        if (names.length == 0) {
            Messages.showInfoMessage(project,"当前项目没有阅读模块。","SourceReaderPlugin");
            return;
        }
        int i = Messages.showChooseDialog(project,"从当前工程移除模块，保留磁盘快照。","SourceReaderPlugin",
            Messages.getQuestionIcon(),names,names[0]);
        if (i < 0) return;
        var module = manager.findModuleByName(names[i]);
        if (module != null) ApplicationManager.getApplication().runWriteAction(() -> { manager.disposeModule(module); });
    }
}
