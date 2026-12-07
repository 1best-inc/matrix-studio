package io.matrix.plugin.domain.diff.domain;

public interface DiffState {
    String NONE_STATE = "none";
    String CREATED_STATE = "created";
    String MODIFIED_STATE = "modified";
    String DELETED_STATE = "deleted";
}
