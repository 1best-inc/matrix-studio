package io.matrix.parse;

import io.matrix.model.Metadata;

/**
 * 从Avro Schema 转换成DDD模型
 */
public interface ParsingRule<T extends Metadata> {

    /**
     * 是否匹配
     *
     * @param context
     * @return
     */
    boolean match(ParsingContext context);

    /**
     * 解析
     *
     * @param context
     * @return
     */
    T parse(ParsingContext context);
}
