package io.matrix.ide.plugin.idl.syntax;

import com.intellij.lexer.FlexAdapter;
import io.matrix.ide.plugin.avro.syntax._AvroIdlLexer;

public class AvroIdlLexer extends FlexAdapter {
	public AvroIdlLexer() {
		super(new _AvroIdlLexer(null));
	}
}
