package com.lunea.service;

import com.lunea.dto.ProfileFormDTO;
import com.lunea.entity.enums.EGender;
import com.lunea.exception.ValidationException;
import com.lunea.util.ValidationUtil;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountValidationTest {
    @AfterAll
    static void closeValidator() {
        ValidationUtil.close();
    }

    @Test
    void rejectsFutureDateOfBirthAndInvalidPhone() {
        ProfileFormDTO futureDob = new ProfileFormDTO(
            "Nguyen An", "0901234567", LocalDate.now().plusDays(1), EGender.FEMALE, null);
        ValidationException ex1 = assertThrows(ValidationException.class, () -> ValidationUtil.check(futureDob));
        assertTrue(ex1.getErrors().containsKey("dateOfBirth"));

        ProfileFormDTO badPhone = new ProfileFormDTO(
            "Nguyen An", "12345", LocalDate.of(2000, 1, 1), EGender.FEMALE, null);
        ValidationException ex2 = assertThrows(ValidationException.class, () -> ValidationUtil.check(badPhone));
        assertTrue(ex2.getErrors().containsKey("phone"));
    }

    @Test
    void acceptsValidProfileWithOptionalFieldsNull() {
        ProfileFormDTO valid = new ProfileFormDTO("Nguyen An", "0901234567", null, null, null);
        assertDoesNotThrow(() -> ValidationUtil.check(valid));
    }
}
