package com.lunea.exception;

import java.util.Map;

public final class ValidationException extends AppException {
    private final Map<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super("Dữ liệu không hợp lệ");
        this.errors = Map.copyOf(errors);
    }

    public Map<String, String> getErrors() { return errors; }
}
