package io.matrix.model.archetype;

import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdIdlFormat extends MdArchetypeElement {
    private static List<List<OutputItem>> defaultFiles = null;
    // IDL文件分组
    private String group = "domain";
    /**
     * 输出格式定义
     * <p>
     * A,B(E,F),C
     */
    private List<String> files;

    static {
        defaultFiles = new ArrayList<>();
    }

    @Override
    public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
        return null;
    }

    @Override
    public <A> void accept(VoidVisitor<A> v, A arg) {

    }

    public List<List<OutputItem>> getFiles() {
        if (files == null || files.isEmpty()) {
            return defaultFiles;
        }
        List<List<OutputItem>> result = new ArrayList<>();
        for (String line : files) {
            List<OutputItem> items = convert(line);
            if (items != null && !items.isEmpty()) {
                result.add(items);
            }
        }
        return result;
    }

    public List<OutputItem> getFirstFile() {
        List<List<OutputItem>> files = getFiles();
        if (files != null && !files.isEmpty()) {
            return files.get(0);
        }
        return null;
    }

    // 将格式：A,B(E,F),C转换为OutputFile
    public static List<OutputItem> convert(String line) {
        if (line == null || line.trim().isEmpty()) {
            return Collections.emptyList();
        }

        List<OutputItem> rootList = new ArrayList<>();
        List<OutputItem> currentList = rootList;
        Stack<OutputItem> stack = new Stack<>();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ',') {
                if (sb.length() > 0) {
                    OutputItem item = new OutputItem();
                    item.setAsset(sb.toString().trim());
                    currentList.add(item);
                    sb.setLength(0);
                }
            } else if (c == '(') {
                OutputItem parent = new OutputItem();
                if (sb.length() > 0) {
                    parent.setAsset(sb.toString().trim());
                    sb.setLength(0);
                }
                parent.setChildren(new ArrayList<>());
                currentList.add(parent);
                stack.push(parent);
                currentList = parent.getChildren();
            } else if (c == ')') {
                if (sb.length() > 0) {
                    OutputItem item = new OutputItem();
                    item.setAsset(sb.toString().trim());
                    currentList.add(item);
                    sb.setLength(0);
                }
                if (!stack.isEmpty()) {
                    stack.pop();
                    if (stack.isEmpty()) {
                        currentList = rootList;
                    } else {
                        currentList = stack.peek().getChildren();
                    }
                }
            } else {
                sb.append(c);
            }
        }

        if (sb.length() > 0) {
            OutputItem item = new OutputItem();
            item.setAsset(sb.toString().trim());
            currentList.add(item);
        }

        return rootList;
    }

    // 每一项输出Idl用---隔开
    // 子项包含在父Protocol中
    @Data
    public static class OutputItem {
        private String asset;
        private List<OutputItem> children;

        public boolean isProtocol() {
            if (null != children && !children.isEmpty()) {
                return true;
            }
            switch (asset) {
                case "BIZ_CAPACITY_API":
                case "BIZ_CAPACITY_CONTROLLER":
                case "BIZ_CAPACITY_DUBBO":
                case "APPLICATION_SERVICE":
                case "DOMAIN_SERVICE":
                case "DOMAIN_EVENT_CONSUMER":
                case "JOB_PROCESSOR":
                case "CONVERTOR":
                case "GATEWAY_REPOSITORY":
                case "DATABASE_MAPPER":
                case "GATEWAY_CLIENT":
                case "GATEWAY_CLIENT_IMPL":
                case "GATEWAY_REPO_IMPL":
                case "EXTENSION_POINT":
                case "ENTITY_MANAGER":
                    return true;
                default:
                    return false;
            }
        }
    }
}
