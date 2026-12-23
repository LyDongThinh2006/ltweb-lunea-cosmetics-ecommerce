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
import java.util.concurrent.ConcurrentHashMap;

public class PasswordResetService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetService.class);

    public static final int OTP_EXPIRY_MINUTES = 10;
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final long RESEND_COOLDOWN_SECONDS = 60L;
    private static final int MAX_COOLDOWN_ENTRIES = 10_000;

    // Theo dõi cooldown thống nhất theo email đã chuẩn hóa để tránh lộ email tồn tại và chặn gửi trùng đồng thời
    private static final ConcurrentHashMap<String, LocalDateTime> REQUEST_COOLDOWNS = new ConcurrentHashMap<>();

    private final UserDAO userDao = new UserDAO();
    private final PasswordResetTokenDAO tokenDao = new PasswordResetTokenDAO();

    /**
     * Tạo và gửi mã OTP 6 số tới email nếu tài khoản tồn tại và đang ACTIVE.
     * Cooldown và cấu hình SMTP được kiểm tra đồng nhất trước khi tra cứu tài khoản để tránh lộ trạng thái tài khoản.
     */
    public void requestOtp(String rawEmail) {
        String normalizedEmail = UserEntity.normalizeEmail(rawEmail);
        LocalDateTime now = LocalDateTime.now();

        // Kiểm tra cấu hình SMTP trước khi tra cứu DB để phản hồi đồng nhất cho mọi email
        MailUtil.SmtpConfig smtpConfig;
        try {
            smtpConfig = MailUtil.SmtpConfig.fromEnv();
        } catch (IllegalStateException failure) {
            LOGGER.error("Thiếu cấu hình SMTP khi xử lý yêu cầu đặt lại mật khẩu", failure);
            throw new BusinessException("Không thể gửi email đặt lại mật khẩu lúc này. Vui lòng thử lại sau.");
        }

        // Khóa slot cooldown nguyên tử cho mọi email (kể cả không tồn tại / bị khóa) nhằm chống enumeration và gửi trùng
        acquireRequestCooldown(normalizedEmail, now);

        Optional<ResetCandidate> candidateOpt;
        try {
            candidateOpt = TransactionUtil.execute(em -> {
                Optional<UserEntity> userOpt = userDao.findByEmail(em, normalizedEmail);
                if (userOpt.isEmpty() || !userOpt.get().isActive()) {
                    return Optional.empty();
                }
                UserEntity user = userOpt.get();
                Optional<LocalDateTime> latestCreatedAt = tokenDao.findLatestCreatedAtByUserId(em, user.getId());
                if (remainingCooldownSeconds(latestCreatedAt.orElse(null), now) > 0) {
                    // Sau khi server khởi động lại, im lặng bỏ qua để không phát sinh lỗi khác biệt gây lộ tài khoản
                    return Optional.empty();
                }
                return Optional.of(new ResetCandidate(user.getId(), user.getFullName(), user.getEmail()));
            });
        } catch (RuntimeException failure) {
            releaseRequestCooldown(normalizedEmail, now);
            throw failure;
        }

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
                smtpConfig.from(),
                "LUNEA - Mã xác nhận đặt lại mật khẩu",
                buildOtpEmailHtml(candidate.fullName(), rawOtp),
                true,
                smtpConfig
            );
        } catch (MessagingException | IllegalStateException failure) {
            releaseRequestCooldown(normalizedEmail, now);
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
            // Khóa bi quan dòng token đang hoạt động để tuần tự hóa các lần nhập OTP đồng thời (chống lost update / dùng lại)
            Optional<PasswordResetTokenEntity> tokenOpt = tokenDao.lockLatestActiveByUserId(em, user.getId());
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

    static void acquireRequestCooldown(String normalizedEmail, LocalDateTime now) {
        if (REQUEST_COOLDOWNS.size() >= MAX_COOLDOWN_ENTRIES) {
            REQUEST_COOLDOWNS.entrySet()
                .removeIf(entry -> remainingCooldownSeconds(entry.getValue(), now) == 0L);
        }
        long[] waitHolder = new long[1];
        REQUEST_COOLDOWNS.compute(normalizedEmail, (key, previous) -> {
            long wait = remainingCooldownSeconds(previous, now);
            if (wait > 0L) {
                waitHolder[0] = wait;
                return previous;
            }
            return now;
        });
        if (waitHolder[0] > 0L) {
            throw new BusinessException(
                "Bạn vừa yêu cầu mã OTP. Vui lòng chờ " + waitHolder[0] + " giây rồi thử lại.");
        }
    }

    static void releaseRequestCooldown(String normalizedEmail, LocalDateTime claimedAt) {
        REQUEST_COOLDOWNS.remove(normalizedEmail, claimedAt);
    }

    static void clearRequestCooldownsForTest() {
        REQUEST_COOLDOWNS.clear();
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
            // Trả thông báo trung tính đồng nhất để không làm lộ sự tồn tại của tài khoản
            return ResetOutcome.invalidOrExpired();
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
    }
}
