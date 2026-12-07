// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.lang.ASTNode;
import com.intellij.navigation.ItemPresentation;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.util.IncorrectOperationException;
import io.matrix.ide.plugin.avro.psi.AvroIdlNamedSchemaDeclaration;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import io.matrix.ide.plugin.idl.psi.AvroIdlPsiUtil;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AvroIdlNamedSchemaDeclarationImpl extends AvroIdlWithSchemaPropertiesImpl implements AvroIdlNamedSchemaDeclaration {

  public AvroIdlNamedSchemaDeclarationImpl(@NotNull ASTNode node) {
    super(node);
  }

  @Override
  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitNamedSchemaDeclaration(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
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
  public @Nullable @NonNls String getFullName() {
    return AvroIdlPsiUtil.getFullName(this);
  }

  @Override
  public @NotNull ItemPresentation getPresentation() {
    return AvroIdlPsiUtil.getPresentation(this);
  }

  @Override
  public boolean isErrorType() {
    return AvroIdlPsiUtil.isErrorType(this);
  }

  @Override
  public void delete() throws IncorrectOperationException {
    AvroIdlPsiUtil.delete(this);
  }

}
