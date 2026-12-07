package io.matrix.model;

import io.matrix.model.element.MdAnnotation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 元数据注解器
 */
public interface MdAnnotator {

    /**
     * 获取注解
     */
    List<MdAnnotation> getAnnotations();

    /**
     * 获取主注解
     */
    default String getPrimaryAnnotation() {
        return null;
    }

    /**
     * 设置主注解
     */
    default void setPrimaryAnnotation(MdAnnotation annotation) {

    }

    /**
     * 设置注解
     */
    void setAnnotations(List<MdAnnotation> annotations);

    /**
     * 设置所有属性
     */
    default void setAllProps(Map<String, List<?>> annoMap) {
        if (null != annoMap) {
            List<MdAnnotation> annotations = new ArrayList<>();
            annoMap.forEach((key, value) -> {
                if (null == value) {
                    return;
                }
                for (Object v : value) {
                    MdAnnotation annotation = MdAnnotation.of(key, v);
                    if (match(getPrimaryAnnotation(), key)) {
                        setPrimaryAnnotation(annotation);
                    }
                    annotations.add(annotation);
                }
            });
            setAnnotations(annotations);
        }
    }

    default boolean match(String fileAnno, String primaryAnno) {
        if (null != fileAnno && fileAnno.equalsIgnoreCase(primaryAnno)) {
            return true;
        }
        if ("CompileUnit".equalsIgnoreCase(fileAnno)) {
            return "Command".equalsIgnoreCase(primaryAnno)
                    || "Query".equalsIgnoreCase(primaryAnno)
                    || "DomainEvent".equalsIgnoreCase(primaryAnno);
        }
        return false;
    }

    /**
     * 获取扩展信息
     */
    MdExtInfo getExt();

    // 获取第一个有对应Key的属性
    default <T> T getFirstProperty(String key, T defaultValue) {
        return getProperty(null, key, defaultValue);
    }

    default <T> T getFirstProperty(String key) {
        return getProperty(null, key, null);
    }

    /*
     * 获取指定注解的属性
     */
    default <T> T getProperty(String annoName, String key, T defaultValue) {
        MdAnnotation annotation = getAnnotations().stream()
                .filter(a -> (null == annoName && null != a.getProperty(key)) || a.getName().equals(annoName))
                .findFirst()
                .orElse(null);
        if (null != annotation) {
            return annotation.getProperty(key, defaultValue);
        }
        return defaultValue;
    }

    /**
     * 获取主注解中的属性
     */
    default <T> T getPrimaryProperty(String key, T defaultValue) {
        return getProperty(getPrimaryAnnotation(), key, defaultValue);
    }
}
