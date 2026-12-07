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

public class AvroIdlProtocolBodyImpl extends ASTWrapperPsiElement implements AvroIdlProtocolBody {

  public AvroIdlProtocolBodyImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitProtocolBody(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public List<AvroIdlImportDeclaration> getImportDeclarationList() {
    return PsiTreeUtil.getChildrenOfTypeAsList(this, AvroIdlImportDeclaration.class);
  }

  @Override
  @NotNull
  public List<AvroIdlWithSchemaProperties> getWithSchemaPropertiesList() {
    return PsiTreeUtil.getChildrenOfTypeAsList(this, AvroIdlWithSchemaProperties.class);
  }

  @Override
  public @NotNull List<AvroIdlNamedSchemaDeclaration> getNamedSchemaDeclarationList() {
    return AvroIdlPsiUtil.getNamedSchemaDeclarationList(this);
  }

  @Override
  public @NotNull List<AvroIdlMessageDeclaration> getMessageDeclarationList() {
    return AvroIdlPsiUtil.getMessageDeclarationList(this);
  }

}
