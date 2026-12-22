package com.lunea.util;

import com.lunea.dto.SessionUserDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SessionUtil {
    public static final String USER_ATTR = "user";
    public static final String CSRF_ATTR = "csrfToken";

    private SessionUtil() { }

    public static SessionUserDTO currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (SessionUserDTO) session.getAttribute(USER_ATTR);
    }

}
