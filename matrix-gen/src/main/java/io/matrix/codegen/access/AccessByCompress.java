package io.matrix.codegen.access;

import io.matrix.codegen.CodeAccess;
import io.matrix.codegen.GeneratedFile;
import io.matrix.model.archetype.MdArchetype;

import java.io.IOException;

public class AccessByCompress extends CodeAccess {
    @Override
    public String getRoot(MdArchetype archetype, GeneratedFile file) {
        return "";
    }

    @Override
    public void write(GeneratedFile file, String relativePath, boolean override) throws IOException {

    }

    @Override
    public String read(GeneratedFile file, String relativePath) throws IOException {
        return "";
    }

    @Override
    public boolean exists(GeneratedFile file, String relativePath) throws IOException {
        return false;
    }

    @Override
    public String getPath(MdArchetype archetype, GeneratedFile file) {
        return "";
    }
}
