package io.matrix.idl.convert;

import io.matrix.model.Metadata;

public class MdModelConvertor {
    
    /**
     * 将Metadata转换为Avro元素
     * 
     * @param metadata 要转换的Metadata对象
     * @return 转换结果，包含生成的Schema、Protocol、Message等
     */
    public static Result convert(Metadata metadata) {
        if (metadata == null) {
            return Result.empty();
        }

        try {
            // 创建ToAvroVisitor实例
            ToAvroVisitor visitor = new ToAvroVisitor();
            // 使用访问者模式转换Metadata
            metadata.accept(visitor, null);
            // 返回转换结果
            return visitor.getResult();
        } catch (Exception e) {
            // 转换失败时返回空结果
            return Result.empty();
        }
    }
}
