package io.matrix.ide.plugin.idl.psi;

import com.intellij.psi.tree.IElementType;
import io.matrix.ide.plugin.idl.AvroIdlLanguage;

public class AvroIdlElementType extends IElementType {
	public AvroIdlElementType(String debugName) {
		super(debugName, AvroIdlLanguage.INSTANCE);
	}
}
