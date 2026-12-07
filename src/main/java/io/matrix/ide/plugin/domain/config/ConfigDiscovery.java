package io.matrix.ide.plugin.domain.config;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/7/1
 * @description 描述
 */
public class ConfigDiscovery {

    public static ConfigDiscovery getInstance() {
        return ApplicationManager.getApplication().getService(ConfigDiscovery.class);
    }

    public boolean getBooleanProperty(@NotNull ConfigKey configKey, @NotNull PsiClass psiClass) {
        return false;
    }

    public String getStringProperty(@NotNull ConfigKey configKey, @NotNull PsiClass psiClass) {
        return null;
    }

    @Nullable
    private static PsiFile calculatePsiFile(@NotNull PsiClass psiClass) {
        PsiFile psiFile = psiClass.getContainingFile();
        if (psiFile != null) {
            psiFile = psiFile.getOriginalFile();
        }
        return psiFile;
    }
}
