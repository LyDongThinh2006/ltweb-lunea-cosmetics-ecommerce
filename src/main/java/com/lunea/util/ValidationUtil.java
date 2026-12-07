package com.lunea.util;

import com.lunea.exception.ValidationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ValidationUtil {
    private static volatile ValidatorFactory factory;

    private ValidationUtil() { }

    public static synchronized void init() {
        if (factory == null) factory = Validation.buildDefaultValidatorFactory();
    }

    public static <T> void check(T form) {
        init();
        Map<String, String> errors = new LinkedHashMap<>();
        factory.getValidator().validate(form).forEach(violation ->
                errors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage()));
        if (!errors.isEmpty()) throw new ValidationException(errors);
    }

    public static synchronized void close() {
        if (factory != null) {
            try { factory.close(); } finally { factory = null; }
        }
    }
}
