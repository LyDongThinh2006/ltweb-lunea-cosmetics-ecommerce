package com.lunea.service;

import com.lunea.dto.ForgotPasswordFormDTO;
import com.lunea.dto.ResetPasswordFormDTO;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.PasswordResetTokenEntity;
import com.lunea.exception.ValidationException;
import com.lunea.util.OtpUtil;
import com.lunea.util.ValidationUtil;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordResetRulesTest {
    private static final LocalDateTime BASE_TIME = LocalDateTime.of(2026, 12, 20, 15, 0, 0);

    @Test
    void computesResendCooldownSeconds() {
        assertEquals(0L, PasswordResetService.remainingCooldownSeconds(null, BASE_TIME));
        assertEquals(40L, PasswordResetService.remainingCooldownSeconds(BASE_TIME.minusSeconds(20), BASE_TIME));
        assertEquals(0L, PasswordResetService.remainingCooldownSeconds(BASE_TIME.minusSeconds(60), BASE_TIME));
        assertEquals(0L, PasswordResetService.remainingCooldownSeconds(BASE_TIME.minusSeconds(120), BASE_TIME));
    }

    @Test
    void validOtpMarksTokenUsedAndUpdatesPasswordHash() {
        CustomerEntity user = CustomerEntity.create("Lan Anh", "lan@example.com", "old-hash", "0901234567");
        PasswordResetTokenEntity token = PasswordResetTokenEntity.create(
            user, OtpUtil.hash("123456"), BASE_TIME, BASE_TIME.plusMinutes(10));

        PasswordResetService.ResetOutcome outcome = PasswordResetService.applyOtpVerification(
            user, token, "123456", "new-hash", BASE_TIME.plusMinutes(3));

        assertTrue(outcome.success());
        assertEquals("new-hash", user.getPasswordHash());
        assertNotNull(token.getUsedAt());
        assertFalse(token.isUsable(BASE_TIME.plusMinutes(4), PasswordResetService.MAX_FAILED_ATTEMPTS));
    }

    @Test
    void fiveFailedOtpAttemptsInvalidateToken() {
        CustomerEntity user = CustomerEntity.create("Lan Anh", "lan@example.com", "old-hash", "0901234567");
        PasswordResetTokenEntity token = PasswordResetTokenEntity.create(
            user, OtpUtil.hash("654321"), BASE_TIME, BASE_TIME.plusMinutes(10));

        for (int attempt = 1; attempt <= 4; attempt++) {
            PasswordResetService.ResetOutcome outcome = PasswordResetService.applyOtpVerification(
                user, token, "000000", "new-hash", BASE_TIME.plusMinutes(1));
            assertFalse(outcome.success());
            assertEquals(attempt, token.getFailedAttempts());
            assertFalse(token.isInvalidated());
        }

        PasswordResetService.ResetOutcome fifth = PasswordResetService.applyOtpVerification(
            user, token, "000000", "new-hash", BASE_TIME.plusMinutes(1));
        assertFalse(fifth.success());
        assertEquals(5, token.getFailedAttempts());
        assertTrue(token.isInvalidated());
        assertEquals("old-hash", user.getPasswordHash());

        // Sau khi bị hủy thì nhập đúng mã cũng không còn hiệu lực
        PasswordResetService.ResetOutcome afterLock = PasswordResetService.applyOtpVerification(
            user, token, "654321", "new-hash", BASE_TIME.plusMinutes(2));
        assertFalse(afterLock.success());
        assertEquals("old-hash", user.getPasswordHash());
    }

    @Test
    void expiredTokenIsInvalidatedAndRejected() {
        CustomerEntity user = CustomerEntity.create("Lan Anh", "lan@example.com", "old-hash", "0901234567");
        PasswordResetTokenEntity token = PasswordResetTokenEntity.create(
            user, OtpUtil.hash("123456"), BASE_TIME, BASE_TIME.plusMinutes(10));

        PasswordResetService.ResetOutcome outcome = PasswordResetService.applyOtpVerification(
            user, token, "123456", "new-hash", BASE_TIME.plusMinutes(10));

        assertFalse(outcome.success());
        assertTrue(token.isInvalidated());
        assertEquals("old-hash", user.getPasswordHash());
    }

    @Test
    void escapesHtmlInOtpEmailBody() {
        String html = PasswordResetService.buildOtpEmailHtml("<script>alert(1)</script>", "908172");
        assertTrue(html.contains("908172"));
        assertFalse(html.contains("<script>"));
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
    }

    @Test
    void validatesForgotAndResetFormDtos() {
        assertDoesNotThrow(() -> ValidationUtil.check(new ForgotPasswordFormDTO("lan@example.com")));
        assertThrows(ValidationException.class, () -> ValidationUtil.check(new ForgotPasswordFormDTO("not-an-email")));

        assertDoesNotThrow(() -> ValidationUtil.check(
            new ResetPasswordFormDTO("lan@example.com", "012345", "Lunea2026", "Lunea2026")));
        ValidationException badOtp = assertThrows(ValidationException.class, () -> ValidationUtil.check(
            new ResetPasswordFormDTO("lan@example.com", "12ab56", "Lunea2026", "Lunea2026")));
        assertTrue(badOtp.getErrors().containsKey("otp"));
    }
}
