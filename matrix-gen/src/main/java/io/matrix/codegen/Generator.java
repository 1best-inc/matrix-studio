package io.matrix.codegen;

import io.matrix.model.MdBlueprint;

import java.util.Map;

public interface Generator {
    /**
     * 扩展点标识
     */
    String EXTENSION_KEY = "EXT_" + Generator.class.getName();

    /**
     * 获取生成设置
     */
    GenerateSetting getSetting();

    /**
     * 设置生成设置
     */
    void setSetting(GenerateSetting setting);

    /**
     * 根据不同模式进行执行如：测试下的同步执行或Idea环境的异步执行（多线程）等
     */
    GenerateContext execute(MdBlueprint blueprint, Map<String, Object> hintMap, String generateAction);

    /**
     * 默认执行
     */
    default GenerateContext execute(MdBlueprint blueprint, Map<String, Object> hintMap) {
        return execute(blueprint, hintMap, null);
    }
}
