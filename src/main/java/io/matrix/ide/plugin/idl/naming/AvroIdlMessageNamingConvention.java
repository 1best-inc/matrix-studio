package io.matrix.ide.plugin.idl.naming;

import io.matrix.ide.plugin.avro.psi.AvroIdlMessageDeclaration;
import io.matrix.ide.plugin.idl.TextBundle;

public class AvroIdlMessageNamingConvention extends AvroIdlNamingConvention {
	public AvroIdlMessageNamingConvention() {
		super(AvroIdlMessageDeclaration.class, 3, 32, IDENTIFIER_START_LOWERCASE);
	}

	@Override
	public String getElementDescription() {
		return TextBundle.message("naming.message");
	}
}
