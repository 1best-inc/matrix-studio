package io.matrix.ide.plugin.idl.editor;

import com.intellij.ide.navigationToolbar.StructureAwareNavBarModelExtension;
import com.intellij.lang.Language;
import com.intellij.psi.PsiElement;
import io.matrix.ide.plugin.idl.AvroIdlIcons;
import io.matrix.ide.plugin.idl.AvroIdlLanguage;
import io.matrix.ide.plugin.idl.psi.AvroIdlFile;
import io.matrix.ide.plugin.idl.psi.AvroIdlNameIdentifierOwner;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class AvroIdlStructureAwareNavbar extends StructureAwareNavBarModelExtension {
	@Override
	@NotNull
	protected Language getLanguage() {
		return AvroIdlLanguage.INSTANCE;
	}

	@Override
	@Nullable
	public String getPresentableText(Object object) {
		if (object instanceof AvroIdlFile) {
			return ((AvroIdlFile) object).getName();
		}
		if (object instanceof AvroIdlNameIdentifierOwner) {
			final String name = ((AvroIdlNameIdentifierOwner) object).getName();
			return name;
		}
		return null;
	}

	@Override
	@Nullable
	public Icon getIcon(Object object) {
		if (object instanceof PsiElement) {
			return AvroIdlIcons.getAvroIdlIcon((PsiElement) object);
		}
		return null;
	}
}
