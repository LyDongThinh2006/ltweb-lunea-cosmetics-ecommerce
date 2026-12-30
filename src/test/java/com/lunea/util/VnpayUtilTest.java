package com.lunea.util;

import com.lunea.config.VnpayConfig;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VnpayUtilTest {
    private static final String SECRET = "SANDBOX_HASH_SECRET_KEY_123456";

    @Test
    void buildsSignedUrlAndVerifiesSignature() throws Exception {
        VnpayConfig config = config();
        ZonedDateTime now = ZonedDateTime.of(2026, 12, 30, 17, 30, 0, 0, VnpayUtil.TIME_ZONE);
        String url = VnpayUtil.buildPaymentUrl(config, "LN20260001", 42L, new BigDecimal("250000"),
                "http://localhost:8080/lunea/payments/vnpay/return", "0:0:0:0:0:0:0:1", now);

        assertTrue(url.startsWith(VnpayConfig.DEFAULT_PAY_URL + "?"));
        Map<String, String> params = parseQuery(url);
        assertEquals("2.1.0", params.get("vnp_Version"));
        assertEquals("pay", params.get("vnp_Command"));
        assertEquals("TMN001", params.get("vnp_TmnCode"));
        assertEquals("25000000", params.get("vnp_Amount"));
        assertEquals("LN20260001-42", params.get("vnp_TxnRef"));
        assertEquals("Thanh toan don hang LN20260001", params.get("vnp_OrderInfo"));
        assertEquals("127.0.0.1", params.get("vnp_IpAddr"));
        assertEquals("20261230173000", params.get("vnp_CreateDate"));
        assertEquals("20261230174500", params.get("vnp_ExpireDate"));

        assertTrue(VnpayUtil.verifySignature(params, SECRET));

        Map<String, String> withHashType = new LinkedHashMap<>(params);
        withHashType.put("vnp_SecureHashType", "HMACSHA512");
        assertTrue(VnpayUtil.verifySignature(withHashType, SECRET));

        Map<String, String> tampered = new LinkedHashMap<>(params);
        tampered.put("vnp_Amount", "10000000");
        assertFalse(VnpayUtil.verifySignature(tampered, SECRET));
        assertFalse(VnpayUtil.verifySignature(params, "WRONG_SECRET"));
    }

    @Test
    void parsesTxnRefAmountPayDateAndTransactionCode() {
        var parsed = VnpayUtil.parseTxnRef("LN-2026-01-98").orElseThrow();
        assertEquals("LN-2026-01", parsed.getOrderCode());
        assertEquals(98L, parsed.getPaymentId());
        assertTrue(VnpayUtil.parseTxnRef("").isEmpty());
        assertTrue(VnpayUtil.parseTxnRef("LN202601").isEmpty());
        assertTrue(VnpayUtil.parseTxnRef("LN202601-0").isEmpty());
        assertTrue(VnpayUtil.parseTxnRef("LN202601-abc").isEmpty());

        assertEquals(0, new BigDecimal("250000").compareTo(VnpayUtil.parseVnpayAmount("25000000").orElseThrow()));
        assertTrue(VnpayUtil.parseVnpayAmount("0").isEmpty());
        assertTrue(VnpayUtil.parseVnpayAmount("-100").isEmpty());
        assertTrue(VnpayUtil.parseVnpayAmount("12a").isEmpty());

        assertEquals(LocalDateTime.of(2026, 12, 30, 17, 35, 12),
                VnpayUtil.parsePayDate("20261230173512").orElseThrow());
        assertTrue(VnpayUtil.parsePayDate("invalid").isEmpty());

        assertEquals("VNPAY-14567890", VnpayUtil.formatTransactionCode("14567890", "LN01-5"));
        assertEquals("VNPAY-LN01-5", VnpayUtil.formatTransactionCode("0", "LN01-5"));
    }

    private static VnpayConfig config() throws Exception {
        var method = VnpayConfig.class.getDeclaredMethod("configured", java.util.function.UnaryOperator.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        var optional = (java.util.Optional<VnpayConfig>) method.invoke(null,
                (java.util.function.UnaryOperator<String>) Map.of(
                        "LUNEA_VNPAY_TMN_CODE", "TMN001",
                        "LUNEA_VNPAY_HASH_SECRET", SECRET)::get);
        return optional.orElseThrow();
    }

    private static Map<String, String> parseQuery(String url) {
        String query = url.substring(url.indexOf('?') + 1);
        Map<String, String> params = new LinkedHashMap<>();
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            String key = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
            String value = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            params.put(key, value);
        }
        return params;
    }
}
