// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.PsiReference;
import com.intellij.psi.impl.source.resolve.reference.impl.providers.PsiFileReference;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonStringLiteral;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import io.matrix.ide.plugin.idl.psi.AvroIdlPsiUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static io.matrix.ide.plugin.avro.psi.AvroIdlTypes.STRING_LITERAL;

public class AvroIdlJsonStringLiteralImpl extends AvroIdlJsonValueImpl implements AvroIdlJsonStringLiteral {

  public AvroIdlJsonStringLiteralImpl(@NotNull ASTNode node) {
    super(node);
  }

  @Override
  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitJsonStringLiteral(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public PsiElement getStringLiteral() {
    return findNotNullChildByType(STRING_LITERAL);
  }

  @Override
  public @Nullable Object getValue() {
    return AvroIdlPsiUtil.getValue(this);
  }

  @Override
  public @Nullable PsiFileReference getReference() {
    return AvroIdlPsiUtil.getReference(this);
  }

  @Override
  public @NotNull PsiReference[] getReferences() {
    return AvroIdlPsiUtil.getReferences(this);
  }

  @Override
  public @Nullable PsiFileReference getLastFileReference() {
    return AvroIdlPsiUtil.getLastFileReference(this);
  }

}
