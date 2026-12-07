// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.util.PsiTreeUtil;
import io.matrix.ide.plugin.avro.psi.AvroIdlMessageAttributeThrows;
import io.matrix.ide.plugin.avro.psi.AvroIdlMessageAttributes;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AvroIdlMessageAttributesImpl extends ASTWrapperPsiElement implements AvroIdlMessageAttributes {

  public AvroIdlMessageAttributesImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitMessageAttributes(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public List<AvroIdlMessageAttributeThrows> getMessageAttributeThrowsList() {
    return PsiTreeUtil.getChildrenOfTypeAsList(this, AvroIdlMessageAttributeThrows.class);
  }

}
