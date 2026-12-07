package io.matrix.model.module;

import io.matrix.model.MdExtInfo;
import io.matrix.model.MdKind;
import io.matrix.model.MetaContext;
import io.matrix.model.file.MdContainable;
import io.matrix.model.file.MdFile;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;

import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
public class MdModule implements MdContainable {
    private String name;
    private String displayName;
    private String description;
    private String projectCode;
    private MdKind kind = MdKind.ARCH_LAYER;
    private String apiRule;
    private String codeName;
    private List<? extends MdFile> contains;
    private MdExtInfo ext;

    public MdContainable getOwner() {
        return null;
    }

    @Override
    public String getNamespace() {
        return null;
    }

    @Override
    public void setNamespace(String paramString) {

    }

    public void setContains(List<? extends MdFile> contains) {
        if (null != contains) {
            contains.forEach(file -> {
                if (null != file) {
                    file.setModule(this);
                }
            });
        }
        this.contains = contains;
    }

    @Override
    public String getGlobalId() {
        return validQname();
    }

    @Override
    public void updateContext(MetaContext context) {
        if (context != null) {
        }
    }

    @Override
    public String getValidNamespace() {
        return getNamespace();
    }

    @Override
    public String validQname() {
        return getName();
    }

    @Override
    public String getQname() {
        return getName();
    }

    @Override
    public String genNamespace() {
        return null;
    }

    @Override
    public String genAndUpdateNamespace() {
        return getNamespace();
    }

    @Override
    public String childrenNamespacePrefix() {
       return null;
    }

    @Override
    public String getNamespacePrefix() {
        return null;
    }

    @Override
    public boolean isNamespaceMatch(String namespace) {
        return true;
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return v.visit(this, arg);
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {
        v.visit(this, arg);
    }
}
