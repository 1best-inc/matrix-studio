package io.matrix.ide.plugin.idea.toolwindow;

import com.intellij.openapi.project.Project;
import io.matrix.model.Metadata;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.*;
import org.jetbrains.annotations.NotNull;

import javax.swing.tree.DefaultMutableTreeNode;
import java.util.List;

public class MetadataDiffComm {
    private final Project project;

    public MetadataDiffComm(Project project) {
        this.project = project;
    }

    public void createDiffAttrNodes(@NotNull Metadata it, @NotNull DefaultMutableTreeNode metaNode, boolean isScan) {
        Metadata metadata = it;
        if (metadata instanceof MdDomainObject domainObject) {
            createDiffAttributeNodes(domainObject, domainObject.getFields(), domainObject.getMethods(), metaNode, isScan);
        } else if (metadata instanceof MdDomainService domainService) {
            createDiffAttributeNodes(domainService, domainService.getFields(), domainService.getMethods(), metaNode, isScan);
        } else if (metadata instanceof MdApplicationService applicationService) {
            createDiffAttributeNodes(applicationService, applicationService.getFields(), applicationService.getMethods(), metaNode, isScan);
        } else if (metadata instanceof MdBizCapacityService bizCapacityService) {
            createDiffAttributeNodes(bizCapacityService, bizCapacityService.getFields(), bizCapacityService.getMethods(), metaNode, isScan);
        } else if (metadata instanceof MdCompileUnit customObject) {
            createDiffAttributeNodes(customObject, customObject.getFields(), customObject.getMethods(), metaNode, isScan);
        }
    }

    private void createDiffAttributeNodes(MdFile metadata, List<MdField> fields, List<MdMethod> methods, DefaultMutableTreeNode metaNode, boolean isScan) {
        addNameAndDescTree(metadata.getDisplayName(), metadata.getDescription(), metaNode);
        MdFile mdFile = metadata;
        if (mdFile instanceof MdDomainObject) {
            makeMdDomainObjectTree((MdDomainObject) metadata, metaNode);
        } else if (mdFile instanceof MdCompileUnit) {
            makeMdStructureObjectTree((MdCompileUnit) metadata, metaNode);
        } else if (mdFile instanceof MdDomainService) {
            DefaultMutableTreeNode methodsNode = new DefaultMutableTreeNode("领域服务操作");
            addMethodsTree(methods, methodsNode, false);
            metaNode.add(methodsNode);
        } else if (mdFile instanceof MdApplicationService) {
            DefaultMutableTreeNode methodsNode = new DefaultMutableTreeNode("应用服务操作");
            addMethodsTree(methods, methodsNode, isScan);
            metaNode.add(methodsNode);
        } else if (mdFile instanceof MdBizCapacityService) {
            DefaultMutableTreeNode methodsNode = new DefaultMutableTreeNode("业务能力操作");
            addMethodsTree(methods, methodsNode, false);
            metaNode.add(methodsNode);
        } else if (mdFile instanceof MdCompileUnit) {
            DefaultMutableTreeNode methodsNode = new DefaultMutableTreeNode("地定义对象操作");
            addMethodsTree(methods, methodsNode, false);
            metaNode.add(methodsNode);
        }
    }

    private void makeMdDomainObjectTree(MdDomainObject metadata, DefaultMutableTreeNode metaNode) {
        DefaultMutableTreeNode fieldsNode = new DefaultMutableTreeNode("对象属性");
        addFieldsTree(metadata.getFields(), fieldsNode);
        metaNode.add(fieldsNode);
        DefaultMutableTreeNode methodsNode = new DefaultMutableTreeNode("对象操作");
        addMethodsTree(metadata.getMethods(), methodsNode, false);
        metaNode.add(methodsNode);
    }

    private void makeMdStructureObjectTree(MdCompileUnit metadata, DefaultMutableTreeNode metaNode) {
        DefaultMutableTreeNode fieldsNode = new DefaultMutableTreeNode("对象属性");
        addFieldsTree(metadata.getFields(), fieldsNode);
        metaNode.add(fieldsNode);
    }

    private void addFieldsTree(List<MdField> fields, DefaultMutableTreeNode fieldNode) {
        for (MdField field : fields) {
            DefaultMutableTreeNode fieldType = new DefaultMutableTreeNode("类型：" + field.getTypeInfo().getPresentableText());
            addNameAndDescTree(field.getDisplayName(), field.getDescription(), fieldNode);
            fieldNode.add(fieldType);
        }
    }

    private void addMethodsTree(List<MdMethod> methods, DefaultMutableTreeNode methodsNode, boolean isScan) {

    }

    private void addNameAndDescTree(String name, String desc, DefaultMutableTreeNode node) {
        node.add(new DefaultMutableTreeNode("名称：" + name));
        node.add(new DefaultMutableTreeNode("描述：" + desc));
    }
}
