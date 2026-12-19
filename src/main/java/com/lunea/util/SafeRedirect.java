package com.lunea.util;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;

public final class SafeRedirect {
    private static final String DEFAULT_PATH = "/home";

    private SafeRedirect() { }

    /** Nhận đường dẫn tương đối với context, có thể kèm query string. */
    public static String resolve(HttpServletRequest request, String destination) {
        return resolve(request.getContextPath(), destination);
    }

    public static String resolve(String contextPath, String destination) {
        String base = contextPath == null ? "" : contextPath;
        if (destination == null || !destination.startsWith("/") || destination.startsWith("//")) {
            return base + DEFAULT_PATH;
        }

        try {
            URI uri = new URI(destination);
            String path = uri.getPath();
            if (path == null || path.startsWith("//") || path.indexOf('%') >= 0 || path.indexOf(';') >= 0
                    || uri.getRawFragment() != null || unsafeCharacters(path) || unsafeCharacters(uri.getQuery())) {
                return base + DEFAULT_PATH;
            }
            for (String segment : path.split("/")) {
                if (segment.equals(".") || segment.equals("..")) {
                    return base + DEFAULT_PATH;
                }
            }
            return base + uri.toASCIIString();
        } catch (URISyntaxException failure) {
            return base + DEFAULT_PATH;
        }
    }

    private static boolean unsafeCharacters(String value) {
        return value != null && value.chars().anyMatch(ch -> ch == '\\' || Character.isISOControl(ch));
    }
}
