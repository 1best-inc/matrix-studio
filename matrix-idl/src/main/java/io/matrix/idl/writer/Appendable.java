package io.matrix.idl.writer;

public interface Appendable {

    static Appendable newAppender() {
        return new StringBuilderAppendable(true);
    }

    /**
     * 追加字符串到输出目标
     *
     * @param str 要追加的字符串
     * @return 当前Appendable实例，用于链式调用
     */
    Appendable append(String str);

    /**
     * 追加整数到输出目标
     *
     * @param i 要追加的整数
     * @return 当前Appendable实例，用于链式调用
     */
    Appendable append(int i);

    /**
     * 追加换行符到输出目标
     *
     * @return 当前Appendable实例，用于链式调用
     */
    Appendable newLine();

    /**
     * 追加缩进到输出目标
     *
     * @param level 缩进级别
     * @return 当前Appendable实例，用于链式调用
     */
    Appendable indent(int level);


    /**
     * 追加字符串到输出目标
     *
     * @param indent 缩进级别
     * @param text   要追加的文本
     * @return 当前Appendable实例，用于链式调用
     */
    default Appendable append(int indent, String text) {
        return indent(indent).append(text);
    }

    /**
     * 追加字符串到输出目标
     *
     * @param indent  缩进级别
     * @param text    要追加的字符串
     * @return 当前Appendable实例，用于链式调用
     */
    default Appendable appendLine(int indent, String text) {
        return indent(indent)
                .append(text)
                .newLine();
    }

    /**
     * 追加格式化字符串到输出目标
     *
     * @param indent  缩进级别
     * @param format  格式字符串
     * @param args    格式化参数
     * @return 当前Appendable实例，用于链式调用
     */
    default Appendable appendFormatLine(int indent, String format, Object... args) {
        return indent(indent)
                .append(String.format(format, args))
                .newLine();
    }

    /**
     * 追加格式化字符串到输出目标
     *
     * @param indent  缩进级别
     * @param format  格式字符串
     * @param args    格式化参数
     * @return 当前Appendable实例，用于链式调用
     */
    default Appendable appendFormat(int indent, String format, Object... args) {
        return indent(indent)
                .append(String.format(format, args));
    }

    default Appendable newLine(boolean newLine) {
        return newLine ? newLine() : this;
    }

    /**
     * 获取当前输出内容
     *
     * @return 当前输出的字符串内容
     */
    String toString();

    class StringBuilderAppendable implements Appendable {
        private StringBuilder builder = new StringBuilder();
        private boolean tabIndent = false;
        private int indentSize = 4;

        public StringBuilderAppendable(boolean tabIndent) {
            this.tabIndent = tabIndent;
        }

        @Override
        public Appendable append(String str) {
            builder.append(str);
            return this;
        }

        @Override
        public Appendable append(int i) {
            builder.append(i);
            return this;
        }

        @Override
        public Appendable newLine() {
            builder.append("\n");
            return this;
        }

        @Override
        public Appendable indent(int level) {
            for (int i = 0; i < level; i++) {
                if (tabIndent) {
                    builder.append("\t");
                } else {
                    builder.append(new String(new char[indentSize]).replace('\0', ' '));
                }
            }
            return this;
        }

        @Override
        public String toString() {
            return builder.toString();
        }
    }
}
