package com.lunea.service;

import com.lunea.dto.EmployeeFormDTO;
import com.lunea.entity.enums.EUserStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.PasswordUtil;
import com.lunea.util.ValidationUtil;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmployeeRulesTest {
    @AfterAll
    static void closeValidator() {
        ValidationUtil.close();
    }

    @Test
    void preventsLockingOrDemotingLastActiveAdmin() {
        assertThrows(BusinessException.class,
            () -> EmployeeService.ensureNotRemovingLastActiveAdmin(true, false, 1L));
        assertThrows(BusinessException.class,
            () -> EmployeeService.ensureNotRemovingLastActiveAdmin(true, false, 0L));
        assertDoesNotThrow(
            () -> EmployeeService.ensureNotRemovingLastActiveAdmin(true, false, 2L));
        assertDoesNotThrow(
            () -> EmployeeService.ensureNotRemovingLastActiveAdmin(true, true, 1L));
        assertDoesNotThrow(
            () -> EmployeeService.ensureNotRemovingLastActiveAdmin(false, false, 1L));
    }

    @Test
    void validatesEmployeeFormRequiredFields() {
        EmployeeFormDTO invalid = new EmployeeFormDTO(
            null, "A", "not-email", "123", null, null, null, "");
        ValidationException ex = assertThrows(
            ValidationException.class, () -> ValidationUtil.check(invalid));
        assertTrue(ex.getErrors().containsKey("fullName"));
        assertTrue(ex.getErrors().containsKey("email"));
        assertTrue(ex.getErrors().containsKey("phone"));
        assertTrue(ex.getErrors().containsKey("hireDate"));
        assertTrue(ex.getErrors().containsKey("roleId"));
    }

    @Test
    void acceptsValidEmployeeForm() {
        EmployeeFormDTO valid = new EmployeeFormDTO(
            null,
            "Tran Minh",
            "minh@lunea.vn",
            "0901234567",
            LocalDate.of(2026, 1, 15),
            2L,
            EUserStatus.ACTIVE,
            "Lunea2026");
        assertDoesNotThrow(() -> ValidationUtil.check(valid));
    }

    @Test
    void rejectsWeakOrOversizedInitialPassword() {
        ValidationException weak = assertThrows(ValidationException.class,
            () -> PasswordUtil.validateRawPassword("initialPassword", "12345678"));
        assertTrue(weak.getErrors().containsKey("initialPassword"));

        String oversizedUtf8 = "MậtKhẩuTiếngViệt1234567890ệệệệệệệệệệệệệệ";
        ValidationException tooManyBytes = assertThrows(ValidationException.class,
            () -> PasswordUtil.validateRawPassword("initialPassword", oversizedUtf8));
        assertTrue(tooManyBytes.getErrors().containsKey("initialPassword"));

        assertDoesNotThrow(
            () -> PasswordUtil.validateRawPassword("initialPassword", "Lunea2026!"));
    }
}
