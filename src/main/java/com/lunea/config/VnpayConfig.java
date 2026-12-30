package com.lunea.config;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import java.util.function.UnaryOperator;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class VnpayConfig {
    public static final String DEFAULT_PAY_URL = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("5000");
    public static final BigDecimal MAX_AMOUNT_EXCLUSIVE = new BigDecimal("1000000000");

    private final String tmnCode;
    private final String hashSecret;
    private final String payUrl;
    private final String returnUrl;

    public static Optional<VnpayConfig> configured() {
        return configured(System::getenv);
    }

    static Optional<VnpayConfig> configured(UnaryOperator<String> env) {
        String tmnCode = strip(env.apply("LUNEA_VNPAY_TMN_CODE"));
        String hashSecret = strip(env.apply("LUNEA_VNPAY_HASH_SECRET"));
        if (tmnCode == null || hashSecret == null) {
            return Optional.empty();
        }
        String payUrl = strip(env.apply("LUNEA_VNPAY_PAY_URL"));
        if (payUrl == null) {
            payUrl = DEFAULT_PAY_URL;
        }
        if (!isHttpUrl(payUrl)) {
            return Optional.empty();
        }
        String returnUrl = strip(env.apply("LUNEA_VNPAY_RETURN_URL"));
        if (returnUrl != null && !isHttpUrl(returnUrl)) {
            return Optional.empty();
        }
        return Optional.of(new VnpayConfig(tmnCode, hashSecret, payUrl, returnUrl));
    }

    public static boolean isSupportedAmount(BigDecimal amount) {
        return amount != null
                && amount.compareTo(MIN_AMOUNT) >= 0
                && amount.compareTo(MAX_AMOUNT_EXCLUSIVE) < 0
                && amount.stripTrailingZeros().scale() <= 2;
    }

    /** Ưu tiên biến môi trường LUNEA_VNPAY_RETURN_URL, fallback ghép từ request (hỗ trợ reverse proxy). */
    public String resolveReturnUrl(HttpServletRequest request) {
        if (returnUrl != null) {
            return returnUrl;
        }
        String scheme = firstForwardedValue(request.getHeader("X-Forwarded-Proto"));
        if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
            scheme = request.getScheme();
        } else {
            scheme = scheme.toLowerCase(Locale.ROOT);
        }

        String host = firstForwardedValue(request.getHeader("X-Forwarded-Host"));
        if (host == null) {
            int port = request.getServerPort();
            boolean defaultPort = ("http".equalsIgnoreCase(scheme) && port == 80)
                    || ("https".equalsIgnoreCase(scheme) && port == 443);
            host = defaultPort ? request.getServerName() : request.getServerName() + ":" + port;
        }

        String contextPath = request.getContextPath();
        return scheme + "://" + host + (contextPath == null ? "" : contextPath) + "/payments/vnpay/return";
    }

    private static String firstForwardedValue(String header) {
        if (header == null || header.isBlank()) {
            return null;
        }
        int comma = header.indexOf(',');
        String value = (comma >= 0 ? header.substring(0, comma) : header).strip();
        return value.isEmpty() ? null : value;
    }

    private static String strip(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }

    private static boolean isHttpUrl(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.startsWith("https://") || lower.startsWith("http://");
    }
}
