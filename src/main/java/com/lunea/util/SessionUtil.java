package com.lunea.util;

import com.lunea.dto.SessionUserDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class SessionUtil {
    public static final String USER_ATTR = "user";
    public static final String CSRF_ATTR = "csrfToken";
    private static final String CHECKOUT_TOKEN_PREFIX = "checkout:";

    private SessionUtil() { }

    public static SessionUserDTO currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (SessionUserDTO) session.getAttribute(USER_ATTR);
    }

    public static void clearCheckoutTokens(HttpSession session) {
        if (session == null) {
            return;
        }
        CheckoutTokens.clear(session);

        List<String> toRemove = new ArrayList<>();
        Enumeration<String> names = session.getAttributeNames();

        while (names.hasMoreElements()) {
            String name = names.nextElement();
            if (name.startsWith(CHECKOUT_TOKEN_PREFIX)) {
                toRemove.add(name);
            }
        }

        for (String name : toRemove) {
            session.removeAttribute(name);
        }
    }
}
