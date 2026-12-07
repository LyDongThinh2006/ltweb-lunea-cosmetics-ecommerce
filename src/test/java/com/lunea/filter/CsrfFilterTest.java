package com.lunea.filter;

import com.lunea.util.CsrfUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CsrfFilterTest {
    @Test
    void rejectsPostWithoutTokenAndAcceptsValidToken() throws Exception {
        String token = CsrfUtil.newToken();
        for (String supplied : new String[] {null, "wrong", token}) {
            AtomicInteger status = new AtomicInteger(200);
            AtomicBoolean reachedServlet = new AtomicBoolean();
            HttpSession session = (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[] {HttpSession.class}, (proxy, method, args) ->
                            method.getName().equals("getAttribute") ? token : null);
            HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> switch (method.getName()) {
                        case "getMethod" -> "POST";
                        case "getSession" -> session;
                        case "getParameter" -> supplied;
                        default -> null;
                    });
            HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[] {HttpServletResponse.class}, (proxy, method, args) -> {
                        if (method.getName().equals("sendError")) status.set((Integer) args[0]);
                        return null;
                    });
            new CsrfFilter().doFilter(request, response, (req, resp) -> reachedServlet.set(true));
            assertEquals(supplied != null && supplied.equals(token), reachedServlet.get());
            assertEquals(token.equals(supplied) ? 200 : 403, status.get());
        }
    }
}
