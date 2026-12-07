package io.matrix.ide.plugin.idl.naming;

import io.matrix.ide.plugin.avro.psi.AvroIdlFixedDeclaration;
import io.matrix.ide.plugin.idl.TextBundle;

public class AvroIdlFixedNamingConvention extends AvroIdlNamingConvention {
	public AvroIdlFixedNamingConvention() {
		super(AvroIdlFixedDeclaration.class, 3, 32, IDENTIFIER_START_UPPERCASE);
	}

	@Override
	public String getElementDescription() {
		return TextBundle.message("naming.fixed");
	}
}
