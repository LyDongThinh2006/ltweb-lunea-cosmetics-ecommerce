package com.lunea.util;

import com.lunea.exception.ValidationException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {
    @Test
    void hashUsesBcryptCost12AndMatchesRawPassword() {
        String hash = PasswordUtil.hash("Lunea2026!");
        assertTrue(hash.startsWith("$2a$12$"));
        assertTrue(PasswordUtil.matches("Lunea2026!", hash));
        assertFalse(PasswordUtil.matches("WrongPass1", hash));
    }

    @Test
    void rejectsPasswordExceeding72Utf8BytesEvenWhenCharLengthUnder64() {
        String vietnamese = "MậtKhẩuTiếngViệt1234567890ệệệệệệệệệệệệệệ";
        assertTrue(vietnamese.length() <= 64);
        assertTrue(vietnamese.getBytes(StandardCharsets.UTF_8).length > 72);
        ValidationException ex = assertThrows(ValidationException.class,
            () -> PasswordUtil.validateRawPassword("password", vietnamese));
        assertTrue(ex.getErrors().containsKey("password"));
    }

    @Test
    void requiresUppercaseLetterDigitAndSpecialCharacterWithinLengthLimit() {
        assertThrows(ValidationException.class, () -> PasswordUtil.validateRawPassword("password", "Ab1234!"));
        assertThrows(ValidationException.class, () -> PasswordUtil.validateRawPassword("password", "Luneabc!"));
        assertThrows(ValidationException.class, () -> PasswordUtil.validateRawPassword("password", "lunea2026!"));
        assertThrows(ValidationException.class, () -> PasswordUtil.validateRawPassword("password", "Lunea2026"));
        assertThrows(ValidationException.class, () -> PasswordUtil.validateRawPassword("password", "Lunea 2026"));
        assertDoesNotThrow(() -> PasswordUtil.validateRawPassword("password", "Lunea2026!"));
        assertDoesNotThrow(() -> PasswordUtil.validateRawPassword("password", "Ánhtrang1€"));
    }
}
