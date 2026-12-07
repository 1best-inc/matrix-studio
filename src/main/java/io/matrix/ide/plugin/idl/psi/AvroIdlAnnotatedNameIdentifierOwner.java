package io.matrix.ide.plugin.idl.psi;

import io.matrix.ide.plugin.avro.psi.AvroIdlSchemaProperty;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface AvroIdlAnnotatedNameIdentifierOwner extends AvroIdlNameIdentifierOwner {
	@NotNull
	List<AvroIdlSchemaProperty> getSchemaPropertyList();
}
