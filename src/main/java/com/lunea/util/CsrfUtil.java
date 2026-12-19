package com.lunea.util;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class CsrfUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private CsrfUtil() { }

    public static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String ensureToken(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(SessionUtil.CSRF_ATTR);
            if (token == null) {
                token = newToken();
                session.setAttribute(SessionUtil.CSRF_ATTR, token);
            }
            return token;
        }
    }

    public static boolean matches(String expected, String supplied) {
        return expected != null && supplied != null && !expected.isBlank() && supplied.length() <= 128
                && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                        supplied.getBytes(StandardCharsets.UTF_8));
    }
}
