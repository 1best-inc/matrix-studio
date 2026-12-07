package io.matrix.ide.plugin.idl.editor;

import com.intellij.lang.BracePair;
import com.intellij.lang.PairedBraceMatcher;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IElementType;
import io.matrix.ide.plugin.avro.psi.AvroIdlArrayType;
import io.matrix.ide.plugin.avro.psi.AvroIdlMapType;
import io.matrix.ide.plugin.avro.psi.AvroIdlTypes;
import io.matrix.ide.plugin.avro.psi.AvroIdlUnionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AvroIdlPairedBraceMatcher implements PairedBraceMatcher {

	private static final BracePair[] PAIRS = new BracePair[]{
			new BracePair(AvroIdlTypes.LEFT_BRACE, AvroIdlTypes.RIGHT_BRACE, true),
			new BracePair(AvroIdlTypes.LEFT_BRACKET, AvroIdlTypes.RIGHT_BRACKET, false),
			new BracePair(AvroIdlTypes.LEFT_PAREN, AvroIdlTypes.LEFT_PAREN, false),
			new BracePair(AvroIdlTypes.LEFT_ANGLE, AvroIdlTypes.RIGHT_ANGLE, false)
	};

	@Override
	public @NotNull BracePair[] getPairs() {
		return PAIRS;
	}

	@Override
	public boolean isPairedBracesAllowedBeforeType(@NotNull IElementType lbraceType,
	                                               @Nullable IElementType contextType) {
		return true;
	}

	@Override
	public int getCodeConstructStart(PsiFile file, int openingBraceOffset) {
		final PsiElement element = file.findElementAt(openingBraceOffset);
		if (element instanceof AvroIdlArrayType || element instanceof AvroIdlMapType ||
				element instanceof AvroIdlUnionType) {
			return element.getNode().getStartOffset();
		} else {
			return openingBraceOffset;
		}
	}
}
