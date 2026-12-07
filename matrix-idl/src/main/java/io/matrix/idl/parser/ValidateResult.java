package io.matrix.idl.parser;

import java.util.ArrayList;
import java.util.List;

/**
 * 校验结果类
 */
public class ValidateResult {
    private final boolean valid;
    private final List<String> errors;
    private final String message;

    private ValidateResult(boolean valid, List<String> errors, String message) {
        this.valid = valid;
        this.errors = errors != null ? errors : new ArrayList<>();
        this.message = message;
    }

    public static ValidateResult success() {
        return new ValidateResult(true, new ArrayList<>(), "语法校验通过");
    }

    public static ValidateResult success(String message) {
        return new ValidateResult(true, new ArrayList<>(), message);
    }

    public static ValidateResult failure(List<String> errors) {
        String message = errors.isEmpty() ? "校验失败" : 
            "校验失败，发现 " + errors.size() + " 个错误";
        return new ValidateResult(false, errors, message);
    }

    public static ValidateResult failure(String message) {
        List<String> errors = new ArrayList<>();
        errors.add(message);
        return new ValidateResult(false, errors, message);
    }

    public boolean isValid() {
        return valid;
    }

    public List<String> getErrors() {
        return errors;
    }

    public String getMessage() {
        return message;
    }

    /**
     * 获取所有错误信息的汇总字符串
     */
    public String getErrorSummary() {
        if (errors.isEmpty()) {
            return "无错误";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < errors.size(); i++) {
            sb.append(i + 1).append(". ").append(errors.get(i));
            if (i < errors.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return valid ? "[VALID] " + message : "[INVALID] " + message + " | 错误数: " + errors.size();
    }
}
