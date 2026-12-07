// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonPair;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonValue;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static io.matrix.ide.plugin.avro.psi.AvroIdlTypes.STRING_LITERAL;

public class AvroIdlJsonPairImpl extends ASTWrapperPsiElement implements AvroIdlJsonPair {

  public AvroIdlJsonPairImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitJsonPair(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public AvroIdlJsonValue getJsonValue() {
    return findChildByClass(AvroIdlJsonValue.class);
  }

  @Override
  @NotNull
  public PsiElement getStringLiteral() {
    return findNotNullChildByType(STRING_LITERAL);
  }

}
