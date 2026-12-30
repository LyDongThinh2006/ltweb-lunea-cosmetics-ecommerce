package com.lunea.util;

import com.lunea.config.VnpayConfig;
import com.lunea.entity.PaymentEntity;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.AllArgsConstructor;
import lombok.Getter;

public final class VnpayUtil {
    public static final String VERSION = "2.1.0";
    public static final String COMMAND_PAY = "pay";
    public static final String ORDER_TYPE = "other";
    public static final String CURRENCY_VND = "VND";
    public static final String LOCALE_VN = "vn";
    public static final String TRANSACTION_PREFIX = "VNPAY-";
    public static final long EXPIRE_MINUTES = 15L;
    public static final ZoneId TIME_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final DateTimeFormatter VNPAY_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private VnpayUtil() { }

    public static String buildTxnRef(String orderCode, long paymentId) {
        if (orderCode == null || orderCode.isBlank() || paymentId <= 0) {
            throw new IllegalArgumentException("Mã đơn hàng hoặc mã thanh toán không hợp lệ");
        }
        return orderCode.strip() + "-" + paymentId;
    }

    public static Optional<TxnRef> parseTxnRef(String rawTxnRef) {
        if (rawTxnRef == null || rawTxnRef.isBlank()) {
            return Optional.empty();
        }
        String value = rawTxnRef.strip();
        int separator = value.lastIndexOf('-');
        if (separator <= 0 || separator >= value.length() - 1) {
            return Optional.empty();
        }
        String orderCode = value.substring(0, separator);
        String paymentPart = value.substring(separator + 1);
        try {
            long paymentId = Long.parseLong(paymentPart);
            if (paymentId <= 0) {
                return Optional.empty();
            }
            return Optional.of(new TxnRef(orderCode, paymentId, value));
        } catch (NumberFormatException failure) {
            return Optional.empty();
        }
    }

    public static String toVnpayAmount(BigDecimal amount) {
        if (!VnpayConfig.isSupportedAmount(amount)) {
            throw new IllegalArgumentException("Số tiền không thuộc phạm vi hỗ trợ của VNPAY");
        }
        return amount.multiply(HUNDRED).setScale(0, RoundingMode.UNNECESSARY).toPlainString();
    }

