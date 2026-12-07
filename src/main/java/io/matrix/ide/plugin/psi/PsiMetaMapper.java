package io.matrix.ide.plugin.psi;

import cn.hutool.core.collection.CollUtil;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.impl.ModuleManagerEx;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.javadoc.PsiDocComment;
import com.intellij.psi.search.GlobalSearchScope;
import io.matrix.annotation.MatrixAnnotations;
import io.matrix.avro.JsonProperties;
import io.matrix.avro.Protocol;
import io.matrix.avro.Schema;
import io.matrix.ide.plugin.domain.codescan.CodeScanService;
import io.matrix.ide.plugin.domain.codescan.model.CodeMidMeta;
import io.matrix.ide.plugin.domain.codescan.model.ScanContext;
import io.matrix.model.*;
import io.matrix.model.code.CodeInfoSpec;
import io.matrix.model.code.CodeInformation;
import io.matrix.model.code.CodeSpecType;
import io.matrix.model.code.EnumConstant;
import io.matrix.model.element.*;
import io.matrix.model.file.MdFile;
import io.matrix.model.module.MdModule;
import io.matrix.plugin.domain.project.ModuleInfo;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PSI元数据映射工具类
 * 负责将IntelliJ PSI元素转换为Matrix领域模型对象
 */
public final class PsiMetaMapper {
    private static final Map<String, MdTypeInfo> typeInfoMap = new ConcurrentHashMap<>();

    private static void registerTypeInfo(String fqn, MdTypeInfo typeInfo) {
        typeInfoMap.put(fqn, typeInfo);
    }

    private static MdTypeInfo getTypeInfo(String fqn) {
        return typeInfoMap.get(fqn);
    }

    /**
     * 将PSI方法转换为Matrix方法定义
     *
     * @param psiMethod PSI方法对象
     * @return Matrix方法定义, 如果没有@Method注解则返回null
     */
    public static MdMethod convertMethod(@NotNull PsiMethod psiMethod) {
        String methodName = psiMethod.getName();
        String displayName = methodName;
        String description = methodName;
        MdMethod result = new MdMethod();
        result.setName(methodName);
        result.setDisplayName(displayName);
        result.setDescription(description);
        result.setInputs(getMdInputs(psiMethod));
        result.setOutput(getMdOutput(psiMethod));
        return result;
    }

    /**
     * 获取方法的输入参数列表
     */
    private static List<MdInput> getMdInputs(@NotNull PsiMethod psiMethod) {
        return getMdInputs(psiMethod.getParameterList().getParameters());
    }

    /**
     * 将PSI参数数组转换为Matrix输入参数列表
     */
    public static List<MdInput> getMdInputs(@NotNull PsiParameter[] psiParameters) {
        return Arrays.stream(psiParameters).map(PsiMetaMapper::getMdInput).toList();
    }

    /**
     * 将单个PSI参数转换为Matrix输入参数
     */
    public static MdInput getMdInput(@NotNull PsiParameter psiParameter) {
        MdInput mdInput = new MdInput();
        String parameterName = psiParameter.getName();
        mdInput.setName(parameterName);
        String displayName = parameterName;
        String description = parameterName;
        mdInput.setDisplayName(displayName);
        mdInput.setDescription(description);
        mdInput.setTypeInfo(toTypeInfo(psiParameter.getType()));
        return mdInput;
    }

    /**
     * 获取方法的返回值定义
     */
    public static MdOutput getMdOutput(@NotNull PsiMethod psiMethod) {
        PsiType psiType = psiMethod.getReturnType();
        if (PsiTypes.voidType().equals(psiType) || null == psiType)
            return null;
        MdOutput mdOutput = new MdOutput();
        mdOutput.setTypeInfo(toTypeInfo(psiType));
        String displayName = psiType.getPresentableText();
        String description = psiType.getPresentableText();
        mdOutput.setDisplayName(displayName);
        mdOutput.setDescription(description);
        return mdOutput;
    }

    /**
     * 将PSI字段转换为Matrix字段定义
     *
     * @param handleRequired 是否处理必填属性
     */
    public static MdField convertField(@NotNull PsiField psiField, boolean handleRequired) {
        String fieldName = psiField.getName();
        String displayName = fieldName;
        String description = fieldName;
        MdField result = new MdField();
        result.setName(fieldName);
        result.setDisplayName(displayName);
        result.setDescription(description);
        if (handleRequired) {
            result.setRequired(isRequiredByAnno(psiField));
        }
        result.setTypeInfo(toTypeInfo(psiField.getType()));
        return result;
    }

