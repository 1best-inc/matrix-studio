// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface AvroIdlProtocolBody extends PsiElement {

  @NotNull
  List<AvroIdlImportDeclaration> getImportDeclarationList();

  @NotNull
  List<AvroIdlWithSchemaProperties> getWithSchemaPropertiesList();

  @NotNull List<AvroIdlNamedSchemaDeclaration> getNamedSchemaDeclarationList();

  @NotNull List<AvroIdlMessageDeclaration> getMessageDeclarationList();

}
