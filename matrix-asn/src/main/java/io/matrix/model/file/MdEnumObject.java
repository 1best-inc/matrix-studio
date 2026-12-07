package io.matrix.model.file;

import io.matrix.model.MdKind;
import io.matrix.model.code.EnumConstant;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashSet;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = false)
public class MdEnumObject extends MdFile {
    private final Set<EnumConstant> constants = new HashSet<>();

    public MdEnumObject() {
        setAssetType("ENUM_OBJECT");
    }

    @Override
    public MdKind getKind() {
        return MdKind.ENUM_OBJECT;
    }

    public void addConstant(String name) {
        constants.add(EnumConstant.of(name));
    }
}
