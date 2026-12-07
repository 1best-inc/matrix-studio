package io.matrix.ide.plugin.idl.editor;

import com.intellij.codeInsight.CodeInsightSettings;
import com.intellij.codeInsight.editorActions.BackspaceHandlerDelegate;
import com.intellij.codeInsight.editorActions.TypedHandlerUtil;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiFile;
import io.matrix.ide.plugin.avro.psi.AvroIdlTypes;
import io.matrix.ide.plugin.idl.psi.AvroIdlFile;
import org.jetbrains.annotations.NotNull;

import static io.matrix.ide.plugin.idl.editor.AvroIdlAngleBracketTypedHandler.INVALID_INSIDE_ANGLE;

public class AvroIdlAngleBracketBackspaceHandler extends BackspaceHandlerDelegate {
	@Override
	public void beforeCharDeleted(char c, @NotNull PsiFile file, @NotNull Editor editor) {
		// Nothing to do.
	}

	@Override
	public boolean charDeleted(char deletedChar, @NotNull PsiFile file, @NotNull Editor editor) {
		if (!CodeInsightSettings.getInstance().AUTOINSERT_PAIR_BRACKET) {
			return false;
		}
		if (!(file instanceof AvroIdlFile)) {
			return false;
		}

		if (deletedChar == '<') {
			var offset = editor.getCaretModel().getOffset();
			if (offset < 1 || offset >= editor.getDocument().getTextLength()) {
				return false;
			}
			TypedHandlerUtil.handleGenericLTDeletion(editor, offset, AvroIdlTypes.LEFT_ANGLE, AvroIdlTypes.RIGHT_ANGLE,
					INVALID_INSIDE_ANGLE);
			return true;
		}
		return false;
	}
}
