package io.matrix.model.code;

import io.matrix.model.StringExt;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
public class CodeInfoSpec {
    private String qualifiedName;
    private CodeSpecType type;
    private String canonicalText;
    private boolean isPrimitive;
    private boolean isInterface;
    private boolean isEnum;
    private boolean isAnnotationType;
    private boolean isArray;
    private boolean isAbstract;
    private boolean isTypeVar;
    private boolean isWildcard;
    private boolean isSuper;
    private boolean isExtends;
    private String bound;
    private String pkg;
    private String name;
    private boolean isFake;
    private boolean isTypeParam;
    private boolean isParamReplace;
    private String realFqn;
    private boolean isWritable;
    private String containingClassFqn;
    private boolean isInner;
    private String componentType;
    private String deepComponentType;
    private String deepComponentName;
    private String presentableText;
    private List<EnumConstant> enumConstants;

    public CodeInfoSpec(String qualifiedName, CodeSpecType type) {
        this.qualifiedName = qualifiedName;
        this.type = type;
        this.canonicalText = this.qualifiedName;
        this.pkg = StringExt.guessPackage(this.qualifiedName);
        this.name = StringExt.guessName(this.qualifiedName);
        this.realFqn = this.qualifiedName;
        CharSequence charSequence = this.containingClassFqn;
        this.isInner = charSequence != null;
        this.presentableText = this.name;
        this.enumConstants = Collections.emptyList();
    }
}
