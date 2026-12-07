package io.matrix.ide.plugin.idl.syntax;

import com.intellij.json.JsonParserDefinition;
import com.intellij.json.psi.impl.JsonFileImpl;
import com.intellij.psi.FileViewProvider;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IFileElementType;
import io.matrix.ide.plugin.idl.AvroSchemaLanguage;
import org.jetbrains.annotations.NotNull;

public class AvroSchemaParserDefinition extends JsonParserDefinition {
	public static final IFileElementType FILE = new IFileElementType(AvroSchemaLanguage.INSTANCE);

	@Override
	public @NotNull IFileElementType getFileNodeType() {
		return FILE;
	}

	@Override
	public @NotNull PsiFile createFile(@NotNull FileViewProvider fileViewProvider) {
		return new JsonFileImpl(fileViewProvider, AvroSchemaLanguage.INSTANCE);
	}
}
