package com.lunea.service;

import com.lunea.dao.PasswordResetTokenDAO;
import com.lunea.dao.UserDAO;
import com.lunea.dto.ResetPasswordFormDTO;
import com.lunea.entity.PasswordResetTokenEntity;
import com.lunea.entity.UserEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ValidationException;
import com.lunea.util.MailUtil;
import com.lunea.util.OtpUtil;
import com.lunea.util.PasswordUtil;
import com.lunea.util.TransactionUtil;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

public class PasswordResetService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetService.class);

    public static final int OTP_EXPIRY_MINUTES = 10;
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final long RESEND_COOLDOWN_SECONDS = 60L;

    private final UserDAO userDao = new UserDAO();
    private final PasswordResetTokenDAO tokenDao = new PasswordResetTokenDAO();

    /**
     * Tạo và gửi mã OTP 6 số tới email nếu tài khoản tồn tại và đang ACTIVE.
     * Nếu email không tồn tại hoặc tài khoản bị LOCKED, bỏ qua im lặng để tránh lộ trạng thái tài khoản.
     */
    public void requestOtp(String rawEmail) {
        String normalizedEmail = UserEntity.normalizeEmail(rawEmail);
        LocalDateTime now = LocalDateTime.now();

        Optional<ResetCandidate> candidateOpt = TransactionUtil.execute(em -> {
            Optional<UserEntity> userOpt = userDao.findByEmail(em, normalizedEmail);
            if (userOpt.isEmpty() || !userOpt.get().isActive()) {
                return Optional.empty();
            }
            UserEntity user = userOpt.get();
            Optional<LocalDateTime> latestCreatedAt = tokenDao.findLatestCreatedAtByUserId(em, user.getId());
            long waitSeconds = remainingCooldownSeconds(latestCreatedAt.orElse(null), now);
            if (waitSeconds > 0) {
                throw new BusinessException(
                    "Bạn vừa yêu cầu mã OTP. Vui lòng chờ " + waitSeconds + " giây rồi thử lại.");
            }
            return Optional.of(new ResetCandidate(user.getId(), user.getFullName(), user.getEmail()));
        });

        if (candidateOpt.isEmpty()) {
            return;
        }

        ResetCandidate candidate = candidateOpt.get();
        String rawOtp = OtpUtil.generateSixDigitCode();
        String otpHash = OtpUtil.hash(rawOtp);

        // Gửi SMTP đồng bộ trước khi ghi DB để không tạo OTP treo nếu gửi mail thất bại
        try {
            MailUtil.sendMail(
                candidate.email(),
                "LUNEA - Mã xác nhận đặt lại mật khẩu",
                buildOtpEmailHtml(candidate.fullName(), rawOtp),
                true
            );
        } catch (MessagingException | IllegalStateException failure) {
            LOGGER.error("Không thể gửi email OTP đặt lại mật khẩu cho userId={}", candidate.userId(), failure);
            throw new BusinessException("Không thể gửi email đặt lại mật khẩu lúc này. Vui lòng thử lại sau.");
        }

        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime expiresAt = createdAt.plusMinutes(OTP_EXPIRY_MINUTES);

        TransactionUtil.execute(em -> {
            UserEntity user = userDao.findById(em, candidate.userId()).orElse(null);
            if (user == null || !user.isActive()) {
                return null;
            }
            tokenDao.invalidateAllActiveByUserId(em, user.getId());
            PasswordResetTokenEntity token = PasswordResetTokenEntity.create(user, otpHash, createdAt, expiresAt);
            em.persist(token);
            return null;
        });
    }

    /**
     * Xác thực mã OTP và đặt mật khẩu mới.
     */
    public void resetPassword(ResetPasswordFormDTO form) {
        PasswordUtil.validateRawPassword("newPassword", form.newPassword());
        if (!form.newPassword().equals(form.confirmPassword())) {
            throw new ValidationException(Map.of("confirmPassword", "Mật khẩu xác nhận không khớp"));
        }

        String normalizedEmail = UserEntity.normalizeEmail(form.email());
        String newPasswordHash = PasswordUtil.hash(form.newPassword());
        LocalDateTime now = LocalDateTime.now();

        // Trả kết quả thay vì ném exception trong transaction để số lần nhập sai vẫn được commit
        ResetOutcome outcome = TransactionUtil.execute(em -> {
            Optional<UserEntity> userOpt = userDao.findByEmail(em, normalizedEmail);
            if (userOpt.isEmpty() || !userOpt.get().isActive()) {
                return ResetOutcome.invalidOrExpired();
            }
            UserEntity user = userOpt.get();
            Optional<PasswordResetTokenEntity> tokenOpt = tokenDao.findLatestActiveByUserId(em, user.getId());
            if (tokenOpt.isEmpty()) {
                return ResetOutcome.invalidOrExpired();
            }

            PasswordResetTokenEntity token = tokenOpt.get();
            return applyOtpVerification(user, token, form.otp(), newPasswordHash, now);
        });

        if (!outcome.success()) {
            throw new ValidationException(Map.of("otp", outcome.errorMessage()));
        }
    }

    static long remainingCooldownSeconds(LocalDateTime latestCreatedAt, LocalDateTime now) {
        if (latestCreatedAt == null) {
            return 0L;
        }
        long elapsed = Duration.between(latestCreatedAt, now).getSeconds();
        if (elapsed < 0) {
            return RESEND_COOLDOWN_SECONDS;
        }
        long remaining = RESEND_COOLDOWN_SECONDS - elapsed;
        return Math.max(0L, remaining);
    }

    static ResetOutcome applyOtpVerification(
        UserEntity user,
        PasswordResetTokenEntity token,
        String rawOtp,
        String newPasswordHash,
        LocalDateTime now
    ) {
        if (token.isExpired(now)) {
            token.invalidate();
            return ResetOutcome.invalidOrExpired();
        }
        if (!token.isUsable(now, MAX_FAILED_ATTEMPTS)) {
            return ResetOutcome.invalidOrExpired();
        }
        if (!OtpUtil.matches(rawOtp, token.getOtpHash())) {
            token.recordFailedAttempt(MAX_FAILED_ATTEMPTS);
            int remaining = MAX_FAILED_ATTEMPTS - token.getFailedAttempts();
            if (remaining <= 0) {
                return ResetOutcome.failed("Bạn đã nhập sai quá 5 lần. Mã OTP đã bị hủy, vui lòng gửi lại mã mới.");
            }
            return ResetOutcome.failed("Mã OTP không đúng (còn " + remaining + " lần thử).");
        }

        token.markUsed(now);
        user.changePasswordHash(newPasswordHash);
        return ResetOutcome.ok();
    }

    static String buildOtpEmailHtml(String fullName, String rawOtp) {
        String safeName = escapeHtml(fullName == null || fullName.isBlank() ? "bạn" : fullName.trim());
        return "<div style=\"font-family:Arial,Helvetica,sans-serif;max-width:520px;margin:0 auto;color:#30283C;\">"
            + "<div style=\"background:#F7F3FC;padding:24px;border-radius:12px;border:1px solid #DCD6E5;\">"
            + "<h2 style=\"margin:0 0 12px;color:#554477;\">LUNEA Cosmetics</h2>"
            + "<p style=\"margin:0 0 12px;\">Xin chào <strong>" + safeName + "</strong>,</p>"
            + "<p style=\"margin:0 0 16px;\">Bạn vừa yêu cầu đặt lại mật khẩu tài khoản LUNEA. "
            + "Vui lòng nhập mã OTP bên dưới để hoàn tất:</p>"
            + "<div style=\"background:#FFFFFF;border:1px dashed #7863A5;border-radius:10px;padding:16px;"
            + "text-align:center;font-size:28px;font-weight:700;letter-spacing:8px;color:#554477;\">"
            + rawOtp
            + "</div>"
            + "<p style=\"margin:16px 0 8px;font-size:13px;color:#62576F;\">"
            + "Mã OTP có hiệu lực trong <strong>" + OTP_EXPIRY_MINUTES + " phút</strong> và chỉ sử dụng một lần."
            + "</p>"
            + "<p style=\"margin:0;font-size:13px;color:#62576F;\">"
            + "Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email này và không chia sẻ mã cho bất kỳ ai."
            + "</p>"
            + "</div></div>";
    }

    private static String escapeHtml(String input) {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    private record ResetCandidate(Long userId, String fullName, String email) { }

    record ResetOutcome(boolean success, String errorMessage) {
        static ResetOutcome ok() {
            return new ResetOutcome(true, null);
        }

        static ResetOutcome invalidOrExpired() {
            return new ResetOutcome(false, "Mã OTP không đúng hoặc đã hết hạn.");
        }

        static ResetOutcome failed(String message) {
            return new ResetOutcome(false, message);
        }
    }
}