    /**
     * 将PSI字段转换为Matrix数据字段定义
     *
     * @param psiField       PSI字段对象
     * @param handleRequired 是否处理必填属性
     * @return Matrix数据字段定义
     */
    public static MdDataField convertDataField(@NotNull PsiField psiField, boolean handleRequired) {
        PsiAnnotation annotation = PsiAnnotationUtil.findAnnotation(psiField, MatrixAnnotations.DATA_FIELD_ANNOTATIONS);
        String fieldName = psiField.getName();
        String displayName = fieldName;
        String description = fieldName;
        String marshalName = StringExt.camelToSnake(fieldName);
        String defaultValue = null;
        Integer maxLength = null;
        Integer minLength = null;
        Integer size = null;
        Integer precision = null;
        Integer scale = null;
        Long sequence = null;
        if (null != annotation) {
            if (PsiAnnotationUtil.hasDeclaredProperty(annotation, "value")) {
                marshalName = PsiAnnotationUtil.getStringAnnotationValue(annotation, "value", StringExt.camelToSnake(fieldName));
            } else if (PsiAnnotationUtil.hasDeclaredProperty(annotation, "name")) {
                marshalName = PsiAnnotationUtil.getStringAnnotationValue(annotation, "name", StringExt.camelToSnake(fieldName));
            }
            maxLength = PsiAnnotationUtil.getIntAnnotationValue(annotation, "length", null);
            precision = PsiAnnotationUtil.getIntAnnotationValue(annotation, "precision", null);
            if (PsiAnnotationUtil.hasDeclaredProperty(annotation, "scale")) {
                scale = PsiAnnotationUtil.getIntAnnotationValue(annotation, "scale", null);
            } else if (PsiAnnotationUtil.hasDeclaredProperty(annotation, "numericScale")) {
                scale = PsiAnnotationUtil.getIntAnnotationValue(annotation, "numericScale", null);
            }
            description = PsiAnnotationUtil.getStringAnnotationValue(annotation, "desc", fieldName);
        }

        MdDataField result = new MdDataField();
        result.setName(fieldName);
        result.setDisplayName(displayName);
        result.setDescription(description);
        if (handleRequired) {
            result.setRequired(isRequiredByAnno(psiField));
        }
        result.setTypeInfo(toTypeInfo(psiField.getType()));

        // 设置数据字段特有属性的默认值
        result.setMarshalName(marshalName);
        result.setDefaultValue(defaultValue);
        result.setMaxLength(maxLength);
        result.setMinLength(minLength);
        result.setSize(size);
        result.setMultiValue(false);
        result.setPrecision(precision);
        result.setSequence(sequence);
        result.setScale(scale);

        return result;
    }

    public static void handleExtInfo(PsiElement psiElement, Metadata metadata) {
        MdExtInfo extInfo = metadata.getExt();
        if (extInfo == null) {
            extInfo = new MdExtInfo();
        }

        if (psiElement instanceof PsiNameIdentifierOwner psiNameIdentifierOwner) {
            PsiElement identifier = psiNameIdentifierOwner.getNameIdentifier();
            if (identifier != null) {
                extInfo.setLineNumber(getLineNumber(identifier));
            }
        }

        extInfo.setAttributes(getAttribute(psiElement));
        metadata.setExt(extInfo);
    }

    /**
     * 获取PSI元素在源文件中的行号
     */
    public static Integer getLineNumber(@NotNull PsiElement psiElement) {
        int textOffset = psiElement.getTextOffset();
        VirtualFile file = psiElement.getContainingFile().getVirtualFile();
        Document document = FileDocumentManager.getInstance().getDocument(file);
        return document != null ? document.getLineNumber(textOffset) + 1 : null;
    }

    /**
     * 检查元素是否被标记为必填
     */
    public static boolean isRequiredByAnno(@NotNull PsiModifierListOwner element) {
        return false;
    }

    public static PsiClass getPsiClass(Project project, String fqn) {
        return JavaPsiFacade.getInstance(project).findClass(fqn, GlobalSearchScope.allScope(project));
    }

    public static Metadata getDependentMetadata(@NotNull PsiClass psiClass) {
        String qualifiedName = psiClass.getQualifiedName();
        if (qualifiedName == null) {
            return null;
        } else {
            CodeMidMeta codeMidMeta = ScanContext.findIndexedMeta(qualifiedName);
            if (codeMidMeta == null) {
                Project project = psiClass.getProject();
                CodeScanService scanService = project.getService(CodeScanService.class);
                codeMidMeta = scanService.scanDependentClass(psiClass);
            }
            return getModuleAndLayerMatchMeta(codeMidMeta, null, false);
        }
    }

    public static Metadata getModuleAndLayerMatchMeta(CodeMidMeta codeMidMeta, ModuleInfo moduleInfo, boolean includePlatform) {
        Metadata metaRef = codeMidMeta.getMetaRef();

        return metaRef;
    }

    public static MdTypeInfo toTypeInfo(@NotNull PsiClass psiClass) {
        Metadata metadata = getDependentMetadata(psiClass);
        if (metadata == null) {

        }
        return null;
    }

    public static MdTypeInfo toTypeInfo(PsiType psiType) {
        MdTypeInfo mdTypeInfo = null;
        if (psiType instanceof PsiPrimitiveType primitiveType) {
            mdTypeInfo = toTypeInfo(primitiveType);
        } else if (psiType instanceof PsiWildcardType wildcardType) {
            mdTypeInfo = toTypeInfo(wildcardType);
        } else if (psiType instanceof PsiClassType psiClassType) {
            mdTypeInfo = toTypeInfo(psiClassType);
        } else if (psiType instanceof PsiArrayType arrayType) {
            mdTypeInfo = toTypeInfo(arrayType);
        } else {
            return null;
        }
        mdTypeInfo.setPresentableText(psiType.getPresentableText());
        MdReference mdReference = mdTypeInfo.getObjectName();
        if (mdReference != null) {
            // TODO
        }
        return mdTypeInfo;
    }

