package com.lunea.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class OtpUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    private OtpUtil() { }

    //Sinh mã OTP 6 chữ số ngẫu nhiên an toàn (000000 - 999999)
    public static String generateSixDigitCode() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    // Băm mã OTP bằng SHA-256 dạng hex (64 ký tự) để lưu an toàn trong DB.
    public static String hash(String rawOtp) {
        if (rawOtp == null) {
            throw new IllegalArgumentException("OTP không được null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(rawOtp.getBytes(StandardCharsets.UTF_8));
            return HEX.formatHex(encoded);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Không tìm thấy thuật toán SHA-256", e);
        }
    }

    // So sánh constant-time giữa mã OTP người dùng nhập và hash đã lưu.
    public static boolean matches(String rawOtp, String expectedHash) {
        if (rawOtp == null || expectedHash == null || expectedHash.isBlank()) {
            return false;
        }
        byte[] actualBytes = hash(rawOtp).getBytes(StandardCharsets.UTF_8);
        byte[] expectedBytes = expectedHash.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(actualBytes, expectedBytes);
    }
}
