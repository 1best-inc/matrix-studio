// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import io.matrix.ide.plugin.avro.psi.AvroIdlType;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import io.matrix.ide.plugin.idl.psi.AvroIdlPsiUtil;
import org.jetbrains.annotations.NotNull;

public abstract class AvroIdlTypeImpl extends AvroIdlWithSchemaPropertiesImpl implements AvroIdlType {

  public AvroIdlTypeImpl(@NotNull ASTNode node) {
    super(node);
  }

  @Override
  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitType(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  public boolean isOptional() {
    return AvroIdlPsiUtil.isOptional(this);
  }

  @Override
  public boolean isNull() {
    return AvroIdlPsiUtil.isNull(this);
  }

}