    public static CodeInfoSpec toCodeInfoSpec(@NotNull PsiClass psiClass, @NotNull PsiClassType psiClassType, boolean fake) {
        String canonicalText = psiClassType.getCanonicalText();
        String qualifiedName = PsiTypeUtil.qualifiedName(psiClassType);
        CodeInfoSpec spec = new CodeInfoSpec(qualifiedName, CodeSpecType.TYPE);
        spec.setCanonicalText(canonicalText);
        spec.setPresentableText(psiClassType.getPresentableText());
        fixSpecByClass(spec, psiClass, fake);
        return spec;
    }

    public static void fixSpecByClass(CodeInfoSpec spec, PsiClass psiClass, boolean fake) {
        spec.setName(psiClass.getName());
        spec.setPkg(PsiTypeUtil.getPackage(psiClass));
        spec.setFake(fake);
        spec.setInterface(psiClass.isInterface());
        boolean isEnum = psiClass.isEnum();
        spec.setEnum(isEnum);
        if (isEnum)
            spec.setEnumConstants(getEnumConstants(psiClass, false, false));
        spec.setAnnotationType(psiClass.isAnnotationType());
        spec.setArray(false);
        PsiModifierList modifierList = psiClass.getModifierList();
        spec.setAbstract((modifierList != null) ? modifierList.hasModifierProperty("abstract") : false);
        spec.setWritable(fake ? false : psiClass.isWritable());
        PsiClass containingClass = psiClass.getContainingClass();
        if (containingClass != null) {
            String qName = containingClass.getQualifiedName();
            spec.setContainingClassFqn(qName);
        }
    }

    public static List<EnumConstant> getEnumConstants(PsiClass psiClass, boolean resolveDoc, boolean resolveValue) {
        if (!psiClass.isEnum()) {
            return Collections.emptyList();
        }
        PsiField[] fields = psiClass.getFields();
        List<EnumConstant> enumConstants = new ArrayList(fields.length);
        int index = 0;
        for (PsiField field : fields) {
            if (field instanceof PsiEnumConstant enumConstant) {
                EnumConstant constant = new EnumConstant();
                constant.setName(enumConstant.getName());
                constant.setOrdinal(index++);
                enumConstants.add(constant);
            }
        }
        return enumConstants;
    }

    public static CodeInfoSpec toCodeInfoSpec(@NotNull PsiClass psiClass) {
        CodeInfoSpec spec = new CodeInfoSpec(psiClass.getQualifiedName(), CodeSpecType.TYPE);
        fixSpecByClass(spec, psiClass, false);
        if (psiClass.getContainingClass() == null) {
            spec.setName(psiClass.getName());
        }
        return spec;
    }

    public static MdTypeInfo toTypeInfo(@NotNull PsiClassType psiClassType) {
        String canonicalText = psiClassType.getCanonicalText();
        if ("java.lang.Object".equals(canonicalText)) {
            return getObjectTypeInfo();
        }
        String qualifiedName = PsiTypeUtil.qualifiedName(psiClassType);
        MdTypeInfo typedInfo = getTypeInfo(qualifiedName);
        if (typedInfo != null) {
            return typedInfo;
        }
        typedInfo = new MdTypeInfo();
        CodeInfoSpec spec = new CodeInfoSpec(qualifiedName, CodeSpecType.TYPE);
        spec.setCanonicalText(canonicalText);
        spec.setPresentableText(psiClassType.getPresentableText());
        typedInfo.setPresentableText(psiClassType.getPresentableText());
        typedInfo.setCodeInformation(new CodeInformation(spec));
        registerTypeInfo(qualifiedName, typedInfo);
        PsiType[] parameters = psiClassType.getParameters();
        if (parameters.length != 0) {
            List<MdTypeInfo> destination = new ArrayList(parameters.length);
            for (PsiType pType : parameters) {
                destination.add(toTypeInfo(pType));
            }
            typedInfo.setItemTypes(destination);
        }
        MdType metaType = MdType.fromFqn(qualifiedName);
        MdTypeInfo primitiveTypeInfo;
        switch (metaType.getGroup()) {
            case PRIMITIVE:
                primitiveTypeInfo = toPrimitiveTypeInfo(qualifiedName, metaType, false);
                return primitiveTypeInfo;
            case COLLECTION:
                typedInfo.setType(metaType);
                typedInfo.setCollectable(true);
                spec.setInterface(true);
                spec.setWritable(false);
                return typedInfo;
            default:
                MdTypeInfo metaTypeInfo = toMetaObjTypeInfoWithoutParam(psiClassType);
                // TODO handle metaTypeInfo
                if (null != metaTypeInfo) {
                    typedInfo.setType(metaTypeInfo.getType());
                }
                break;
        }
        return typedInfo;
    }

