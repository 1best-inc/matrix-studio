package io.matrix.ide.plugin.idl.naming;

import io.matrix.ide.plugin.avro.psi.AvroIdlRecordDeclaration;
import io.matrix.ide.plugin.idl.TextBundle;
import io.matrix.ide.plugin.idl.psi.AvroIdlNameIdentifierOwner;

public class AvroIdlRecordNamingConvention extends AvroIdlNamingConvention {
	public AvroIdlRecordNamingConvention() {
		super(AvroIdlRecordDeclaration.class, 3, 32, IDENTIFIER_START_UPPERCASE);
	}

	@Override
	public String getElementDescription() {
		return TextBundle.message("naming.record");
	}

	@Override
	public boolean isApplicable(AvroIdlNameIdentifierOwner member) {
		// The shortcut operator prevents ClassCastExceptions
		return super.isApplicable(member) && ((AvroIdlRecordDeclaration) member).isErrorType();
	}
}
