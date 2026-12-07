package io.matrix.model.element;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/24
 * @description 描述
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class MdDataField extends MdField {
    private String marshalName;
    private String defaultValue;
    private Integer maxLength;
    private Integer minLength;
    private Integer size;
    private Boolean multiValue = Boolean.valueOf(false);
    private Integer precision;
    private Long sequence;
    private Integer scale;
}
