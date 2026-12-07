// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.psi.PsiElement;
import com.intellij.util.IncorrectOperationException;
import io.matrix.ide.plugin.idl.psi.AvroIdlNamespaceIdentifierOwner;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface AvroIdlNamespaceDeclaration extends AvroIdlNamespaceIdentifierOwner {

  @Nullable
  AvroIdlIdentifier getIdentifier();

  @Nullable PsiElement getNameIdentifier();

  int getTextOffset();

  @Nullable @NonNls String getName();

  PsiElement setName(@NonNls @NotNull String name) throws IncorrectOperationException;

}
