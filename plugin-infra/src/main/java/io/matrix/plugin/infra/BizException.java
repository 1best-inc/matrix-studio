package io.matrix.plugin.infra;

public class BizException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private String code = "";

    public BizException(String code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(String code, String message, Throwable e) {
        super(message, e);
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }
}
