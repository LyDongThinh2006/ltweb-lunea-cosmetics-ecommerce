package com.lunea.service;

import com.lunea.dto.ForgotPasswordFormDTO;
import com.lunea.dto.ResetPasswordFormDTO;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.PasswordResetTokenEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.OtpUtil;
import com.lunea.util.ValidationUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordResetRulesTest {
    private static final LocalDateTime BASE_TIME = LocalDateTime.of(2026, 12, 20, 15, 0, 0);

    @BeforeEach
    void resetCooldowns() {
        PasswordResetService.clearRequestCooldownsForTest();
    }

    @Test
    void computesResendCooldownSeconds() {
        assertEquals(0L, PasswordResetService.remainingCooldownSeconds(null, BASE_TIME));
        assertEquals(40L, PasswordResetService.remainingCooldownSeconds(BASE_TIME.minusSeconds(20), BASE_TIME));
        assertEquals(0L, PasswordResetService.remainingCooldownSeconds(BASE_TIME.minusSeconds(60), BASE_TIME));
        assertEquals(0L, PasswordResetService.remainingCooldownSeconds(BASE_TIME.minusSeconds(120), BASE_TIME));
    }

    @Test
    void enforcesUniformCooldownRegardlessOfAccountExistenceAndBlocksConcurrentRequests() throws Exception {
        // Bất kỳ email nào (kể cả không tồn tại trong DB) đều bị áp cooldown đồng nhất
        assertDoesNotThrow(() -> PasswordResetService.acquireRequestCooldown("unknown@example.com", BASE_TIME));
        BusinessException cooldownEx = assertThrows(
            BusinessException.class,
            () -> PasswordResetService.acquireRequestCooldown("unknown@example.com", BASE_TIME.plusSeconds(15))
        );
        assertTrue(cooldownEx.getMessage().contains("45"));

        // Hết 60 giây thì cho phép yêu cầu lại
        assertDoesNotThrow(() -> PasswordResetService.acquireRequestCooldown("unknown@example.com", BASE_TIME.plusSeconds(60)));

        // Giải phóng slot khi gửi mail thất bại cho phép thử lại ngay
        LocalDateTime failTime = BASE_TIME.plusSeconds(120);
        assertDoesNotThrow(() -> PasswordResetService.acquireRequestCooldown("retry@example.com", failTime));
        PasswordResetService.releaseRequestCooldown("retry@example.com", failTime);
        assertDoesNotThrow(() -> PasswordResetService.acquireRequestCooldown("retry@example.com", failTime.plusSeconds(1)));

        // Nhiều luồng gửi đồng thời cùng một email -> chỉ đúng 1 luồng chiếm được slot
        int threads = 8;
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger acquired = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<Void>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                Callable<Void> task = () -> {
                    ready.countDown();
                    start.await();
                    try {
                        PasswordResetService.acquireRequestCooldown("race@example.com", BASE_TIME);
                        acquired.incrementAndGet();
                    } catch (BusinessException expected) {
                        rejected.incrementAndGet();
                    }
                    return null;
                };
                futures.add(pool.submit(task));
            }
            ready.await();
            start.countDown();
            for (Future<Void> future : futures) {
                future.get();
            }
        } finally {
            pool.shutdownNow();
        }

        assertEquals(1, acquired.get());
        assertEquals(threads - 1, rejected.get());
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
    void fiveFailedOtpAttemptsInvalidateTokenWithNeutralErrorMessage() {
        CustomerEntity user = CustomerEntity.create("Lan Anh", "lan@example.com", "old-hash", "0901234567");
        PasswordResetTokenEntity token = PasswordResetTokenEntity.create(
            user, OtpUtil.hash("654321"), BASE_TIME, BASE_TIME.plusMinutes(10));
        String neutralMessage = PasswordResetService.ResetOutcome.invalidOrExpired().errorMessage();

        for (int attempt = 1; attempt <= 4; attempt++) {
            PasswordResetService.ResetOutcome outcome = PasswordResetService.applyOtpVerification(
                user, token, "000000", "new-hash", BASE_TIME.plusMinutes(1));
            assertFalse(outcome.success());
            assertEquals(neutralMessage, outcome.errorMessage());
            assertEquals(attempt, token.getFailedAttempts());
            assertFalse(token.isInvalidated());
        }

        PasswordResetService.ResetOutcome fifth = PasswordResetService.applyOtpVerification(
            user, token, "000000", "new-hash", BASE_TIME.plusMinutes(1));
        assertFalse(fifth.success());
        assertEquals(neutralMessage, fifth.errorMessage());
        assertEquals(5, token.getFailedAttempts());
        assertTrue(token.isInvalidated());
        assertEquals("old-hash", user.getPasswordHash());

        // Sau khi bị hủy thì nhập đúng mã cũng không còn hiệu lực
        PasswordResetService.ResetOutcome afterLock = PasswordResetService.applyOtpVerification(
            user, token, "654321", "new-hash", BASE_TIME.plusMinutes(2));
        assertFalse(afterLock.success());
        assertEquals(neutralMessage, afterLock.errorMessage());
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
