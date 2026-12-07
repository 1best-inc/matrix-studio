package io.matrix.ide.plugin.domain.codescan.convert;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.intellij.psi.*;
import io.matrix.annotation.MatrixAnnotations;
import io.matrix.ide.plugin.domain.codescan.model.GlobalScanContext;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.ide.plugin.psi.PsiAnnotationUtil;
import io.matrix.ide.plugin.psi.PsiIgnore;
import io.matrix.ide.plugin.psi.PsiMetaMapper;
import io.matrix.model.MdAnnotator;
import io.matrix.model.Metadata;
import io.matrix.model.StringExt;
import io.matrix.model.code.CodeInfoSpec;
import io.matrix.model.code.CodeInformation;
import io.matrix.model.element.MdAnnotation;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdFile;
import io.matrix.model.file.OriginType;
import io.matrix.model.module.MdModule;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public abstract class MdFileScanConverter<T extends MdFile> extends BaseScanConverter {

    @Override
    public void scan(ScanContext context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.init(context);
        this.beforeConverter(context);
        this.doConverter(context);
        this.afterConverter(context);
    }

    protected void init(ScanContext context) {
        Metadata existMeta = context.getCurrentMeta();
        if (null == existMeta) {
            T instance = createMetaInstance();
            context.setCurrentMeta(instance);
        }
        this.begin(context);
    }

    protected T createMetaInstance() {
        try {
            return getSupportClass().newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    protected abstract Class<T> getSupportClass();

    protected void begin(ScanContext context) {

    }

    protected void doConverter(@NotNull ScanContext context) {
        Intrinsics.checkNotNullParameter(context, "context");
        T meta = getMdFile(context);
        PsiClass psiClass = getPsiClass(context);
        convertSign(context, psiClass, meta);
        registerMeta(context, meta);
        convertMain(context, psiClass, meta);
        convertMember(context, psiClass, meta);
        finish(context, meta);
    }

    protected void convertSign(@NotNull ScanContext context, PsiClass psiClass, @NotNull MdFile meta) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(meta, "meta");
        String className = psiClass.getName();
        String metaName = context.getMetaName();
        PsiClass containingClass = psiClass.getContainingClass();
        String containingClassName = containingClass != null ? containingClass.getName() : null;
        String name = PsiMetaMapper.getMetaName(className, metaName, containingClassName);
        meta.setName(name);
        String qname = psiClass.getQualifiedName();
        meta.setNamespace(StringExt.guessPackage(qname));
        if (context.getScanModule() != null) {
            MdModule module = new MdModule();
            module.setName(context.getScanModule().getName());
            meta.setModule(module);
        }
    }

    protected void convertMain(@NotNull ScanContext context, PsiClass psiClass, @NotNull T meta) {
        List<PsiAnnotation> supportAnnotations = this.getSupportAnnotations(psiClass);
        if (CollUtil.isNotEmpty(supportAnnotations)) {
            runWithSupportAnnotations(context, meta, supportAnnotations);
        }
        List<String> validAnnotations = new ArrayList<>();
        Collections.addAll(validAnnotations, MatrixAnnotations.RECORD_ANNOTATIONS);
        Collections.addAll(validAnnotations, MatrixAnnotations.PROTOCOL_ANNOTATIONS);
        scanAnnotations(psiClass, meta, validAnnotations.toArray(new String[0]));

        CodeInfoSpec codeInfoSpec = PsiMetaMapper.toCodeInfoSpec(psiClass);
        meta.setCodeInformation(new CodeInformation(codeInfoSpec));
        meta.setOrigin(getOriginType(meta, psiClass, context));
        PsiMetaMapper.handleExtInfo(psiClass, meta);
    }

    protected void runWithSupportAnnotations(@NotNull ScanContext context, @NotNull T meta, @NotNull List<PsiAnnotation> psiAnnotations) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(meta, "meta");
        Intrinsics.checkNotNullParameter(psiAnnotations, "psiAnnotations");
        for (PsiAnnotation psiAnnotation : psiAnnotations) {
            runWithSupportAnnotation(context, meta, psiAnnotation);
        }
    }

    protected void runWithSupportAnnotation(@NotNull ScanContext context, @NotNull T meta, PsiAnnotation psiAnnotation) {
        String name = meta.getName();
        String displayName = PsiAnnotationUtil.getStringAnnotationValue(psiAnnotation, "name", name);
        meta.setDisplayName(displayName);
        String description = PsiAnnotationUtil.getStringAnnotationValue(psiAnnotation, "desc", displayName);
        meta.setDescription(description);
        String domain = PsiAnnotationUtil.getStringAnnotationValue(psiAnnotation, "domain", "");
        if (StrUtil.isNotBlank(domain)) {
            meta.setDomainCode(domain);
        }
        String assetTypeText = PsiAnnotationUtil.getEnumAnnotationValue(psiAnnotation, "type", "");
        if (StrUtil.isNotBlank(assetTypeText)) {
            meta.setAssetType(assetTypeText);
        }
    }

    protected void convertMember(@NotNull ScanContext context, PsiClass psiClass, @NotNull T meta) {
        if (needScanFields(context, meta)) {
            convertFields(context, psiClass, meta);
        }
        if (needScanMethods(context, meta)) {
            convertMethods(context, psiClass, meta);
        }
        convertMoreMember(context, psiClass, meta);
    }

    protected void convertMethods(@NotNull ScanContext context, PsiClass psiClass, @NotNull MdFile meta) {
        PsiMethod[] psiMethods = psiClass.getMethods();
        for (PsiMethod psiMethod : psiMethods) {
            if (PsiIgnore.isIgnore(psiMethod)) {
                continue;
            }
            MdMethod mdMethod = PsiMetaMapper.convertMethod(psiMethod);
            if (mdMethod != null) {
                scanAnnotations(psiMethod, mdMethod, MatrixAnnotations.MESSAGE_ANNOTATIONS);
                meta.addMethod(mdMethod);
            }
        }
    }

    protected void convertFields(@NotNull ScanContext context, PsiClass psiClass, @NotNull T meta) {
        PsiField[] psiFields = psiClass.getFields();
        for (PsiField psiField : psiFields) {
            if (PsiIgnore.isIgnore(psiField, true)) {
                continue;
            }
            MdField mdField = PsiMetaMapper.convertField(psiField, false);
            if (mdField != null) {
                scanAnnotations(psiField, mdField, MatrixAnnotations.FIELD_ANNOTATIONS);
                meta.addField(mdField);
            }
        }
    }

    protected void convertMoreMember(@NotNull ScanContext context, PsiClass psiClass, @NotNull T meta) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(meta, "meta");
    }

    protected boolean needScanFields(ScanContext context, MdFile meta) {
        return true;
    }

    protected boolean needScanMethods(ScanContext context, MdFile meta) {
        return true;
    }

    protected void registerMeta(ScanContext context, MdFile meta) {
        GlobalScanContext globalScanContext = ScanContext.globalScanContext();
        meta.genAndUpdateNamespace();
        globalScanContext.register(context.getCodeMidMeta());
        globalScanContext.bind(meta);
    }

    protected List<PsiAnnotation> getSupportAnnotations(PsiClass psiClass) {
        List<String> annoFqn = PsiAnnotationUtil.toAnnoFqn(getSupportClass());
        if (CollUtil.isNotEmpty(annoFqn)) {
            return PsiMetaMapper.getAnnotations(psiClass, annoFqn);
        }
        return Collections.emptyList();
    }

    protected void beforeConverter(@NotNull ScanContext context) {
        Intrinsics.checkNotNullParameter(context, "context");
    }

    protected void afterConverter(@NotNull ScanContext context) {
        Intrinsics.checkNotNullParameter(context, "context");
    }

    protected void finish(@NotNull ScanContext context, @NotNull MdFile meta) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(meta, "meta");
    }

    protected PsiClass getPsiClass(@NotNull ScanContext context) {
        return context.getClazz();
    }

    protected T getMdFile(ScanContext context) {
        Metadata meta = context.getCurrentMeta();
        if (meta instanceof MdFile mdFile) {
            return (T) mdFile;
        }
        return null;
    }

    protected final OriginType getOriginType(@NotNull MdFile meta, PsiClass psiClass, @NotNull ScanContext context) {
        Intrinsics.checkNotNullParameter(meta, "meta");
        Intrinsics.checkNotNullParameter(context, "context");
        CodeInfoSpec codeSpec = meta.getCodeSpec();
        if (context.getCodeMidMeta().isFake()) {
            return OriginType.FAKE;
        } else if (!codeSpec.isWritable()) {
            return OriginType.CODE;
        } else {
            List supportAnnotations = this.getSupportAnnotations(psiClass);
            return CollUtil.isNotEmpty(supportAnnotations) ? OriginType.PLATFORM : OriginType.CODE;
        }
    }

    protected void scanAnnotations(PsiModifierListOwner owner, MdAnnotator element, String[] allowedAnnotations) {
        if (owner == null || element == null) return;

        Set<String> allowedSet = new HashSet<>(Arrays.asList(allowedAnnotations));

        for (PsiAnnotation annotation : owner.getAnnotations()) {
            String fqn = annotation.getQualifiedName();
            if (fqn != null && allowedSet.contains(fqn)) {
                MdAnnotation mdAnnotation = convertToMdAnnotation(annotation);
                if (mdAnnotation != null) {
                    element.getAnnotations().add(mdAnnotation);
                }
            }
        }
    }

    private MdAnnotation convertToMdAnnotation(PsiAnnotation psiAnnotation) {
        String name = psiAnnotation.getQualifiedName();
        if (name != null && name.startsWith("io.matrix.annotation.")) {
            name = name.substring("io.matrix.annotation.".length());
        }
        Map<String, Object> values = new HashMap<>();

        for (PsiNameValuePair pair : psiAnnotation.getParameterList().getAttributes()) {
            String key = pair.getAttributeName();
            if (key == null) key = "value";
            Object val = resolveAnnotationValue(pair.getValue());
            if (val != null) {
                values.put(key, val);
            }
        }

        if (values.isEmpty()) {
            return MdAnnotation.of(name, true);
        }

        return MdAnnotation.of(name, values);
    }

    private Object resolveAnnotationValue(PsiElement valueElement) {
        if (valueElement instanceof PsiLiteralExpression) {
            return ((PsiLiteralExpression) valueElement).getValue();
        } else if (valueElement instanceof PsiReferenceExpression) {
            PsiElement resolved = ((PsiReferenceExpression) valueElement).resolve();
            if (resolved instanceof PsiEnumConstant) {
                return ((PsiEnumConstant) resolved).getName();
            }
            if (resolved instanceof PsiVariable) {
                return ((PsiVariable) resolved).computeConstantValue();
            }
        } else if (valueElement instanceof PsiArrayInitializerMemberValue) {
            PsiAnnotationMemberValue[] initializers = ((PsiArrayInitializerMemberValue) valueElement).getInitializers();
            List<Object> list = new ArrayList<>();
            for (PsiAnnotationMemberValue v : initializers) {
                Object val = resolveAnnotationValue(v);
                if (val != null) list.add(val);
            }
            return list;
        } else if (valueElement instanceof PsiClassObjectAccessExpression) {
            return ((PsiClassObjectAccessExpression) valueElement).getOperand().getType().getPresentableText();
        } else if (valueElement instanceof PsiAnnotation) {
            return convertToMdAnnotation((PsiAnnotation) valueElement);
        }
        return null;
    }
}
