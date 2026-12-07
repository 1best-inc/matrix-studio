package io.matrix.annotation;

public enum PersistStrategy {
    /**
     * 单独建表存储
     * 适用于：Entity、AggregateRoot
     * 生成独立的数据库表
     */
    SEPARATE_TABLE,
    /**
     * 展开为多个字段
     * 适用于：ValueObject
     * 将对象属性展开为父表的多个列
     */
    EXPAND_COLUMNS,
    /**
     * 嵌入式存储
     * 适用于：值对象存储为Json字段
     * 作为其他实体的一部分存储，不独立建表
     */
    EMBEDDED,
    /**
     * 不持久化
     * 适用于：临时对象、计算结果对象
     * 仅存在于内存中，不进行数据库存储
     */
    TRANSIENT,
    /**
     * 继承存储
     * 适用于：使用领域对象默认存储策略
     */
    INHERIT;
}
