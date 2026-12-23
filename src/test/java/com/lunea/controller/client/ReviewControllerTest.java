package com.lunea.controller.client;

import com.lunea.dto.SessionUserDTO;
import com.lunea.util.FlashUtil;
import com.lunea.util.SessionUtil;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ReviewControllerTest {

    @Test
    void invalidRatingRedirectsBackWithFlashErrorInsteadOf422() throws Exception {
        Exchange exchange = new Exchange(Map.of(
            "productId", "10",
            "rating", "0",
            "comment", "Ổn",
            "returnUrl", "/product?slug=serum-duong-am"
        ));
        exchange.sessionAttributes.put(
            SessionUtil.USER_ATTR,
            new SessionUserDTO(5L, "Nguyen An", "CUSTOMER", null)
        );

        ReviewController controller = new ReviewController();
        controller.service((ServletRequest) exchange.request, (ServletResponse) exchange.response);

        assertEquals(0, exchange.errorStatus);
        assertEquals("/lunea/product?slug=serum-duong-am", exchange.redirectLocation);

        FlashUtil.Message flash = (FlashUtil.Message) exchange.sessionAttributes.get("flash");
        assertNotNull(flash);
        assertEquals("danger", flash.getType());
        assertEquals("Điểm đánh giá phải từ 1 đến 5 sao", flash.getMessage());
    }

    @Test
    void oversizedCommentRedirectsBackWithCommentErrorAndSafeFallback() throws Exception {
        Exchange exchange = new Exchange(Map.of(
            "productId", "10",
            "rating", "5",
            "comment", "a".repeat(2001),
            "returnUrl", "https://evil.example/phish"
        ));
        exchange.sessionAttributes.put(
            SessionUtil.USER_ATTR,
            new SessionUserDTO(5L, "Nguyen An", "CUSTOMER", null)
        );

        ReviewController controller = new ReviewController();
        controller.service((ServletRequest) exchange.request, (ServletResponse) exchange.response);

        assertEquals(0, exchange.errorStatus);
        assertEquals("/lunea/home", exchange.redirectLocation);

        FlashUtil.Message flash = (FlashUtil.Message) exchange.sessionAttributes.get("flash");
        assertNotNull(flash);
        assertEquals("danger", flash.getType());
        assertEquals("Bình luận tối đa 2000 ký tự", flash.getMessage());
    }

    @Test
    void nonNumericRatingRedirectsBackWithFlashErrorInsteadOf422() throws Exception {
        Exchange exchange = new Exchange(Map.of(
            "productId", "10",
            "rating", "abc",
            "comment", "Tốt",
            "returnUrl", "/product?slug=kem-chong-nang"
        ));
        exchange.sessionAttributes.put(
            SessionUtil.USER_ATTR,
            new SessionUserDTO(5L, "Nguyen An", "CUSTOMER", null)
        );

        ReviewController controller = new ReviewController();
        controller.service((ServletRequest) exchange.request, (ServletResponse) exchange.response);

        assertEquals(0, exchange.errorStatus);
        assertEquals("/lunea/product?slug=kem-chong-nang", exchange.redirectLocation);

        FlashUtil.Message flash = (FlashUtil.Message) exchange.sessionAttributes.get("flash");
        assertNotNull(flash);
        assertEquals("danger", flash.getType());
        assertEquals("Vui lòng nhập số nguyên hợp lệ", flash.getMessage());
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }

    private static final class Exchange {
        private final Map<String, String> parameters;
        private final Map<String, Object> attributes = new HashMap<>();
        private final Map<String, Object> sessionAttributes = new HashMap<>();
        private int errorStatus;
        private String redirectLocation;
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
            this.request = proxy(HttpServletRequest.class, (obj, method, args) -> switch (method.getName()) {
                case "getMethod" -> "POST";
                case "getContextPath" -> "/lunea";
                case "getSession" -> session;
                case "getParameter" -> parameters.get(args[0]);
                case "setAttribute" -> attributes.put((String) args[0], args[1]);
                default -> throw new AssertionError(method);
            });
            this.response = proxy(HttpServletResponse.class, (obj, method, args) -> {
                switch (method.getName()) {
                    case "setStatus", "sendError" -> errorStatus = (int) args[0];
                    case "sendRedirect" -> redirectLocation = (String) args[0];
                    default -> throw new AssertionError(method);
                }
                return null;
            });
        }
    }
}
