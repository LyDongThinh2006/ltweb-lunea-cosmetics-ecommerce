package com.lunea.util;

import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuestCartUtilTest {
    @Test
    void concurrentFirstRequestsShareOneCartAndKeepEveryAddition() throws Exception {
        var attributes = new HashMap<String, Object>();
        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(4)) {
            var requests = IntStream.range(0, 20).mapToObj(i -> executor.submit(() -> {
                assertTrue(start.await(5, TimeUnit.SECONDS));
                var cart = GuestCartUtil.getOrCreate(session(attributes));
                GuestCartUtil.add(cart, 101, 1);
                return cart;
            })).toList();
            start.countDown();

            var cart = requests.getFirst().get(5, TimeUnit.SECONDS);
            for (var request : requests) {
                assertSame(cart, request.get(5, TimeUnit.SECONDS));
            }
            assertEquals(Map.of(101L, 20), cart);
            assertTrue(GuestCartUtil.getOrCreate(session(new HashMap<>())).isEmpty());
        }
    }

    @Test
    void rejectsInvalidQuantitiesAndDoesNotRecreateARemovedLine() {
        var cart = GuestCartUtil.getOrCreate(session(new HashMap<>()));
        GuestCartUtil.add(cart, 101, 98);
        GuestCartUtil.add(cart, 101, 1);
        for (int invalid : new int[] {0, 100, Integer.MAX_VALUE}) {
            assertThrows(BusinessException.class, () -> GuestCartUtil.add(cart, 101, invalid));
            assertThrows(BusinessException.class, () -> GuestCartUtil.update(cart, 101, invalid));
        }
        assertThrows(BusinessException.class, () -> GuestCartUtil.add(cart, 101, 1));
        assertEquals(Map.of(101L, 99), cart);
        GuestCartUtil.update(cart, 101, 1);
        assertEquals(Map.of(101L, 1), cart);
        GuestCartUtil.remove(cart, 101);
        GuestCartUtil.remove(cart, 101);
        assertThrows(NotFoundException.class, () -> GuestCartUtil.update(cart, 101, 1));
        assertTrue(cart.isEmpty());
    }

    @Test
    void rejectsInvalidVariantIdsWithoutChangingTheCart() {
        var cart = GuestCartUtil.getOrCreate(session(new HashMap<>()));
        GuestCartUtil.add(cart, 101, 2);
        assertThrows(BusinessException.class, () -> GuestCartUtil.add(cart, 0, 1));
        assertThrows(BusinessException.class, () -> GuestCartUtil.update(cart, -1, 1));
        assertThrows(BusinessException.class, () -> GuestCartUtil.remove(cart, 0));
        assertEquals(Map.of(101L, 2), cart);
    }

    private static HttpSession session(Map<String, Object> attributes) {
        return (HttpSession) Proxy.newProxyInstance(HttpSession.class.getClassLoader(),
                new Class<?>[] {HttpSession.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getAttribute" -> attributes.get(args[0]);
                    case "setAttribute" -> attributes.put((String) args[0], args[1]);
                    default -> throw new AssertionError(method);
                });
    }
}
