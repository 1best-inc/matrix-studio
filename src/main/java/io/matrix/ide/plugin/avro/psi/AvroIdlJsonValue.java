// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.Nullable;

public interface AvroIdlJsonValue extends PsiElement {

  @Nullable
  AvroIdlJsonArray getJsonArray();

  @Nullable
  AvroIdlJsonObject getJsonObject();

  @Nullable
  PsiElement getFloatLiteral();

  @Nullable
  PsiElement getIntLiteral();

}
