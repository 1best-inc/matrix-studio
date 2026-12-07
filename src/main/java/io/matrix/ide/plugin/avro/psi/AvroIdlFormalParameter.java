// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface AvroIdlFormalParameter extends PsiElement {

  @NotNull
  List<AvroIdlWithSchemaProperties> getWithSchemaPropertiesList();

  @NotNull AvroIdlType getType();

  @Nullable AvroIdlVariableDeclarator getVariableDeclarator();

}
