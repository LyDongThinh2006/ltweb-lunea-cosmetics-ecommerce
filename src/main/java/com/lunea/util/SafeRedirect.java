package com.lunea.util;

import jakarta.servlet.http.HttpServletRequest;

public class SafeRedirect {
    private static final String DEFAULT_PATH = "/home";

    private SafeRedirect() {}

    public static String resolve(HttpServletRequest req, String returnUrl) {
        return resolve(req.getContextPath(), returnUrl);
    }

    public static String resolve(String contextPath, String returnUrl) {
        String base = contextPath == null ? "" : contextPath;
        if (returnUrl == null  || returnUrl.isBlank()) {
            return base + DEFAULT_PATH;
        }

        String candidate = returnUrl.trim();
        if (!candidate.startsWith("/")
                || candidate.startsWith("//")
                || candidate.contains("\\")
                || candidate.contains("\n")) {
            return base + DEFAULT_PATH;
        }

        return base + candidate;
    }
}
