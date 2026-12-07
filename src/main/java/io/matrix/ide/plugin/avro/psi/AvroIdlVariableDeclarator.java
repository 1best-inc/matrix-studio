// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.navigation.ItemPresentation;
import com.intellij.psi.PsiElement;
import com.intellij.util.IncorrectOperationException;
import io.matrix.ide.plugin.idl.psi.AvroIdlAnnotatedNameIdentifierOwner;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface AvroIdlVariableDeclarator extends AvroIdlWithSchemaProperties, AvroIdlAnnotatedNameIdentifierOwner {

  @Nullable
  AvroIdlIdentifier getIdentifier();

  @Nullable
  AvroIdlJsonValue getJsonValue();

  @Nullable PsiElement getNameIdentifier();

  int getTextOffset();

  @Nullable @NonNls String getName();

  PsiElement setName(@NonNls @NotNull String name) throws IncorrectOperationException;

  @NotNull ItemPresentation getPresentation();

}
