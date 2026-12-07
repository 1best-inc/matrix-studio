package io.matrix.ide.plugin.idea.anaction.create;

import com.intellij.codeInsight.daemon.JavaErrorBundle;
import com.intellij.codeInsight.daemon.impl.analysis.HighlightClassUtil;
import com.intellij.ide.actions.CreateClassAction;
import com.intellij.ide.actions.CreateFileFromTemplateDialog;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.InputValidatorEx;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.pom.java.LanguageLevel;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiNameHelper;
import com.intellij.psi.util.PsiUtil;
import com.intellij.util.PlatformIcons;
import io.matrix.ide.plugin.MatrixBundle;
import io.matrix.model.file.*;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class NewMatrixClassAction extends CreateClassAction {

    @Override
    protected void buildDialog(final Project project, PsiDirectory directory, CreateFileFromTemplateDialog.Builder builder) {
        builder.setTitle(MatrixBundle.message("action.create.new.class"));

        // 使用枚举添加模板
        for (CreateTemplate template : CreateTemplate.values()) {
            builder.addKind(template.getKind(), template.getIcon(), template.getTemplateName());
        }

        LanguageLevel level = PsiUtil.getLanguageLevel(directory);
        builder.setValidator(new InputValidatorEx() {
            @Override
            public String getErrorText(String inputString) {
                if (inputString.length() > 0 && !PsiNameHelper.getInstance(project).isQualifiedName(inputString)) {
                    return JavaErrorBundle.message("create.class.action.this.not.valid.java.qualified.name");
                }
                String shortName = StringUtil.getShortName(inputString);
                if (HighlightClassUtil.isRestrictedIdentifier(shortName, level)) {
                    return JavaErrorBundle.message("restricted.identifier", shortName);
                }
                return null;
            }

            @Override
            public boolean checkInput(String inputString) {
                return true;
            }

            @Override
            public boolean canClose(String inputString) {
                return !StringUtil.isEmptyOrSpaces(inputString) && getErrorText(inputString) == null;
            }
        });
    }


    @Override
    protected @Nullable PsiClass createFile(String name, String templateName, PsiDirectory dir) {
        PsiClass file = super.createFile(name, templateName, dir);
        setupJdk(dir, file);
        return file;
    }

    enum CreateTemplate {
        COMMAND("Command", PlatformIcons.CLASS_ICON, "Matrix Command", new MdCompileUnit()),
        QUERY("Query", PlatformIcons.CLASS_ICON, "Matrix Query", new MdCompileUnit()),
        DOMAIN_SERVICE("DomainService", PlatformIcons.CLASS_ICON, "Matrix DomainService", new MdDomainService()),
        DOMAIN_OBJECT("DomainObject", PlatformIcons.CLASS_ICON, "Matrix DomainObject", new MdDomainObject()),
        BIZ_CAPACITY_SERVICE("BizCapacityService", PlatformIcons.INTERFACE_ICON, "Matrix BizCapacityService", new MdBizCapacityService()),
        APPLICATION_SERVICE("ApplicationService", PlatformIcons.CLASS_ICON, "Matrix ApplicationService", new MdApplicationService()),
        DOMAIN_EVENT_CONSUMER("DomainEventConsumer", PlatformIcons.CLASS_ICON, "Matrix DomainEventConsumer", new MdDomainEventConsumer()),;

        private final String kind;
        private final Icon icon;
        private final String templateName;
        private final MdFile mdFile;

        CreateTemplate(String kind, Icon icon, String templateName, MdFile mdFile) {
            this.kind = kind;
            this.icon = icon;
            this.templateName = templateName;
            this.mdFile = mdFile;
        }

        public String getKind() {
            return kind;
        }

        public Icon getIcon() {
            return icon;
        }

        public String getTemplateName() {
            return templateName;
        }

        public MdFile getMdFile() {
            return mdFile;
        }

        public static CreateTemplate byTemplate(String templateName) {
            for (CreateTemplate template : values()) {
                if (template.getTemplateName().equals(templateName)) {
                    return template;
                }
            }
            return null;
        }
    }
}
