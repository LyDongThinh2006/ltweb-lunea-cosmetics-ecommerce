package com.lunea.util;

import com.lunea.exception.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

public final class ParamsUtil {
    public static final String PAYMENT_AMOUNT_PATTERN = "[0-9]{1,13}(?:\\.[0-9]{1,2})?";

    private ParamsUtil() { }

    public static String trimmed(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    public static Long longOrNull(HttpServletRequest request, String name) {
        String value = trimmed(request, name);
        if (value.isEmpty()) return null;
        try { return Long.valueOf(value); }
        catch (NumberFormatException failure) { throw invalid(name); }
    }

    public static Integer intOrNull(HttpServletRequest request, String name) {
        String value = trimmed(request, name);
        if (value.isEmpty()) return null;
        try { return Integer.valueOf(value); }
        catch (NumberFormatException failure) { throw invalid(name); }
    }

    public static long requiredLong(HttpServletRequest request, String name) {
        Long value = longOrNull(request, name);
        if (value == null) throw invalid(name);
        return value;
    }

    public static int requiredInt(HttpServletRequest request, String name) {
        Integer value = intOrNull(request, name);
        if (value == null) throw invalid(name);
        return value;
    }

    public static <E extends Enum<E>> E enumOrNull(HttpServletRequest request, String name, Class<E> type) {
        String value = trimmed(request, name);
        if (value.isEmpty()) {
            return null;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException failure) {
            throw new ValidationException(Map.of(name, "Giá trị không hợp lệ"));
        }
    }

    private static ValidationException invalid(String name) {
        return new ValidationException(Map.of(name, "Vui lòng nhập số nguyên hợp lệ"));
    }
}
