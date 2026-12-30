package com.lunea.config;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VnpayConfigTest {
    @Test
    void returnsEmptyWhenRequiredEnvVarsMissingOrInvalid() {
        assertTrue(VnpayConfig.configured(key -> null).isEmpty());
        assertTrue(VnpayConfig.configured(Map.of("LUNEA_VNPAY_TMN_CODE", "DEMO")::get).isEmpty());
        assertTrue(VnpayConfig.configured(Map.of(
                "LUNEA_VNPAY_TMN_CODE", "DEMO",
                "LUNEA_VNPAY_HASH_SECRET", "SECRET",
                "LUNEA_VNPAY_PAY_URL", "ftp://invalid.example")::get).isEmpty());
    }

    @Test
    void loadsDefaultsAndResolvesReturnUrlFromEnvOrProxyHeaders() {
        VnpayConfig defaults = VnpayConfig.configured(Map.of(
                "LUNEA_VNPAY_TMN_CODE", " DEMO123 ",
                "LUNEA_VNPAY_HASH_SECRET", " SECRET456 ")::get).orElseThrow();
        assertEquals("DEMO123", defaults.getTmnCode());
        assertEquals("SECRET456", defaults.getHashSecret());
        assertEquals(VnpayConfig.DEFAULT_PAY_URL, defaults.getPayUrl());
        assertNull(defaults.getReturnUrl());

        HttpServletRequest localReq = mockRequest("http", "localhost", 8080, "/lunea", null, null);
        assertEquals("http://localhost:8080/lunea/payments/vnpay/return", defaults.resolveReturnUrl(localReq));

        HttpServletRequest proxiedReq = mockRequest("http", "10.0.0.2", 8080, "", "https", "lunea.onrender.com");
        assertEquals("https://lunea.onrender.com/payments/vnpay/return", defaults.resolveReturnUrl(proxiedReq));

        VnpayConfig explicit = VnpayConfig.configured(Map.of(
                "LUNEA_VNPAY_TMN_CODE", "DEMO123",
                "LUNEA_VNPAY_HASH_SECRET", "SECRET456",
                "LUNEA_VNPAY_RETURN_URL", "https://shop.example/payments/vnpay/return")::get).orElseThrow();
        assertEquals("https://shop.example/payments/vnpay/return", explicit.resolveReturnUrl(localReq));
    }

    @Test
    void validatesVnpayAmountBounds() {
        assertFalse(VnpayConfig.isSupportedAmount(null));
        assertFalse(VnpayConfig.isSupportedAmount(BigDecimal.ZERO));
        assertFalse(VnpayConfig.isSupportedAmount(new BigDecimal("4999")));
        assertTrue(VnpayConfig.isSupportedAmount(new BigDecimal("5000")));
        assertTrue(VnpayConfig.isSupportedAmount(new BigDecimal("250000.00")));
        assertTrue(VnpayConfig.isSupportedAmount(new BigDecimal("999999999")));
        assertFalse(VnpayConfig.isSupportedAmount(new BigDecimal("1000000000")));
    }

    private static HttpServletRequest mockRequest(String scheme, String host, int port, String contextPath,
                                                  String forwardedProto, String forwardedHost) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                VnpayConfigTest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getScheme" -> scheme;
                    case "getServerName" -> host;
                    case "getServerPort" -> port;
                    case "getContextPath" -> contextPath;
                    case "getHeader" -> {
                        if ("X-Forwarded-Proto".equals(args[0])) yield forwardedProto;
                        if ("X-Forwarded-Host".equals(args[0])) yield forwardedHost;
                        yield null;
                    }
                    default -> null;
                });
    }
}
