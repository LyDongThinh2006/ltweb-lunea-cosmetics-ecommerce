package com.lunea.util;

import com.lunea.exception.ValidationException;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FoundationTest {
    record QuantityFormDTO(@NotNull @Min(1) @Max(99) Integer quantity) { }

    @AfterAll
    static void closeValidator() { ValidationUtil.close(); }

    @Test
    void csrfAcceptsOnlyTheSessionToken() {
        String token = CsrfUtil.newToken();
        assertTrue(CsrfUtil.matches(token, token));
        assertFalse(CsrfUtil.matches(token, CsrfUtil.newToken()));
        assertFalse(CsrfUtil.matches(null, token));
        assertFalse(CsrfUtil.matches(token, null));
        assertFalse(CsrfUtil.matches("", ""));
        assertFalse(CsrfUtil.matches(token, "x".repeat(129)));
    }

    @Test
    void invalidFormsExposeFieldErrorsAndValidFormsPass() {
        for (Integer quantity : new Integer[] {null, 0, 100}) {
            ValidationException failure = assertThrows(ValidationException.class,
                    () -> ValidationUtil.check(new QuantityFormDTO(quantity)));
            assertTrue(failure.getErrors().containsKey("quantity"));
        }
        assertDoesNotThrow(() -> ValidationUtil.check(new QuantityFormDTO(1)));
        assertDoesNotThrow(() -> ValidationUtil.check(new QuantityFormDTO(99)));
    }

}
