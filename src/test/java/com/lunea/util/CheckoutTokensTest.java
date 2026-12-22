package com.lunea.util;

import com.lunea.exception.BusinessException;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckoutTokensTest {
    private static final Instant NOW = Instant.parse("2026-12-10T01:00:00Z");

    @Test
    void tokenCanBeReplayedOnlyWithinItsSessionAccountAndLifetime() {
        HttpSession session = session(new HashMap<>());
        String token = CheckoutTokens.issue(session, 1, NOW);
        assertEquals(22, token.length());
        assertDoesNotThrow(() -> CheckoutTokens.verify(session, 1, token, NOW));
        assertDoesNotThrow(() -> CheckoutTokens.verify(session, 1, token, NOW.plusSeconds(1799)));
        assertThrows(BusinessException.class, () -> CheckoutTokens.verify(session, 1, token, NOW.plusSeconds(1800)));
        assertThrows(BusinessException.class, () -> CheckoutTokens.verify(session, 2, token, NOW));
        assertThrows(BusinessException.class, () -> CheckoutTokens.verify(session(new HashMap<>()), 1, token, NOW));
        assertThrows(BusinessException.class, () -> CheckoutTokens.verify(session, 1, "unknown", NOW));

        CheckoutTokens.clear(session);
        assertThrows(BusinessException.class, () -> CheckoutTokens.verify(session, 1, token, NOW));
    }

    @Test
    void issuingForAnotherCustomerInvalidatesPreviousCustomerTokens() {
        HttpSession session = session(new HashMap<>());
        assertThrows(IllegalArgumentException.class, () -> CheckoutTokens.issue(session, 0, NOW));
        String oldToken = CheckoutTokens.issue(session, 1, NOW);
        String activeToken = CheckoutTokens.issue(session, 2, NOW);

        assertThrows(BusinessException.class, () -> CheckoutTokens.verify(session, 1, oldToken, NOW));
        assertThrows(BusinessException.class, () -> CheckoutTokens.verify(null, 2, activeToken, NOW));
        assertDoesNotThrow(() -> CheckoutTokens.verify(session, 2, activeToken, NOW));
    }

    @Test
    void concurrentTabsKeepDistinctTokensAndEvictTheOldestAtCapacity() throws Exception {
        var attributes = new HashMap<String, Object>();
        HttpSession session = session(attributes);
        String oldest = CheckoutTokens.issue(session, 1, NOW);

        try (var executor = Executors.newFixedThreadPool(4)) {
            var requests = IntStream.range(0, 10)
                    .mapToObj(i -> executor.submit(() -> CheckoutTokens.issue(session(attributes), 1, NOW)))
                    .toList();
            var tokens = new HashSet<String>();
            for (var request : requests) {
                tokens.add(request.get(5, TimeUnit.SECONDS));
            }
            assertEquals(10, tokens.size());
            tokens.forEach(token -> CheckoutTokens.verify(session, 1, token, NOW));
        }
        assertThrows(BusinessException.class, () -> CheckoutTokens.verify(session, 1, oldest, NOW));
    }

    private static HttpSession session(Map<String, Object> attributes) {
        return (HttpSession) Proxy.newProxyInstance(HttpSession.class.getClassLoader(),
                new Class<?>[] {HttpSession.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getAttribute" -> attributes.get(args[0]);
                    case "setAttribute" -> attributes.put((String) args[0], args[1]);
                    case "removeAttribute" -> attributes.remove(args[0]);
                    default -> throw new AssertionError(method);
                });
    }
}
