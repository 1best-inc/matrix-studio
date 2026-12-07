package io.matrix.model.code;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(of = {"name"})
public class EnumConstant {
    private String name;
    private String desc;
    private Integer ordinal;

    public static EnumConstant of(String name, String desc, Integer ordinal) {
        EnumConstant enumConstant = new EnumConstant();
        enumConstant.setName(name);
        enumConstant.setDesc(desc);
        enumConstant.setOrdinal(ordinal);
        return enumConstant;
    }

    public static EnumConstant of(String name, String desc) {
        return of(name, desc, null);
    }

    public static EnumConstant of(String name) {
        return of(name, null, null);
    }
}
