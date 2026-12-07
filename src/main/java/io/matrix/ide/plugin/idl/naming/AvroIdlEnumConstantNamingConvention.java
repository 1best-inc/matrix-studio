package io.matrix.ide.plugin.idl.naming;

import io.matrix.ide.plugin.avro.psi.AvroIdlEnumConstant;
import io.matrix.ide.plugin.idl.TextBundle;

public class AvroIdlEnumConstantNamingConvention extends AvroIdlNamingConvention {
	public AvroIdlEnumConstantNamingConvention() {
		super(AvroIdlEnumConstant.class, 3, 32, "[A-Z][A-Z0-9_]*[A-Z0-9]");
	}

	@Override
	public String getElementDescription() {
		return TextBundle.message("naming.enum.constant");
	}
}
