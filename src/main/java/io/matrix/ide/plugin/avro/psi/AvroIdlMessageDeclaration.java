// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.navigation.ItemPresentation;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiListLikeElement;
import com.intellij.util.IncorrectOperationException;
import io.matrix.ide.plugin.idl.psi.AvroIdlNameIdentifierOwner;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface AvroIdlMessageDeclaration extends AvroIdlWithSchemaProperties, AvroIdlNameIdentifierOwner, PsiListLikeElement {

  @NotNull
  List<AvroIdlFormalParameter> getFormalParameterList();

  @Nullable
  AvroIdlIdentifier getIdentifier();

  @Nullable
  AvroIdlMessageAttributes getMessageAttributes();

  @NotNull
  AvroIdlType getType();

  @Nullable PsiElement getNameIdentifier();

  int getTextOffset();

  @Nullable @NonNls String getName();

  PsiElement setName(@NonNls @NotNull String name) throws IncorrectOperationException;

  @NotNull ItemPresentation getPresentation();

  @NotNull List<AvroIdlFormalParameter> getComponents();

}
