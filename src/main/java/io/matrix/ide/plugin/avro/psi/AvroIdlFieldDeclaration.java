// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.psi.PsiListLikeElement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface AvroIdlFieldDeclaration extends PsiListLikeElement {

  @NotNull
  List<AvroIdlWithSchemaProperties> getWithSchemaPropertiesList();

  @NotNull AvroIdlType getType();

  @NotNull List<AvroIdlVariableDeclarator> getVariableDeclaratorList();

  @NotNull List<AvroIdlVariableDeclarator> getComponents();

}
