// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.navigation.ItemPresentation;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.util.IncorrectOperationException;
import io.matrix.ide.plugin.avro.psi.AvroIdlEnumConstant;
import io.matrix.ide.plugin.avro.psi.AvroIdlIdentifier;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import io.matrix.ide.plugin.idl.psi.AvroIdlPsiUtil;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AvroIdlEnumConstantImpl extends ASTWrapperPsiElement implements AvroIdlEnumConstant {

  public AvroIdlEnumConstantImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitEnumConstant(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public AvroIdlIdentifier getIdentifier() {
    return findNotNullChildByClass(AvroIdlIdentifier.class);
  }

  @Override
  public @Nullable PsiElement getNameIdentifier() {
    return AvroIdlPsiUtil.getNameIdentifier(this);
  }

  @Override
  public int getTextOffset() {
    return AvroIdlPsiUtil.getTextOffset(this);
  }

  @Override
  public @Nullable @NonNls String getName() {
    return AvroIdlPsiUtil.getName(this);
  }

  @Override
  public PsiElement setName(@NonNls @NotNull String name) throws IncorrectOperationException {
    return AvroIdlPsiUtil.setName(this, name);
  }

  @Override
  public @NotNull ItemPresentation getPresentation() {
    return AvroIdlPsiUtil.getPresentation(this);
  }

}
