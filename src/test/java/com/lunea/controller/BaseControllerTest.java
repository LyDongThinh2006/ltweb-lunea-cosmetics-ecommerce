package com.lunea.controller;

import com.lunea.dto.SessionUserDTO;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.SessionUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class BaseControllerTest {
    @Test
    void currentUserUsesOnlyTheExistingSession() {
        BaseController controller = new BaseController() { };
        var anonymous = proxy(HttpServletRequest.class, (obj, method, args) -> {
            assertEquals("getSession", method.getName());
            assertEquals(false, args[0]);
            return null;
        });
        assertNull(controller.currentUser(anonymous));

        var exchange = new Exchange(Map.of("userId", "999"));
        var user = new SessionUserDTO(12L, "Khách thử", "CUSTOMER", null);
        exchange.sessionAttributes.put(SessionUtil.USER_ATTR, user);
        assertSame(user, controller.currentUser(exchange.request));
    }

    @Test
    void redirectPreservesContextAndRejectsExternalOrAmbiguousDestinations() {
        Exchange exchange = new Exchange(Map.of());
        assertEquals("/lunea/products?q=son%20moi", SafeRedirect.resolve(exchange.request, "/products?q=son%20moi"));

        for (String destination : new String[] {
                null, "https://example.com", "//example.com", "/%2Fexample.com", "/%252fexample.com",
                "/%5Cexample.com", "/%0d%0a", "/a/../outside", "/a/%2e%2e/outside", "/..;x/outside"
        }) {
            assertEquals("/lunea/home", SafeRedirect.resolve(exchange.request, destination), destination);
        }
    }

    @Test
    void invalidParametersKeepFieldErrorsAndTheSubmittedRequest() throws Exception {
        for (String field : new String[] {"id", "paymentMethod"}) {
            Exchange exchange = new Exchange(Map.of("id", "abc", "paymentMethod", "OTHER"));
            BaseController controller = new BaseController() {
                @Override
                protected void doPost(HttpServletRequest request, HttpServletResponse response) {
                    if ("id".equals(field)) {
                        ParamsUtil.requiredLong(request, field);
                    } else {
                        ParamsUtil.enumOrNull(request, field, EPaymentMethod.class);
                    }
                }

                @Override
                protected void showForm(HttpServletRequest request, HttpServletResponse response) {
                    request.setAttribute("retainedValue", request.getParameter(field));
                }
            };
            controller.service(exchange.request, exchange.response);
            assertEquals(422, exchange.status);
            assertEquals(exchange.parameters.get(field), exchange.attributes.get("retainedValue"));
            assertEquals(true, ((Map<?, ?>) exchange.attributes.get("errors")).containsKey(field));
        }
    }

    @Test
    void businessFailureRedirectsAndMovesFlashOnce() throws Exception {
        Exchange exchange = new Exchange(Map.of());
        throwing(new BusinessException("Dữ liệu đã thay đổi")).service(exchange.request, exchange.response);
        assertEquals("/lunea/home", exchange.location);
        FlashUtil.moveToRequest(exchange.request);
        var flash = (FlashUtil.Message) exchange.attributes.get("flash");
        assertEquals("Dữ liệu đã thay đổi", flash.getMessage());
        exchange.attributes.clear();
        FlashUtil.moveToRequest(exchange.request);
        assertFalse(exchange.attributes.containsKey("flash"));
    }

    @Test
    void sendsForbiddenAndNotFoundToTheContainer() throws Exception {
        Exchange forbidden = new Exchange(Map.of());
        throwing(new ForbiddenException()).service(forbidden.request, forbidden.response);
        assertEquals(403, forbidden.status);

        Exchange missing = new Exchange(Map.of());
        throwing(new NotFoundException()).service(missing.request, missing.response);
        assertEquals(404, missing.status);
    }

    private static BaseController throwing(RuntimeException failure) {
        return new BaseController() {
            @Override
            protected void doPost(HttpServletRequest request, HttpServletResponse response) {
                throw failure;
            }
        };
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }

    private static final class Exchange {
        private final Map<String, String> parameters;
        private final Map<String, Object> attributes = new HashMap<>();
        private final Map<String, Object> sessionAttributes = new HashMap<>();
        private int status;
        private String location;
        private final HttpServletRequest request;
        private final HttpServletResponse response;

        private Exchange(Map<String, String> parameters) {
            this.parameters = parameters;
            HttpSession session = proxy(HttpSession.class, (obj, method, args) -> switch (method.getName()) {
                case "getAttribute" -> sessionAttributes.get(args[0]);
                case "setAttribute" -> sessionAttributes.put((String) args[0], args[1]);
                case "removeAttribute" -> sessionAttributes.remove(args[0]);
                default -> throw new AssertionError(method);
            });
            request = proxy(HttpServletRequest.class, (obj, method, args) -> switch (method.getName()) {
                case "getMethod" -> "POST";
                case "getContextPath" -> "/lunea";
                case "getSession" -> session;
                case "getParameter" -> parameters.get(args[0]);
                case "setAttribute" -> attributes.put((String) args[0], args[1]);
                default -> throw new AssertionError(method);
            });
            response = proxy(HttpServletResponse.class, (obj, method, args) -> {
                switch (method.getName()) {
                    case "setStatus", "sendError" -> status = (int) args[0];
                    case "sendRedirect" -> location = (String) args[0];
                    default -> throw new AssertionError(method);
                }
                return null;
            });
        }
    }
}
