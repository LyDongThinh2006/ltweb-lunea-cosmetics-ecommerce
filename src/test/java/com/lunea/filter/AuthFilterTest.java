package com.lunea.filter;

import com.lunea.dto.SessionUserDTO;
import com.lunea.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class AuthFilterTest {
    @Test
    void requiresLoginWhenSessionIsInvalidatedDuringAccountReload() throws Exception {
        SessionUserDTO user = new SessionUserDTO(1L, "Khách hàng", "CUSTOMER", null);
        AtomicBoolean invalidated = new AtomicBoolean();
        AuthService authService = new AuthService() {
            @Override
            public Optional<SessionUserDTO> reload(Long userId) {
                assertEquals(user.getId(), userId);
                invalidated.set(true);
                return Optional.of(user);
            }
        };
        HttpSession session = (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpSession.class}, (proxy, method, args) -> {
                    if (invalidated.get()) throw new IllegalStateException("Session is invalidated");
                    return method.getName().equals("getAttribute") ? user : null;
                });
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getSession" -> session;
                    case "getServletPath" -> "/account/orders";
                    case "getHeader" -> "X-Requested-With".equals(args[0]) ? "XMLHttpRequest" : null;
                    default -> null;
                });
        AtomicInteger status = new AtomicInteger(HttpServletResponse.SC_OK);
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletResponse.class}, (proxy, method, args) -> {
                    if (method.getName().equals("sendError")) status.set((Integer) args[0]);
                    return null;
                });

        new AuthFilter(authService).doFilter(request, response,
                (req, resp) -> fail("An invalidated session must not reach the controller"));

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, status.get());
    }
}
