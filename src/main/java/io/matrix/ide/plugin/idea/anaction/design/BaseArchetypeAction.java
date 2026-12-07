package io.matrix.ide.plugin.idea.anaction.design;

import cn.hutool.core.collection.CollUtil;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.CaretModel;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.util.PsiTreeUtil;
import io.matrix.avro.Schema;
import io.matrix.ide.plugin.MatrixClassNames;
import io.matrix.ide.plugin.domain.codegen.chooser.BaseChooser;
import io.matrix.ide.plugin.domain.project.MtProjectService;
import io.matrix.ide.plugin.idea.anaction.BaseMatrixAction;
import io.matrix.ide.plugin.psi.PsiMetaMapper;
import io.matrix.ide.plugin.template.CustomGenerateInfo;
import io.matrix.ide.plugin.template.GenerateByTemplateUtil;
import io.matrix.idl.convert.MdModelConvertor;
import io.matrix.idl.convert.Result;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.model.MdBlueprint;
import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.archetype.MdAction;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;

@EqualsAndHashCode(callSuper = false, of = {"actionId"})
public abstract class BaseArchetypeAction extends BaseMatrixAction {
    protected static final Logger LOG = Logger.getInstance(BaseArchetypeAction.class);
    protected final ActionManager actionManager;
    protected final ActionType actionType;
    protected final MdAction action;
    protected final BaseChooser chooser;
    @Getter
    protected final String actionId;

    public BaseArchetypeAction(MdAction action) {
        super(action.getDescription(), action.getDescription(), null);
        this.actionManager = ActionManager.getInstance();
        this.actionType = ActionType.of(action.getActionType());
        this.chooser = new ComplexChooser(ActionTarget.of(action.getTarget()));
        this.actionId = action.getName();
        this.action = action;
        this.addToActionGroup();
    }

    private void addToActionGroup() {
        AnAction anAction = actionManager.getAction(actionType.getGroupId());
        if (anAction instanceof DefaultActionGroup actionGroup) {
            actionGroup.add(this);
        }
    }

    protected static PsiElement getElement(@NotNull Editor editor, @NotNull PsiFile file) {
        CaretModel caretModel = editor.getCaretModel();
        int position = caretModel.getOffset();
        return file.findElementAt(position);
    }

    @Override
    public void update(@NotNull AnActionEvent evt) {
        Project project = evt.getProject();
        PsiFile psiFile = null;
        Editor editor = evt.getData(CommonDataKeys.EDITOR);
        if (editor == null) {
            psiFile = evt.getData(CommonDataKeys.PSI_FILE);
        } else {
            psiFile = PsiDocumentManager.getInstance(project).getPsiFile(editor.getDocument());
        }
        PsiElement element = getElement(editor, psiFile);
        boolean available = chooser.isAvailable(project, editor, element);
        evt.getPresentation().setEnabled(project != null && available);
    }

    @Override
    public void doAction(@NotNull AnActionEvent evt, @NotNull Project project) {
        Metadata metadata = chooser.getChosenMetadata();
        if (metadata == null) {
            return;
        }

//        // 收集参数
//        Map<String, Object> params = collectParams(project);
//        if (params == null) {
//            return; // 用户取消了操作
//        }
//
//        // 将参数添加到元数据中
//        metadata.addAllExtAttr(params);

        PsiElement psiElement = chooser.getTargetElement();
        MdBlueprint blueprint = genBlueprint(project, psiElement, metadata);
        if (blueprint == null) {
            return;
        }
        execute(project, metadata, blueprint);
    }

    protected MdBlueprint genBlueprint(Project project, PsiElement psiElement, Metadata metadata) {
        MtProjectService projectService = project.getService(MtProjectService.class);
        if (null == action.getTemplateRef()) {
            return null;
        }
        String templateText = projectService.getTemplateText(action.getTemplateRef());
        CustomGenerateInfo info = new CustomGenerateInfo<>(project, metadata, templateText);
        String idlScript = GenerateByTemplateUtil.evaluate(info);
        MdModelParser parser = new MdModelParser();
        MdBlueprint blueprint = null;
        if (psiElement instanceof PsiClass psiClass) {
            Schema schema = PsiMetaMapper.toSchema(psiClass);
            blueprint = parser.parseJoined(idlScript, schema);
        } else if (metadata instanceof MdBlueprint mdBlueprint) {
            Collection<Schema> schemas = MdModelParser.getSchemas(mdBlueprint);
            if (schemas == null) {
                MdModelConvertor convertor = new MdModelConvertor();
                Result result = convertor.convert(mdBlueprint);
                schemas = result.getElementsByType(Schema.class);
            }
            Schema[] array = schemas.toArray(new Schema[0]);
            blueprint = parser.parseJoined(idlScript, array);
            // 从Idl脚本进行处理时，需要合并Idl中的元数据
            blueprint = parser.merge(blueprint, mdBlueprint);
        }
        if (blueprint != null) {
            String namespace = (String) info.getCtxProperty("basePackage");
            blueprint.setNamespace(namespace);
            projectService.injectArchetype(blueprint);
        }
        return blueprint;
    }

    protected abstract void execute(Project project, Metadata metadata, MdBlueprint blueprint);

    static class ComplexChooser extends BaseChooser {
        private final ActionTarget target;

        ComplexChooser(ActionTarget target) {
            this.target = target;
        }

        @Override
        public ChooseContext preProcess(Project project, Editor editor, PsiElement element) {
            ChooseContext context = new ChooseContext(project, editor);
            if (target.isJava()) {
                PsiClass clazz = PsiTreeUtil.getParentOfType(element, PsiClass.class);
                if (clazz != null) {
                    context.setTargetElement(clazz);
                    context.setAvailable(isMatch(clazz, target.getKinds()));
                }
            }
            if (target.isAvdl()) {
                PsiFile psiFile = PsiTreeUtil.getParentOfType(element, PsiFile.class);
                if (psiFile != null) {
                    context.setTargetElement(psiFile);
                    context.setAvailable(psiFile.getName().endsWith(".avdl"));
                }
            }
            return context;
        }

        private boolean isMatch(PsiClass clazz, List<MdKind> kinds) {
            return kinds.stream().anyMatch(kind -> isMatch(clazz, kind));
        }

        private boolean isMatch(PsiClass clazz, MdKind kind) {
            List<String> annoClassNames = MatrixClassNames.ofAnnotation(kind);
            if (annoClassNames == null) {
                return false;
            }
            List<PsiAnnotation> annotations = PsiMetaMapper.getAnnotations(clazz, annoClassNames);
            if (CollUtil.isEmpty(annotations)) {
                return false;
            }
            return true;
        }

        @Override
        public Metadata getChosenMetadata() {
            if (target.isJava()) {
                return super.getChosenMetadata();
            }
            if (target.isAvdl()) {
                return super.getChosenMetadata();
            }
            return null;
        }

        private Metadata loadFormMdl() {
            // TODO 获取元数据
            return null;
        }
    }
}
