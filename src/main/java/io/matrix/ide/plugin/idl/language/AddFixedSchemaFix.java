package io.matrix.ide.plugin.idl.language;

import com.intellij.psi.PsiElement;
import io.matrix.ide.plugin.idl.TextBundle;

public class AddFixedSchemaFix extends AddDeclarationFix {

	public AddFixedSchemaFix(PsiElement element, String identifier) {
		super(element, TextBundle.message("syntax.unknown.schema.fixFixed"),
				String.format("\n\tfixed %s(/*focus*/);\n", identifier));
	}
}
