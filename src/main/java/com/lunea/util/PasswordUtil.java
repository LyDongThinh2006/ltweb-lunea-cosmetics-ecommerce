package com.lunea.util;

import com.lunea.exception.ValidationException;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Pattern;

public class PasswordUtil {
    private static final int BCRYPT_COST = 12;
    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 64;
    private static final int MAX_BCRYPT_BYTES = 72;
    private static final Pattern SPECIAL_CHARACTER = Pattern.compile("[\\p{P}\\p{S}]");

    private PasswordUtil() {

    }

    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(BCRYPT_COST));
    }

    public static boolean matches(String rawPassword, String passwordHash) {
        if (rawPassword == null || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, passwordHash);
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    public static void validateRawPassword(String fieldName, String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_LENGTH || rawPassword.length() > MAX_LENGTH) {
            throw new ValidationException(Map.of(fieldName, "Mật khẩu phải từ 8 đến 64 ký tự"));
        }
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_BYTES) {
            throw  new ValidationException(Map.of(fieldName, "Mật khẩu không được vượt quá 72 byte UTF-8"));
        }

        if (!rawPassword.codePoints().anyMatch(Character::isUpperCase)
            || !rawPassword.codePoints().anyMatch(Character::isDigit)
            || !SPECIAL_CHARACTER.matcher(rawPassword).find()) {
            throw new ValidationException(Map.of(fieldName,
                "Mật khẩu phải có ít nhất 1 chữ hoa, 1 chữ số và 1 ký tự đặc biệt (ví dụ: !, @, #)"));
        }
    }
}
