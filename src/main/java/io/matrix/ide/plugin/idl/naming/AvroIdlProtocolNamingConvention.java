package io.matrix.ide.plugin.idl.naming;

import io.matrix.ide.plugin.avro.psi.AvroIdlProtocolDeclaration;
import io.matrix.ide.plugin.idl.TextBundle;

public class AvroIdlProtocolNamingConvention extends AvroIdlNamingConvention {
	public AvroIdlProtocolNamingConvention() {
		super(AvroIdlProtocolDeclaration.class, 3, 32, IDENTIFIER_START_UPPERCASE);
	}

	@Override
	public String getElementDescription() {
		return TextBundle.message("naming.protocol");
	}
}
