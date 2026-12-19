package com.lunea.util;

import com.lunea.exception.BusinessException;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;

public final class CheckoutTokens {
    private static final String SESSION_KEY = "checkoutTokens";
    private static final Duration TTL = Duration.ofMinutes(30);
    private static final int LIMIT = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private CheckoutTokens() { }

    public static String issue(HttpSession session, long customerId) {
        return issue(session, customerId, Instant.now());
    }

    public static void verify(HttpSession session, long customerId, String token) {
        verify(session, customerId, token, Instant.now());
    }

    public static synchronized void clear(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
    }

    // Khóa chung chỉ bảo vệ thao tác ngắn trên session, kể cả khi request nhận wrapper khác nhau.
    static synchronized String issue(HttpSession session, long customerId, Instant now) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("ID khách hàng phải lớn hơn 0");
        }
        var tokens = new LinkedHashMap<String, Entry>();
        if (session.getAttribute(SESSION_KEY) instanceof Tokens existing) {
            tokens.putAll(existing.entries);
            tokens.values().removeIf(entry -> entry.customerId != customerId || !now.isBefore(entry.expiresAt));
        }
        if (tokens.size() >= LIMIT) {
            tokens.pollFirstEntry();
        }

        byte[] bytes = new byte[15];
        String token;
        do {
            RANDOM.nextBytes(bytes);
            token = "LN" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } while (tokens.containsKey(token));
        tokens.put(token, new Entry(customerId, now.plus(TTL)));
        session.setAttribute(SESSION_KEY, new Tokens(tokens));
        return token;
    }

    static synchronized void verify(HttpSession session, long customerId, String token, Instant now) {
        if (session != null && session.getAttribute(SESSION_KEY) instanceof Tokens tokens) {
            Entry entry = tokens.entries.get(token);
            if (entry != null && entry.customerId == customerId && now.isBefore(entry.expiresAt)) {
                return;
            }
        }
        throw new BusinessException("Phiên đặt hàng không hợp lệ hoặc đã hết hạn. Vui lòng tải lại trang.");
    }

    private static final class Tokens implements Serializable {
        private static final long serialVersionUID = 1L;

        private final LinkedHashMap<String, Entry> entries;

        private Tokens(LinkedHashMap<String, Entry> entries) {
            this.entries = entries;
        }
    }

    private static final class Entry implements Serializable {
        private static final long serialVersionUID = 1L;

        private final long customerId;
        private final Instant expiresAt;

        private Entry(long customerId, Instant expiresAt) {
            this.customerId = customerId;
            this.expiresAt = expiresAt;
        }
    }
}
