package io.matrix.parse.convert;

import io.matrix.avro.ElementKind;
import io.matrix.avro.Schema;
import io.matrix.model.file.MdEnumObject;
import io.matrix.parse.ParsingContext;

import java.util.List;

public class EnumRule extends BaseParsingRule<MdEnumObject> {
    @Override
    public MdEnumObject parse(ParsingContext context) {
        Schema schema = context.getElement();
        List<String> symbols = schema.getEnumSymbols();
        MdEnumObject mdEnum = new MdEnumObject();
        mdEnum.setName(schema.getName());
        mdEnum.setNamespace(schema.getNamespace());
        symbols.forEach(symbol -> mdEnum.addConstant(symbol));
        return mdEnum;
    }

    @Override
    public boolean match(ParsingContext context) {
        return context.getKind() == ElementKind.ENUM;
    }
}
