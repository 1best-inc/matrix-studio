// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi;

import com.intellij.psi.PsiListLikeElement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface AvroIdlJsonArray extends PsiListLikeElement {

  @NotNull
  List<AvroIdlJsonValue> getJsonValueList();

  @NotNull List<AvroIdlJsonValue> getComponents();

}
