package com.lunea.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OtpUtilTest {
    @Test
    void generatesSixDigitNumericCodes() {
        for (int i = 0; i < 50; i++) {
            String code = OtpUtil.generateSixDigitCode();
            assertTrue(code.matches("^\\d{6}$"), "OTP phải gồm đúng 6 chữ số: " + code);
        }
    }

    @Test
    void hashesWithSha256AndVerifiesMatch() {
        String hash = OtpUtil.hash("042819");
        assertEquals(64, hash.length());
        assertNotEquals("042819", hash);
        assertTrue(OtpUtil.matches("042819", hash));
        assertFalse(OtpUtil.matches("042818", hash));
        assertFalse(OtpUtil.matches(null, hash));
        assertFalse(OtpUtil.matches("042819", ""));
    }
}
