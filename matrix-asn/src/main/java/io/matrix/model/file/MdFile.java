package io.matrix.model.file;

import io.matrix.model.DomainBelongs;
import io.matrix.model.MdAnnotator;
import io.matrix.model.MdExtInfo;
import io.matrix.model.MetaContext;
import io.matrix.model.code.CodeInfoSpec;
import io.matrix.model.code.CodeInformation;
import io.matrix.model.element.MdAnnotation;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.module.MdModule;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
public abstract class MdFile implements MdContainable, DomainBelongs, MdAnnotator {
    protected String domainCode;
    protected String name;
    protected String displayName;
    protected String description;
    protected String namespace;
    protected List<MdField> fields;
    protected List<MdMethod> methods;
    protected MdModule module;
    protected OriginType origin;
    protected String codeName;
    protected MdExtInfo ext;
    protected CodeInformation codeInformation;
    protected MdContainable owner;
    protected String assetType;
    protected List<MdAnnotation> annotations = new ArrayList<>();

    protected MdFile() {
        this.fields = new ArrayList<>();
        this.methods = new ArrayList<>();
    }

    public void addField(MdField field) {
        fields.add(field);
    }

    public void addMethod(MdMethod method) {
        methods.add(method);
    }

    @Override
    public String getGlobalId() {
        return validQname();
    }

    @Override
    public String getValidNamespace() {
        if (getNamespace() == null) {
            MdContainable owner = getOwner();
            return (owner != null) ? owner.genAndUpdateNamespace() : null;
        }
        return getNamespace();
    }

    @Override
    public String validQname() {
        if (getName() == null) {
            return null;
        } else {
            String module = getModule() == null ? "" : getModule().getName();
            String ns = getNamespace();
            return String.format("%s:%s.%s", module, ns, getName());
        }
    }

    @Override
    public String getQname() {
        return validQname();
    }

    @Override
    public String genNamespace() {
        String namespacePrefix = getNamespacePrefix();
        return namespacePrefix + "/" + getKind().getCode();
    }

    @Override
    public String genAndUpdateNamespace() {
//        String newNs = genNamespace();
//        setNamespace(newNs);
        return namespace;
    }

    @Override
    public String childrenNamespacePrefix() {
        return getValidNamespace() + "/" + getValidNamespace();
    }

    @Override
    public String getNamespacePrefix() {
        if (getOwner() == null || getOwner().childrenNamespacePrefix() == null) {
            return null;
        }
        return getOwner().childrenNamespacePrefix();
    }

    @Override
    public boolean isNamespaceMatch(String namespace) {
        if (namespace == null)
            return false;
        if (getValidNamespace() == null) {
            return false;
        }
        return Objects.equals(getValidNamespace(), namespace);
    }

    public CodeInfoSpec getCodeSpec() {
        return null == codeInformation ? null : codeInformation.getSpec();
    }

    public void setCodeSpec(CodeInfoSpec spec) {
        if (null == codeInformation) {
            codeInformation = new CodeInformation(spec);
        }
        codeInformation.setSpec(spec);
    }

    @Override
    public void updateContext(MetaContext context) {
        MdContainable containable = getOwner();
        if (containable != null) {
            containable.updateContext(context);
        }
    }

    @Override
    public void setPrimaryAnnotation(MdAnnotation annotation) {
        this.domainCode = annotation.getProperty("domain");
        this.description = annotation.getProperty("description");
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.visit(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.visit(this, arg);
    }

    public String getCanonicalText() {
        if (getCodeSpec() == null) {
            return null;
        }
        return getCodeSpec().getCanonicalText();
    }
}