    public static Optional<BigDecimal> parseVnpayAmount(String rawAmount) {
        if (rawAmount == null || rawAmount.isBlank()) {
            return Optional.empty();
        }
        String trimmed = rawAmount.strip();
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                return Optional.empty();
            }
        }
        try {
            BigDecimal minorUnits = new BigDecimal(trimmed);
            if (minorUnits.signum() <= 0) {
                return Optional.empty();
            }
            return Optional.of(minorUnits.movePointLeft(2));
        } catch (NumberFormatException failure) {
            return Optional.empty();
        }
    }

    public static Optional<LocalDateTime> parsePayDate(String rawPayDate) {
        if (rawPayDate == null || rawPayDate.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDateTime.parse(rawPayDate.strip(), VNPAY_DATE_FORMAT));
        } catch (DateTimeParseException failure) {
            return Optional.empty();
        }
    }

    public static String formatTransactionCode(String vnpTransactionNo, String fallbackTxnRef) {
        String candidate = vnpTransactionNo == null ? "" : vnpTransactionNo.strip();
        if (candidate.isEmpty() || "0".equals(candidate)) {
            candidate = fallbackTxnRef == null ? "" : fallbackTxnRef.strip();
        }
        if (candidate.isEmpty()) {
            return null;
        }
        String full = TRANSACTION_PREFIX + candidate;
        return full.length() <= PaymentEntity.MAX_REFERENCE_LENGTH
                ? full : full.substring(0, PaymentEntity.MAX_REFERENCE_LENGTH);
    }

    public static String buildOrderInfo(String orderCode) {
        return "Thanh toan don hang " + orderCode.strip();
    }

    public static String buildPaymentUrl(VnpayConfig config, String orderCode, long paymentId, BigDecimal amount,
                                         String returnUrl, String clientIp) {
        return buildPaymentUrl(config, orderCode, paymentId, amount, returnUrl, clientIp, ZonedDateTime.now(TIME_ZONE));
    }

    public static String buildPaymentUrl(VnpayConfig config, String orderCode, long paymentId, BigDecimal amount,
                                         String returnUrl, String clientIp, ZonedDateTime now) {
        ZonedDateTime vnNow = now.withZoneSameInstant(TIME_ZONE);
        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version", VERSION);
        params.put("vnp_Command", COMMAND_PAY);
        params.put("vnp_TmnCode", config.getTmnCode());
        params.put("vnp_Amount", toVnpayAmount(amount));
        params.put("vnp_CurrCode", CURRENCY_VND);
        params.put("vnp_TxnRef", buildTxnRef(orderCode, paymentId));
        params.put("vnp_OrderInfo", buildOrderInfo(orderCode));
        params.put("vnp_OrderType", ORDER_TYPE);
        params.put("vnp_Locale", LOCALE_VN);
        params.put("vnp_ReturnUrl", returnUrl);
        params.put("vnp_IpAddr", normalizeIp(clientIp));
        params.put("vnp_CreateDate", vnNow.format(VNPAY_DATE_FORMAT));
        params.put("vnp_ExpireDate", vnNow.plusMinutes(EXPIRE_MINUTES).format(VNPAY_DATE_FORMAT));

        String hashData = buildHashData(params);
        String query = buildQueryString(params);
        String secureHash = hmacSha512(config.getHashSecret(), hashData);
        return config.getPayUrl() + "?" + query + "&vnp_SecureHash=" + secureHash;
    }

    public static boolean verifySignature(Map<String, String> vnpParams, String hashSecret) {
        if (vnpParams == null || hashSecret == null || hashSecret.isBlank()) {
            return false;
        }
        String suppliedHash = vnpParams.get("vnp_SecureHash");
        if (suppliedHash == null || suppliedHash.isBlank()) {
            return false;
        }
        Map<String, String> signable = new TreeMap<>();
        for (Map.Entry<String, String> entry : vnpParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key == null || value == null || value.isEmpty()) {
                continue;
            }
            if (!key.startsWith("vnp_") || "vnp_SecureHash".equals(key) || "vnp_SecureHashType".equals(key)) {
                continue;
            }
            signable.put(key, value);
        }
        if (signable.isEmpty()) {
            return false;
        }
        String expected = hmacSha512(hashSecret, buildHashData(signable));
        return MessageDigest.isEqual(
                expected.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                suppliedHash.strip().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
    }

    public static String hmacSha512(String secret, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            hmac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] digest = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hex.append(String.format("%02x", value & 0xff));
            }
            return hex.toString();
        } catch (GeneralSecurityException failure) {
            throw new IllegalStateException("Không thể tạo chữ ký HMAC-SHA512 cho VNPAY", failure);
        }
    }

    public static Map<String, String> extractVnpParams(HttpServletRequest request) {
        Map<String, String> params = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            String key = entry.getKey();
            String[] values = entry.getValue();
            if (key != null && key.startsWith("vnp_") && values != null && values.length > 0 && values[0] != null) {
                params.put(key, values[0]);
            }
        }
        return params;
    }

    public static String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            String first = (comma >= 0 ? forwarded.substring(0, comma) : forwarded).strip();
            if (!first.isEmpty()) {
                return normalizeIp(first);
            }
        }
        return normalizeIp(request.getRemoteAddr());
    }

    private static String normalizeIp(String ip) {
        if (ip == null || ip.isBlank() || "::1".equals(ip.strip()) || "0:0:0:0:0:0:0:1".equals(ip.strip())) {
            return "127.0.0.1";
        }
        return ip.strip();
    }

    private static String buildHashData(Map<String, String> sortedParams) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (!builder.isEmpty()) {
                builder.append('&');
            }
            builder.append(entry.getKey())
                    .append('=')
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return builder.toString();
    }

    private static String buildQueryString(Map<String, String> sortedParams) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (!builder.isEmpty()) {
                builder.append('&');
            }
            builder.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    .append('=')
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return builder.toString();
    }

    @Getter
    @AllArgsConstructor
    public static final class TxnRef {
        private final String orderCode;
        private final long paymentId;
        private final String rawValue;
    }
}
