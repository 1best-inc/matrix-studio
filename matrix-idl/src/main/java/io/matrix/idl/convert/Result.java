package io.matrix.idl.convert;

import io.matrix.avro.AvroElement;
import io.matrix.avro.Protocol;
import io.matrix.avro.Schema;
import io.matrix.model.element.MdMethod;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 转换结果类
 * 提供便捷的访问方法来获取转换后的各种Avro元素
 */
@Data
public class Result {
    private final ToAvroVisitor visitor;
    private List<AvroElement> elements;
    private Map<String, Protocol> protocols;
    private Map<String, Schema> schemas;
    private Map<String, Protocol.Message> messages;

    public Result(ToAvroVisitor visitor) {
        this.visitor = visitor;
        this.schemas = new HashMap<>(visitor.getSchemaCache());
        this.protocols = new HashMap<>(visitor.getProtocolCache());
        this.messages = new HashMap<>(visitor.getMessageCache());

        // 构建elements列表
        this.elements = new ArrayList<>();
        this.elements.addAll(schemas.values());
        this.elements.addAll(protocols.values());
    }

    /**
     * 创建空的Result对象
     */
    public static Result empty() {
        return new Result(new ToAvroVisitor());
    }

    /**
     * 检查结果是否为空
     */
    public boolean isEmpty() {
        return elements.isEmpty() && schemas.isEmpty() &&
                protocols.isEmpty() && messages.isEmpty();
    }

    /**
     * 获取转换结果的总数
     */
    public int size() {
        return elements.size();
    }

    // ========== 便捷访问方法 ==========

    /**
     * 根据MdMethod获取对应的Protocol.Message
     *
     * @param method MdMethod对象
     * @return 对应的Protocol.Message，如果不存在则返回null
     */
    public Protocol.Message getMessageForMethod(MdMethod method) {
        if (method == null || method.getName() == null) {
            return null;
        }
        return messages.get(method.getName());
    }

    /**
     * 根据方法名获取Protocol.Message
     *
     * @param methodName 方法名
     * @return 对应的Protocol.Message，如果不存在则返回null
     */
    public Protocol.Message getMessageByName(String methodName) {
        return messages.get(methodName);
    }

    /**
     * 获取所有的Protocol.Message
     *
     * @return Protocol.Message列表
     */
    public List<Protocol.Message> getAllMessages() {
        return new ArrayList<>(messages.values());
    }

    /**
     * 根据Schema名称获取Schema
     *
     * @param schemaName Schema名称
     * @return 对应的Schema，如果不存在则返回null
     */
    public Schema getSchemaByName(String schemaName) {
        return schemas.get(schemaName);
    }

    /**
     * 获取所有的Schema
     *
     * @return Schema列表
     */
    public List<Schema> getAllSchemas() {
        return new ArrayList<>(schemas.values());
    }

    /**
     * 根据Protocol名称获取Protocol
     *
     * @param protocolName Protocol名称
     * @return 对应的Protocol，如果不存在则返回null
     */
    public Protocol getProtocolByName(String protocolName) {
        return protocols.get(protocolName);
    }

    /**
     * 获取所有的Protocol
     *
     * @return Protocol列表
     */
    public List<Protocol> getAllProtocols() {
        return new ArrayList<>(protocols.values());
    }

    /**
     * 根据类型过滤AvroElement
     *
     * @param elementClass 元素类型
     * @return 指定类型的元素列表
     */
    @SuppressWarnings("unchecked")
    public <T extends AvroElement> List<T> getElementsByType(Class<T> elementClass) {
        return elements.stream()
                .filter(elementClass::isInstance)
                .map(element -> (T) element)
                .collect(Collectors.toList());
    }

    /**
     * 检查是否包含指定名称的Schema
     *
     * @param schemaName Schema名称
     * @return 如果包含则返回true
     */
    public boolean hasSchema(String schemaName) {
        return schemas.containsKey(schemaName);
    }

    /**
     * 检查是否包含指定名称的Protocol
     *
     * @param protocolName Protocol名称
     * @return 如果包含则返回true
     */
    public boolean hasProtocol(String protocolName) {
        return protocols.containsKey(protocolName);
    }

    /**
     * 检查是否包含指定名称的Message
     *
     * @param messageName Message名称
     * @return 如果包含则返回true
     */
    public boolean hasMessage(String messageName) {
        return messages.containsKey(messageName);
    }

    /**
     * 获取转换统计信息
     *
     * @return 包含各种元素数量的统计信息
     */
    public ToAvroVisitor.ConversionStats getStats() {
        return new ToAvroVisitor.ConversionStats(
                schemas.size(),
                protocols.size(),
                messages.size(),
                elements.size()
        );
    }
}