    public static MdTypeInfo toTypeInfo(@NotNull PsiWildcardType psiWildcardType) {
        boolean isExtends = psiWildcardType.isExtends();
        boolean isSuper = psiWildcardType.isSuper();
        String bound = null;
        MdTypeInfo platformTypeInfo;
        if (isSuper) {
            PsiType superBound = psiWildcardType.getSuperBound();
            bound = superBound.getCanonicalText();
            platformTypeInfo = toTypeInfo(superBound);
        } else if (isExtends) {
            PsiType extendsBound = psiWildcardType.getExtendsBound();
            bound = extendsBound.getCanonicalText();
            platformTypeInfo = toTypeInfo(extendsBound);
        } else {
            platformTypeInfo = getObjectTypeInfo();
        }
        String qualifiedName = psiWildcardType.getCanonicalText();
        CodeInfoSpec spec = new CodeInfoSpec(qualifiedName, CodeSpecType.TYPE);
        spec.setWildcard(true);
        spec.setExtends(isExtends);
        spec.setSuper(isSuper);
        spec.setBound(bound);
        spec.setCanonicalText(psiWildcardType.getCanonicalText());
        spec.setPresentableText(psiWildcardType.getPresentableText());
        platformTypeInfo.setCodeInformation(new CodeInformation(spec));
        return platformTypeInfo;
    }

    public static MdTypeInfo toTypeInfo(@NotNull PsiArrayType type) {
        String fqn = PsiTypeUtil.qualifiedNameWithParams(type);
        CodeInfoSpec spec = new CodeInfoSpec(fqn, CodeSpecType.TYPE);
        PsiType componentType = type.getComponentType();
        PsiType deepComponentType = type.getDeepComponentType();
        String presentableText = type.getPresentableText();
        spec.setArray(true);
        spec.setComponentType(PsiTypeUtil.qualifiedNameWithParams(componentType));
        spec.setDeepComponentType(PsiTypeUtil.qualifiedNameWithParams(deepComponentType));
        String deepQualifiedName = PsiTypeUtil.qualifiedName(deepComponentType);
        spec.setPkg(StringExt.substringBeforeLast(deepQualifiedName, ".", ""));
        spec.setName(StringExt.lastNameAfterDot(deepQualifiedName));
        spec.setPresentableText(presentableText);
        MdTypeInfo typeInfo = new MdTypeInfo();
        typeInfo.setType(MdType.LIST);
        typeInfo.setPresentableText(presentableText);
        typeInfo.setCodeInformation(new CodeInformation(spec));
        typeInfo.setCollectable(true);
        typeInfo.setItemTypes(List.of(toTypeInfo(componentType)));
        return typeInfo;
    }

    public static MdTypeInfo toTypeInfo(@NotNull PsiPrimitiveType type) {
        String boxedFqn = type.getBoxedTypeName();
        if (boxedFqn == null) {
            return null;
        }
        return toPrimitiveTypeInfo(PsiTypeUtil.qualifiedName(type), MdType.fromFqn(boxedFqn), true);
    }

    private static MdTypeInfo toMetaObjTypeInfoWithoutParam(PsiClassType psiType) {
        String fqn = PsiTypeUtil.qualifiedName(psiType);
        CodeMidMeta midMeta = ScanContext.findIndexedMeta(fqn);
        if (midMeta != null) {
            return codeMidMetaToMdTypeInfo(midMeta);
        }
        PsiClass psiClass = psiType.resolve();
        if (psiClass instanceof PsiTypeParameter psiTypeParameter) {
            return toTypeInfo(psiTypeParameter, psiType);
        }
        CodeInfoSpec spec;

        if (psiClass != null && psiClass.isEnum()) {
            spec = toCodeInfoSpec(psiClass, psiType, true);
            MdTypeInfo typedInfo = new MdTypeInfo();
            typedInfo.setType(MdType.ENUM);
            typedInfo.setCollectable(false);
            typedInfo.setPresentableText(psiType.getPresentableText());
            typedInfo.setCodeInformation(new CodeInformation(spec));
            return typedInfo;
        }

        if (equalOrInheritor(psiClass, "java.util.Set")) {
            spec = toCodeInfoSpec(psiClass, psiType, true);
            MdTypeInfo typedInfo = new MdTypeInfo();
            typedInfo.setType(MdType.SET);
            typedInfo.setCollectable(true);
            typedInfo.setPresentableText(psiType.getPresentableText());
            typedInfo.setCodeInformation(new CodeInformation(spec));
            return typedInfo;
        }

        if (equalOrInheritor(psiClass, "java.util.Collection")) {
            spec = toCodeInfoSpec(psiClass, psiType, true);
            MdTypeInfo typedInfo = new MdTypeInfo();
            typedInfo.setType(MdType.LIST);
            typedInfo.setCollectable(true);
            typedInfo.setPresentableText(psiType.getPresentableText());
            typedInfo.setCodeInformation(new CodeInformation(spec));
            return typedInfo;
        }

        if (equalOrInheritor(psiClass, "java.util.Map")) {
            spec = toCodeInfoSpec(psiClass, psiType, true);
            MdTypeInfo typedInfo = new MdTypeInfo();
            typedInfo.setType(MdType.MAP);
            typedInfo.setCollectable(true);
            typedInfo.setPresentableText(psiType.getPresentableText());
            typedInfo.setCodeInformation(new CodeInformation(spec));
            return typedInfo;
        }
        Project project = psiType.resolve().getProject();
        midMeta = project.getService(CodeScanService.class).scanDependentClass(psiClass);
        return codeMidMetaToMdTypeInfo(midMeta);
    }

