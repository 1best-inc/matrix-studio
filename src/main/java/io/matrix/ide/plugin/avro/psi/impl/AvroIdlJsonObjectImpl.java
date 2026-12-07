// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.util.PsiTreeUtil;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonObject;
import io.matrix.ide.plugin.avro.psi.AvroIdlJsonPair;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import io.matrix.ide.plugin.idl.psi.AvroIdlPsiUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AvroIdlJsonObjectImpl extends ASTWrapperPsiElement implements AvroIdlJsonObject {

  public AvroIdlJsonObjectImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitJsonObject(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof AvroIdlVisitor) accept((AvroIdlVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public List<AvroIdlJsonPair> getJsonPairList() {
    return PsiTreeUtil.getChildrenOfTypeAsList(this, AvroIdlJsonPair.class);
  }

  @Override
  public @NotNull List<AvroIdlJsonPair> getComponents() {
    return AvroIdlPsiUtil.getComponents(this);
  }

}
