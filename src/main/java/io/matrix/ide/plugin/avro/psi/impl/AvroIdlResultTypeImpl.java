// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import io.matrix.ide.plugin.avro.psi.AvroIdlResultType;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import org.jetbrains.annotations.NotNull;

public class AvroIdlResultTypeImpl extends AvroIdlTypeImpl implements AvroIdlResultType {

  public AvroIdlResultTypeImpl(@NotNull ASTNode node) {
    super(node);
  }

  @Override
  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitResultType(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

}