    public static boolean equalOrInheritor(PsiClass psiClass, String fqn) {
        if (psiClass == null) {
            return false;
        }
        if (fqn.equals(psiClass.getQualifiedName())) {
            return true;
        } else {
            PsiClass clazz = getPsiClass(psiClass.getProject(), fqn);
            return null == clazz ? false : clazz.isInheritor(psiClass, true);
        }
    }

    private static MdTypeInfo codeMidMetaToMdTypeInfo(CodeMidMeta codeMidMeta) {
        Metadata metadata = getModuleAndLayerMatchMeta(codeMidMeta, null, false);
        if (metadata instanceof MdFile mdFile) {
            MdTypeInfo typedInfo = new MdTypeInfo();
            String name = mdFile.getName();
            String displayName = mdFile.getDisplayName();
            String namespace = mdFile.getNamespace();
            switch (metadata.getKind()) {
                case STRUCTURE_OBJECT:
                    typedInfo.setType(MdType.STRUCTURE_OBJECT);
                    break;
                case DOMAIN_OBJECT:
                    typedInfo.setType(MdType.DOMAIN_OBJECT);
                    break;
                case CUSTOM_OBJECT:
                    typedInfo.setType(MdType.CUSTOM_OBJECT);
                    break;
                default:
                    break;
            }
            typedInfo.setObjectName(new MdReference(name, displayName, namespace));
            typedInfo.setPresentableText(codeMidMeta.getPresentableText());
            CodeInformation codeInformation = mdFile.getCodeInformation();
            if (codeInformation != null) {
                typedInfo.setCodeInformation(codeInformation);
            }
            return typedInfo;
        } else {
            return null;
        }
    }

    public static MdTypeInfo toTypeInfo(PsiTypeParameter psiClass, PsiClassType psiType) {
        if (psiType == null || PsiTypeUtil.qualifiedName(psiType) == null) {
            return null;
        }
        PsiClassType[] extendsListTypes = psiClass.getExtendsListTypes();
        if (extendsListTypes == null || extendsListTypes.length == 0) {
            return null;
        }
        String typeName = psiClass.getText();
        MdTypeInfo typeInfo = toTypeInfo(extendsListTypes[0]);
        CodeInfoSpec spec = typeInfo.getCodeInformation().getSpec();
        spec.setBound((typeInfo.getCodeInformation() != null && typeInfo.getCodeInformation().getSpec() != null) ? typeInfo.getCodeInformation().getSpec().getCanonicalText() : null);
        MdTypeInfo rs = ((extendsListTypes.length == 0)) ? getObjectTypeInfo() : typeInfo;
        rs.setPresentableText(typeName);
        spec.setTypeVar(true);
        spec.setPkg(PsiTypeUtil.getPackage(psiClass));
        if (psiType == null || psiType.getCanonicalText() == null) {
            psiType.getCanonicalText();
        }
        if (psiClass.getQualifiedName() == null) {
            psiClass.getQualifiedName();
        }
        rs.setCodeInformation(new CodeInformation(spec));
        return rs;
    }

    public static MdTypeInfo toPrimitiveTypeInfo(String fqn, MdType metaType, boolean isPrimitive) {
        MdTypeInfo typedInfo = new MdTypeInfo();
        typedInfo.setType(metaType);
        typedInfo.setPresentableText(StringExt.guessName(fqn));
        typedInfo.setPrimitive(true);
        CodeInfoSpec spec = new CodeInfoSpec(fqn, CodeSpecType.TYPE);
        spec.setPrimitive(isPrimitive);
        typedInfo.setCodeInformation(new CodeInformation(spec));
        return typedInfo;
    }

    public static Map getAttribute(@NotNull PsiElement psiElement) {
        return new HashMap<String, Object>();
    }

    public static MdTypeInfo getObjectTypeInfo() {
        String typeName = "Object";
        String thePackage = "java.lang";
        String fqn = "java.lang.Object";
        MdTypeInfo typedInfo = new MdTypeInfo();
        typedInfo.setType(MdType.CUSTOM_OBJECT);
        typedInfo.setObjectName(new MdReference(typeName, typeName, thePackage));
        typedInfo.setPresentableText(typeName);
        typedInfo.setCodeInformation(new CodeInformation(new CodeInfoSpec(fqn, CodeSpecType.TYPE)));
        return typedInfo;
    }

    private static CodeMidMeta getObjectCodeMidMeta() {
        return null;
    }

    public static String getMetaName(String clazzName, String metaName, String containingClassName) {
        return clazzName;
    }

    public static List<PsiAnnotation> getAnnotations(PsiClass psiClass, List<String> annoFqn) {
        if (CollUtil.isEmpty(annoFqn)) {
            return Collections.emptyList();
        }
        return annoFqn.stream()
                .map(fqn -> PsiAnnotationUtil.findAnnotation(psiClass, fqn))
                .filter(Objects::nonNull)
                .toList();
    }

