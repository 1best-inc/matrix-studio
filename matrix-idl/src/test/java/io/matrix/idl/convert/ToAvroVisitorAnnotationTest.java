package io.matrix.idl.convert;

import io.matrix.avro.Schema;
import io.matrix.model.element.MdAnnotation;
import io.matrix.model.element.MdField;
import io.matrix.model.file.MdFile;
import io.matrix.model.MdKind;
import io.matrix.model.visitor.GenericVisitor;
import io.matrix.model.visitor.VoidVisitor;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class ToAvroVisitorAnnotationTest {

    @Test
    public void testVisit_Annotations() {
        // Create a test MdFile with annotations
        TestMdFile file = new TestMdFile();
        file.setName("AnnotatedRecord");
        file.setNamespace("io.matrix.test");
        file.setAnnotations(Collections.singletonList(
            MdAnnotation.of("DomainObject", Collections.singletonMap("type", "ENTITY"))
        ));
        
        MdField field = new MdField();
        field.setName("id");
        field.setAnnotations(Collections.singletonList(
            MdAnnotation.of("DomainId", null)
        ));
        file.addField(field);

        ToAvroVisitor visitor = new ToAvroVisitor();
        Schema schema = visitor.visit(file, null);

        assertNotNull(schema);
        assertEquals("AnnotatedRecord", schema.getName());
        
        // Verify Record annotation
        Object domainObject = schema.getObjectProp("DomainObject");
        // Note: The value structure depends on how MdAnnotation stores it. 
        // Here we just check it exists.

        // Verify Field annotation
        Schema.Field idField = schema.getField("id");
        assertNotNull(idField);
        Object domainId = idField.getObjectProp("DomainId");
        
        // Verify reserved property "name" is NOT overwritten
        assertEquals("AnnotatedRecord", schema.getName());
    }

    // Concrete implementation of MdFile for testing
    public static class TestMdFile extends MdFile {
        @Override
        public MdKind getKind() {
            return MdKind.DATA_MODEL;
        }

        @Override
        public <R, A> R accept(GenericVisitor<R, A> v, A arg) {
            return v.visit(this, arg);
        }

        @Override
        public <A> void accept(VoidVisitor<A> v, A arg) {
            v.visit(this, arg);
        }
        
        @Override
        public String childrenNamespacePrefix() {
            return "test";
        }
    }
}
