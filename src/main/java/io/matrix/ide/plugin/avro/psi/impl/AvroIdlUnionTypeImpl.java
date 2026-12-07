// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.util.PsiTreeUtil;
import io.matrix.ide.plugin.avro.psi.AvroIdlType;
import io.matrix.ide.plugin.avro.psi.AvroIdlUnionType;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import io.matrix.ide.plugin.idl.psi.AvroIdlPsiUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AvroIdlUnionTypeImpl extends AvroIdlTypeImpl implements AvroIdlUnionType {

  public AvroIdlUnionTypeImpl(@NotNull ASTNode node) {
    super(node);
  }

  @Override
  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitUnionType(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public List<AvroIdlType> getTypeList() {
    return PsiTreeUtil.getChildrenOfTypeAsList(this, AvroIdlType.class);
  }

  @Override
  public @NotNull List<AvroIdlType> getComponents() {
    return AvroIdlPsiUtil.getComponents(this);
  }

}
