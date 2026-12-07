// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.navigation.ItemPresentation;
import com.intellij.psi.PsiElement;
import com.intellij.util.IncorrectOperationException;
import io.matrix.ide.plugin.idl.psi.AvroIdlNamespacedNameIdentifierOwner;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface AvroIdlNamedSchemaDeclaration extends AvroIdlWithSchemaProperties, AvroIdlNamespacedNameIdentifierOwner {

  @Nullable PsiElement getNameIdentifier();

  int getTextOffset();

  @Nullable @NonNls String getName();

  PsiElement setName(@NonNls @NotNull String name) throws IncorrectOperationException;

  @Nullable @NonNls String getFullName();

  @NotNull ItemPresentation getPresentation();

  boolean isErrorType();

  void delete() throws IncorrectOperationException;

}
