package io.matrix.ide.plugin.idl.naming;

import io.matrix.ide.plugin.avro.psi.AvroIdlVariableDeclarator;
import io.matrix.ide.plugin.idl.TextBundle;

public class AvroIdlFieldNamingConvention extends AvroIdlNamingConvention {
	public AvroIdlFieldNamingConvention() {
		super(AvroIdlVariableDeclarator.class, 3, 32, IDENTIFIER_START_LOWERCASE);
	}

	@Override
	public String getElementDescription() {
		return TextBundle.message("naming.field");
	}
}