    public static MdModule createModule(Project project, MetaLayer layer) {
        String moduleName = getFirstModuleName(project);
        if (!moduleName.contains("-")) {
            return createByModuleName(moduleName);
        }
        String baseName = StringExt.substringBeforeFirst(moduleName, "-", moduleName);
        return createByBaseName(baseName, layer);
    }

    /**
     * 根据基础名称和元数据层级生成模块定义
     *
     * @param baseName 基础名称
     * @param layer    元数据层级
     * @return 模块定义
     */
    public static MdModule createByBaseName(String baseName, MetaLayer layer) {
        return createByModuleName(layer.guessModuleName(baseName));
    }

    public static MdModule createByModuleName(String moduleName) {
        MdModule module = new MdModule();
        module.setName(moduleName);
        module.setDisplayName(moduleName);
        module.setDescription(moduleName);
        return module;
    }

    public static String getFirstModuleName(Project project) {
        ModuleManagerEx moduleManager = ModuleManagerEx.getInstanceEx(project);
        return Arrays.stream(moduleManager.getModules())
                .map(Module::getName)
                .findFirst()
                .orElse("");
    }

    /**
     * 将 PsiClass 转换为 Avro Schema
     * 处理类信息（Record、Enum）、注解和字段
     */
    public static Schema toSchema(PsiClass psiClass) {
        if (psiClass == null) {
            return null;
        }

        try {
            String className = psiClass.getName();
            if (className == null) {
                return null;
            }

            String namespace = getNamespaceFromClass(psiClass);

            // 处理枚举类型
            if (psiClass.isEnum()) {
                return createEnumSchema(psiClass, className, namespace);
            }

            // 处理记录类型
            return createRecordSchema(psiClass, className, namespace);

        } catch (Exception e) {
            // 记录错误但不抛出异常
            return null;
        }
    }

    /**
     * 将 PsiClass 转换为 Avro Protocol
     * 处理类信息、注解和方法
     */
    public static Protocol toProtocol(PsiClass psiClass) {
        if (psiClass == null) {
            return null;
        }

        try {
            String className = psiClass.getName();
            if (className == null) {
                return null;
            }

            String namespace = getNamespaceFromClass(psiClass);

            // 创建Protocol
            Protocol protocol = new Protocol(className, null, namespace);

            // 添加方法作为消息
            PsiMethod[] methods = psiClass.getMethods();
            for (PsiMethod method : methods) {
                if (shouldIncludeMethod(method)) {
                    Protocol.Message message = createProtocolMessage(protocol, method);
                    if (message != null) {
                        protocol.getMessages().put(message.getName(), message);
                    }
                }
            }

            return protocol;

        } catch (Exception e) {
            // 记录错误但不抛出异常
            return null;
        }
    }

    /**
     * 从PsiClass获取命名空间
     */
    private static String getNamespaceFromClass(PsiClass psiClass) {
        PsiFile containingFile = psiClass.getContainingFile();
        if (containingFile instanceof PsiJavaFile) {
            String packageName = ((PsiJavaFile) containingFile).getPackageName();
            return packageName.isEmpty() ? null : packageName;
        }
        return null;
    }

    /**
     * 创建枚举Schema
     */
    private static Schema createEnumSchema(PsiClass enumClass, String className, String namespace) {
        List<String> symbols = new ArrayList<>();

        // 获取枚举常量
        PsiField[] fields = enumClass.getFields();
        for (PsiField field : fields) {
            if (field instanceof PsiEnumConstant) {
                symbols.add(field.getName());
            }
        }

        // 创建枚举Schema
        Schema enumSchema = Schema.createEnum(className, getDocFromClass(enumClass), namespace, symbols);

        // 处理注解属性
        addAnnotationProperties(enumClass, enumSchema);

        return enumSchema;
    }

    /**
     * 创建记录Schema
     */
    private static Schema createRecordSchema(PsiClass recordClass, String className, String namespace) {
        List<Schema.Field> fields = new ArrayList<>();

        // 处理字段
        PsiField[] psiFields = recordClass.getFields();
        for (PsiField psiField : psiFields) {
            if (shouldIncludeField(psiField)) {
                Schema.Field field = createSchemaField(psiField);
                if (field != null) {
                    fields.add(field);
                }
            }
        }

        // 创建记录Schema
        Schema recordSchema = Schema.createRecord(className, getDocFromClass(recordClass), namespace, false, fields);

        // 处理注解属性
        addAnnotationProperties(recordClass, recordSchema);

        return recordSchema;
    }

    /**
     * 创建Schema字段
     */
    private static Schema.Field createSchemaField(PsiField psiField) {
        String fieldName = psiField.getName();
        if (fieldName == null) {
            return null;
        }

        // 转换字段类型为Schema
        Schema fieldSchema = psiTypeToSchema(psiField.getType());
        if (fieldSchema == null) {
            return null;
        }

        // 获取字段文档
        String doc = getDocFromField(psiField);

        // 创建字段
        Schema.Field field = new Schema.Field(fieldName, fieldSchema, doc, (Object) null);

        // 处理字段注解属性
        addAnnotationProperties(psiField, field);

        return field;
    }

