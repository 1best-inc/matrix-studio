// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonArray;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonObject;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonValue;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static io.matrix.ide.plugin.avro.psi.AvroIdlTypes.FLOAT_LITERAL;
import static io.matrix.ide.plugin.avro.psi.AvroIdlTypes.INT_LITERAL;

public class AvroIdlJsonValueImpl extends ASTWrapperPsiElement implements AvroIdlJsonValue {

  public AvroIdlJsonValueImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitJsonValue(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public AvroIdlJsonArray getJsonArray() {
    return findChildByClass(AvroIdlJsonArray.class);
  }

  @Override
  @Nullable
  public AvroIdlJsonObject getJsonObject() {
    return findChildByClass(AvroIdlJsonObject.class);
  }

  @Override
  @Nullable
  public PsiElement getFloatLiteral() {
    return findChildByType(FLOAT_LITERAL);
  }

  @Override
  @Nullable
  public PsiElement getIntLiteral() {
    return findChildByType(INT_LITERAL);
  }

}
