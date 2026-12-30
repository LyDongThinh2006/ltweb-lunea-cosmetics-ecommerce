package com.lunea.filter;

import com.lunea.util.CsrfUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsrfFilterTest {
    @Test
    void rejectsPostWithoutTokenAndAcceptsValidToken() throws Exception {
        String token = CsrfUtil.newToken();
        assertFilter("POST", token, null, null, 403);
        assertFilter("POST", token, null, "wrong", 403);
        assertFilter("POST", token, null, token, 200);
        assertFilter("POST", null, null, token, 403);
    }

    @Test
    void checksOtherWriteMethodsAndPrefersTheHeader() throws Exception {
        String token = CsrfUtil.newToken();
        for (String method : new String[] {"POST", "PUT", "PATCH", "DELETE"}) {
            assertFilter(method, token, null, null, 403);
            assertFilter(method, token, token, null, 200);
            assertFilter(method, token, "wrong", token, 403);
        }
    }

    @Test
    void doesNotCreateSessionForVnpayIpnGetRequests() throws Exception {
        AtomicBoolean reachedServlet = new AtomicBoolean();
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getMethod" -> "GET";
                    case "getServletPath" -> "/payments/vnpay/ipn";
                    case "getSession" -> throw new AssertionError("VNPAY IPN must not create a session");
                    default -> null;
                });
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletResponse.class}, (proxy, method, args) -> null);

        new CsrfFilter().doFilter(request, response, (req, resp) -> reachedServlet.set(true));
        assertEquals(true, reachedServlet.get());
    }

    private void assertFilter(String httpMethod, String token, String header, String form, int expectedStatus)
            throws Exception {
        AtomicInteger status = new AtomicInteger(200);
        AtomicBoolean reachedServlet = new AtomicBoolean();
        HttpSession session = token == null ? null : (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpSession.class}, (proxy, method, args) ->
                        method.getName().equals("getAttribute") && "csrfToken".equals(args[0]) ? token : null);
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getMethod" -> httpMethod;
                    case "getSession" -> {
                        assertEquals(false, args[0], "Write requests must use the existing session");
                        yield session;
                    }
                    case "getHeader" -> "X-CSRF-Token".equals(args[0]) ? header : null;
                    case "getParameter" -> "_csrf".equals(args[0]) ? form : null;
                    default -> null;
                });
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletResponse.class}, (proxy, method, args) -> {
                    if (method.getName().equals("sendError")) status.set((Integer) args[0]);
                    return null;
                });

        new CsrfFilter().doFilter(request, response, (req, resp) -> reachedServlet.set(true));

        assertEquals(expectedStatus, status.get(), httpMethod);
        assertEquals(expectedStatus == 200, reachedServlet.get(), httpMethod);
    }
}