    /**
     * 将PsiType转换为Avro Schema
     */
    private static Schema psiTypeToSchema(PsiType psiType) {
        if (psiType == null) {
            return null;
        }

        // 处理基本类型
        if (psiType instanceof PsiPrimitiveType) {
            return primitiveTypeToSchema((PsiPrimitiveType) psiType);
        }

        // 处理类类型
        if (psiType instanceof PsiClassType) {
            return classTypeToSchema((PsiClassType) psiType);
        }

        // 处理数组类型
        if (psiType instanceof PsiArrayType) {
            PsiArrayType arrayType = (PsiArrayType) psiType;
            Schema elementSchema = psiTypeToSchema(arrayType.getComponentType());
            return elementSchema != null ? Schema.createArray(elementSchema) : null;
        }

        // 默认返回string类型
        return Schema.create(Schema.Type.STRING);
    }

    /**
     * 基本类型转换为Schema
     */
    private static Schema primitiveTypeToSchema(PsiPrimitiveType primitiveType) {
        String typeName = primitiveType.getName();
        switch (typeName) {
            case "boolean":
                return Schema.create(Schema.Type.BOOLEAN);
            case "int":
                return Schema.create(Schema.Type.INT);
            case "long":
                return Schema.create(Schema.Type.LONG);
            case "float":
                return Schema.create(Schema.Type.FLOAT);
            case "double":
                return Schema.create(Schema.Type.DOUBLE);
            case "byte":
            case "char":
            case "short":
                return Schema.create(Schema.Type.INT);
            default:
                return Schema.create(Schema.Type.STRING);
        }
    }

    /**
     * 类类型转换为Schema
     */
    private static Schema classTypeToSchema(PsiClassType classType) {
        String canonicalText = classType.getCanonicalText();

        // 处理常见Java类型
        switch (canonicalText) {
            case "java.lang.String":
                return Schema.create(Schema.Type.STRING);
            case "java.lang.Boolean":
                return Schema.create(Schema.Type.BOOLEAN);
            case "java.lang.Integer":
                return Schema.create(Schema.Type.INT);
            case "java.lang.Long":
                return Schema.create(Schema.Type.LONG);
            case "java.lang.Float":
                return Schema.create(Schema.Type.FLOAT);
            case "java.lang.Double":
                return Schema.create(Schema.Type.DOUBLE);
            case "java.math.BigDecimal":
            case "java.util.Date":
            case "java.time.LocalDateTime":
                return Schema.create(Schema.Type.STRING);
        }

        // 处理集合类型
        PsiClass psiClass = classType.resolve();
        if (psiClass != null) {
            String qualifiedName = psiClass.getQualifiedName();
            if (qualifiedName != null) {
                if (qualifiedName.equals("java.util.List") || qualifiedName.equals("java.util.Collection")) {
                    PsiType[] parameters = classType.getParameters();
                    if (parameters.length > 0) {
                        Schema elementSchema = psiTypeToSchema(parameters[0]);
                        return elementSchema != null ? Schema.createArray(elementSchema) : null;
                    }
                    return Schema.createArray(Schema.create(Schema.Type.STRING));
                }

                if (qualifiedName.equals("java.util.Map")) {
                    PsiType[] parameters = classType.getParameters();
                    if (parameters.length > 1) {
                        Schema valueSchema = psiTypeToSchema(parameters[1]);
                        return valueSchema != null ? Schema.createMap(valueSchema) : null;
                    }
                    return Schema.createMap(Schema.create(Schema.Type.STRING));
                }

                // 处理枚举类型
                if (psiClass.isEnum()) {
                    return toSchema(psiClass);
                }
            }
        }

        // 对于自定义类型，创建引用
        if (psiClass != null && psiClass.getName() != null) {
            String namespace = getNamespaceFromClass(psiClass);
            return Schema.createRecord(psiClass.getName(), null, namespace, false, new ArrayList<>());
        }

        return Schema.create(Schema.Type.STRING);
    }

    /**
     * 创建Protocol消息
     */
    private static Protocol.Message createProtocolMessage(Protocol protocol, PsiMethod method) {
        String methodName = method.getName();
        if (methodName == null) {
            return null;
        }

        // 创建请求Schema
        Schema requestSchema = createRequestSchema(method);

        // 创建响应Schema
        Schema responseSchema = createResponseSchema(method);
        
        // 根据响应类型判断是单向还是双向消息
        if (responseSchema.getType() == Schema.Type.NULL) {
            // 单向消息
            return protocol.createMessage(methodName, getDocFromMethod(method), 
                Collections.emptyMap(), requestSchema);
        } else {
            // 双向消息
            return protocol.createMessage(methodName, getDocFromMethod(method), 
                Collections.emptyMap(), requestSchema, responseSchema, 
                Protocol.SYSTEM_ERRORS);
        }
    }

