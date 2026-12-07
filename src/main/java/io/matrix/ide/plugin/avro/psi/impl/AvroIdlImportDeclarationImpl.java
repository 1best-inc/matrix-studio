// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import io.matrix.ide.plugin.avro.psi.AvroIdlImportDeclaration;
import io.matrix.ide.plugin.avro.psi.AvroIdlImportType;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonStringLiteral;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AvroIdlImportDeclarationImpl extends ASTWrapperPsiElement implements AvroIdlImportDeclaration {

  public AvroIdlImportDeclarationImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitImportDeclaration(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public AvroIdlImportType getImportType() {
    return findChildByClass(AvroIdlImportType.class);
  }

  @Override
  @Nullable
  public AvroIdlJsonStringLiteral getJsonStringLiteral() {
    return findChildByClass(AvroIdlJsonStringLiteral.class);
  }

}
