package io.matrix.ide.plugin.idea.toolwindow;

import com.intellij.openapi.project.Project;
import io.matrix.model.MdKind;
import io.matrix.model.Metadata;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.tree.DefaultMutableTreeNode;
import java.util.Comparator;
import java.util.List;

public final class MetadataComm {
    private final Project project;

    public MetadataComm(Project project) {
        this.project = project;
    }

    public final Project getProject() {
        return this.project;
    }

    public void createAttrNodes(@NotNull Metadata metadata, @NotNull DefaultMutableTreeNode metaNode, @Nullable Object list) {
        if (metadata instanceof MdDomainObject domainObject) {
            createAttributeNodes(domainObject.getFields(), domainObject.getMethods(), metaNode, list);
        } else if (metadata instanceof MdDomainEvent domainEvent) {
            createAttributeNodes(domainEvent.getFields(), domainEvent.getMethods(), metaNode, list);
        } else if (metadata instanceof MdDomainService domainService) {
            createAttributeNodes(domainService.getFields(), domainService.getMethods(), metaNode, list);
        } else if (metadata instanceof MdDataModel dataModel) {
            createAttributeNodes(dataModel.getFields(), dataModel.getMethods(), metaNode, list);
        } else if (metadata instanceof MdApplicationService applicationService) {
            createAttributeNodes(applicationService.getFields(), applicationService.getMethods(), metaNode, list);
        } else if (metadata instanceof MdBizCapacityService bizCapacityService) {
            createAttributeNodes(bizCapacityService.getFields(), bizCapacityService.getMethods(), metaNode, list);
        } else if (metadata instanceof MdCompileUnit customObject) {
            createAttributeNodes(customObject.getFields(), customObject.getMethods(), metaNode, list);
        } else if (metadata instanceof MdDomainEventConsumer domainEventConsumer) {
            createDomainEventConsumer(domainEventConsumer, metaNode, list);
        }
    }

    private void createDomainEventConsumer(MdDomainEventConsumer listener, DefaultMutableTreeNode metaNode, Object list) {

    }

    private void createAttributeNodes(List<MdField> fields, List<MdMethod> methods, DefaultMutableTreeNode metaNode, Object list) {
        if (fields != null) {
            for (MdField field : fields) {
                DefaultMutableTreeNode fieldNode = new DefaultMutableTreeNode(field);
                metaNode.add(fieldNode);
            }
        }
        if (methods != null) {
            for (MdMethod method : methods) {
                DefaultMutableTreeNode methodNode = new DefaultMutableTreeNode(method);
                metaNode.add(methodNode);
            }
        }
    }

    public static class CompareByKind implements Comparator<DefaultMutableTreeNode> {
        @Override
        public int compare(DefaultMutableTreeNode o1, DefaultMutableTreeNode o2) {
            return MdKind.compare(getKind(o1), getKind(o2));
        }

        private MdKind getKind(DefaultMutableTreeNode node) {
            Object userObject = node.getUserObject();
            if (userObject instanceof MdKind kind) {
                return kind;
            } else if (userObject instanceof Metadata metadata) {
                return metadata.getKind();
            }
            return MdKind.UNKNOWN;
        }
    }
}
