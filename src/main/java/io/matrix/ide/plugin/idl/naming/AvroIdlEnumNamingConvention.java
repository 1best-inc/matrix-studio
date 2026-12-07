package io.matrix.ide.plugin.idl.naming;

import io.matrix.ide.plugin.avro.psi.AvroIdlEnumDeclaration;
import io.matrix.ide.plugin.idl.TextBundle;

public class AvroIdlEnumNamingConvention extends AvroIdlNamingConvention {
	public AvroIdlEnumNamingConvention() {
		super(AvroIdlEnumDeclaration.class, 3, 32, IDENTIFIER_START_UPPERCASE);
	}

	@Override
	public String getElementDescription() {
		return TextBundle.message("naming.enum");
	}
}
