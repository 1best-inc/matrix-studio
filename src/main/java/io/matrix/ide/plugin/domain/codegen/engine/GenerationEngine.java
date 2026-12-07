package io.matrix.ide.plugin.domain.codegen.engine;

import com.intellij.psi.PsiElement;

public interface GenerationEngine {

    /**
     * 未知语言
     */
    GenerationEngine UNKNOWN = new GenerationEngine() {

        @Override
        public PsiElement generateAsset(GenerationContext context) {
            return null;
        }

        @Override
        public PsiElement syncAsset(GenerationContext context) {
            return context.getPsiFile();
        }
    };

    /**
     * 生成代码
     *
     * @param generationContext
     * @return
     */
    PsiElement generateAsset(GenerationContext generationContext);

    /**
     * 同步代码
     *
     * @param generationContext
     * @return
     */
    PsiElement syncAsset(GenerationContext generationContext);

    /**
     * 格式化代码
     *
     * @param element
     */
    default void formatAsset(PsiElement element) {
        // do nothing
    }

    /**
     * 是否存在
     *
     * @param context
     * @return
     */
    default boolean exists(GenerationContext context) {
        return false;
    }
}
