// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.util.PsiTreeUtil;
import io.matrix.ide.plugin.avro.psi.*;
import io.matrix.ide.plugin.idl.psi.AvroIdlPsiUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AvroIdlFieldDeclarationImpl extends ASTWrapperPsiElement implements AvroIdlFieldDeclaration {

  public AvroIdlFieldDeclarationImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitFieldDeclaration(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public List<AvroIdlWithSchemaProperties> getWithSchemaPropertiesList() {
    return PsiTreeUtil.getChildrenOfTypeAsList(this, AvroIdlWithSchemaProperties.class);
  }

  @Override
  public @NotNull AvroIdlType getType() {
    return AvroIdlPsiUtil.getType(this);
  }

  @Override
  public @NotNull List<AvroIdlVariableDeclarator> getVariableDeclaratorList() {
    return AvroIdlPsiUtil.getVariableDeclaratorList(this);
  }

  @Override
  public @NotNull List<AvroIdlVariableDeclarator> getComponents() {
    return AvroIdlPsiUtil.getComponents(this);
  }

}
