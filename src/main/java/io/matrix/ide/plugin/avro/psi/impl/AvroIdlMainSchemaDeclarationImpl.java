// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import io.matrix.ide.plugin.avro.psi.AvroIdlMainSchemaDeclaration;
import io.matrix.ide.plugin.avro.psi.AvroIdlType;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AvroIdlMainSchemaDeclarationImpl extends ASTWrapperPsiElement implements AvroIdlMainSchemaDeclaration {

  public AvroIdlMainSchemaDeclarationImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitMainSchemaDeclaration(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public AvroIdlType getType() {
    return findChildByClass(AvroIdlType.class);
  }

}
