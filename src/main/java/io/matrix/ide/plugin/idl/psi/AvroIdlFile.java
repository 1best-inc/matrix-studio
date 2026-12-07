package io.matrix.ide.plugin.idl.psi;

import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.psi.FileViewProvider;
import io.matrix.ide.plugin.idl.AvroIdlFileType;
import io.matrix.ide.plugin.idl.AvroIdlLanguage;
import org.jetbrains.annotations.NotNull;

public class AvroIdlFile extends PsiFileBase {
	public AvroIdlFile(@NotNull FileViewProvider viewProvider) {
		super(viewProvider, AvroIdlLanguage.INSTANCE);
	}

	@Override
	@NotNull
	public FileType getFileType() {
		return AvroIdlFileType.INSTANCE;
	}

	@Override
	public String toString() {
		return "Avro IDL file";
	}
}
