// This is a generated file. Not intended for manual editing.
package io.matrix.ide.plugin.avro.psi.impl;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import io.matrix.ide.plugin.avro.psi.AvroIdlIdentifier;
import io.matrix.ide.plugin.avro.psi.AvroIdlMessageAttributeThrows;
import io.matrix.ide.plugin.avro.psi.AvroIdlVisitor;
import io.matrix.ide.plugin.idl.language.AvroIdlNamedSchemaReference;
import io.matrix.ide.plugin.idl.psi.AvroIdlPsiUtil;
import org.jetbrains.annotations.NotNull;

public class AvroIdlMessageAttributeThrowsImpl extends ASTWrapperPsiElement implements AvroIdlMessageAttributeThrows {

  public AvroIdlMessageAttributeThrowsImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull AvroIdlVisitor visitor) {
    visitor.visitMessageAttributeThrows(this);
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
  public @NotNull AvroIdlNamedSchemaReference getReference() {
    return AvroIdlPsiUtil.getReference(this);
  }

}
