package com.lunea.util;

import com.lunea.dto.CheckoutFormDTO;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.exception.ValidationException;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FoundationTest {
    private static final class QuantityFormDTO {
        @NotNull
        @Min(1)
        @Max(99)
        private final Integer quantity;

        private QuantityFormDTO(Integer quantity) {
            this.quantity = quantity;
        }
    }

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

    @Test
    void checkoutFormRequiresSelectionsAndReportsInvalidValuesByField() {
        var invalid = new CheckoutFormDTO("", 0L, null, null, "NO!", "x".repeat(501));
        var failure = assertThrows(ValidationException.class, () -> ValidationUtil.check(invalid));
        assertEquals(Set.of("checkoutToken", "addressId", "shippingMethodId", "paymentMethod", "couponCode", "note"),
                failure.getErrors().keySet());

        var valid = new CheckoutFormDTO("LNtest", 1L, 2L, EPaymentMethod.COD, null, "x".repeat(500));
        assertDoesNotThrow(() -> ValidationUtil.check(valid));
    }

}
