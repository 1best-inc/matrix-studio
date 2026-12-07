package io.matrix.codegen;

public class GenerateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public GenerateException(String message) {
        super(message);
    }

    public GenerateException(String message, Throwable cause) {
        super(message, cause);
    }
}
