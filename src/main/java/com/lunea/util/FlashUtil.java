package com.lunea.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class FlashUtil {
    private FlashUtil() { }

    public static void success(HttpServletRequest request, String message) { put(request, "success", message); }
    public static void error(HttpServletRequest request, String message) { put(request, "danger", message); }

    private static void put(HttpServletRequest request, String type, String message) {
        request.getSession().setAttribute("flash", new Message(type, message));
    }

    public static void moveToRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        synchronized (session) {
            Object message = session.getAttribute("flash");
            session.removeAttribute("flash");
            if (message != null) request.setAttribute("flash", message);
        }
    }

    public static final class Message {
        private final String type;
        private final String message;
        private Message(String type, String message) { this.type = type; this.message = message; }
        public String getType() { return type; }
        public String getMessage() { return message; }
    }
}