    /**
     * 创建请求Schema
     */
    private static Schema createRequestSchema(PsiMethod method) {
        List<Schema.Field> fields = new ArrayList<>();

        PsiParameter[] parameters = method.getParameterList().getParameters();
        for (PsiParameter parameter : parameters) {
            String paramName = parameter.getName();
            if (paramName != null) {
                Schema paramSchema = psiTypeToSchema(parameter.getType());
                if (paramSchema != null) {
                    Schema.Field field = new Schema.Field(paramName, paramSchema, null, (Object) null);
                    fields.add(field);
                }
            }
        }

        return Schema.createRecord(method.getName() + "Request", null, null, false, fields);
    }

    /**
     * 创建响应Schema
     */
    private static Schema createResponseSchema(PsiMethod method) {
        PsiType returnType = method.getReturnType();
        if (returnType == null) {
            return Schema.create(Schema.Type.NULL);
        }

        return psiTypeToSchema(returnType);
    }

    /**
     * 判断是否应该包含字段
     */
    private static boolean shouldIncludeField(PsiField field) {
        // 排除静态字段和常量
        PsiModifierList modifierList = field.getModifierList();
        if (modifierList != null) {
            if (modifierList.hasModifierProperty(PsiModifier.STATIC) ||
                    modifierList.hasModifierProperty(PsiModifier.FINAL)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否应该包含方法
     */
    private static boolean shouldIncludeMethod(PsiMethod method) {
        // 排除构造方法、静态方法、私有方法等
        if (method.isConstructor()) {
            return false;
        }

        PsiModifierList modifierList = method.getModifierList();
        if (modifierList.hasModifierProperty(PsiModifier.STATIC) ||
                modifierList.hasModifierProperty(PsiModifier.PRIVATE)) {
            return false;
        }

        // 排除Object类的基本方法
        String methodName = method.getName();
        if ("equals".equals(methodName) || "hashCode".equals(methodName) ||
                "toString".equals(methodName) || "clone".equals(methodName)) {
            return false;
        }

        return true;
    }

    /**
     * 从类获取文档
     */
    private static String getDocFromClass(PsiClass psiClass) {
        PsiDocComment docComment = psiClass.getDocComment();
        if (docComment != null) {
            return docComment.getText();
        }
        return null;
    }

    /**
     * 从字段获取文档
     */
    private static String getDocFromField(PsiField field) {
        PsiDocComment docComment = field.getDocComment();
        if (docComment != null) {
            return docComment.getText();
        }
        return null;
    }

    /**
     * 从方法获取文档
     */
    private static String getDocFromMethod(PsiMethod method) {
        PsiDocComment docComment = method.getDocComment();
        if (docComment != null) {
            return docComment.getText();
        }
        return null;
    }

    /**
     * 添加注解属性到Schema
     */
    private static void addAnnotationProperties(PsiModifierListOwner element, JsonProperties jsonProperties) {
        PsiAnnotation[] annotations = element.getAnnotations();
        for (PsiAnnotation annotation : annotations) {
            String qualifiedName = annotation.getQualifiedName();
            if (qualifiedName != null && qualifiedName.startsWith("io.matrix.annotation")) {
                // 处理Matrix注解
                processMatrixAnnotation(annotation, jsonProperties);
            }
        }
    }

    /**
     * 处理Matrix注解
     */
    private static void processMatrixAnnotation(PsiAnnotation annotation, JsonProperties jsonProperties) {
        String qualifiedName = annotation.getQualifiedName();
        if (qualifiedName == null) {
            return;
        }

        // 提取注解名称
        String annotationName = qualifiedName.substring(qualifiedName.lastIndexOf('.') + 1);

        // 获取注解属性
        PsiAnnotationParameterList parameterList = annotation.getParameterList();
        PsiNameValuePair[] attributes = parameterList.getAttributes();

        if (attributes.length == 0) {
            // 无属性的注解
            jsonProperties.addProp(annotationName.toLowerCase(), true);
        } else {
            // 有属性的注解
            Map<String, Object> annotationProps = new HashMap<>();
            for (PsiNameValuePair pair : attributes) {
                String name = pair.getName();
                if (name == null) {
                    name = "value";
                }

                PsiAnnotationMemberValue value = pair.getValue();
                if (value != null) {
                    Object propValue = extractAnnotationValue(value);
                    if (propValue != null) {
                        annotationProps.put(name, propValue);
                    }
                }
            }

            if (!annotationProps.isEmpty()) {
                jsonProperties.addProp(annotationName, annotationProps);
            }
        }
    }

    /**
     * 提取注解值
     */
    private static Object extractAnnotationValue(PsiAnnotationMemberValue value) {
        if (value instanceof PsiLiteralExpression) {
            return ((PsiLiteralExpression) value).getValue();
        } else if (value instanceof PsiReferenceExpression) {
            return ((PsiReferenceExpression) value).getReferenceName();
        } else if (value instanceof PsiArrayInitializerMemberValue) {
            PsiAnnotationMemberValue[] initializers = ((PsiArrayInitializerMemberValue) value).getInitializers();
            List<Object> values = new ArrayList<>();
            for (PsiAnnotationMemberValue initializer : initializers) {
                Object extractedValue = extractAnnotationValue(initializer);
                if (extractedValue != null) {
                    values.add(extractedValue);
                }
            }
            return values;
        }
        return value.getText();
    }
}
