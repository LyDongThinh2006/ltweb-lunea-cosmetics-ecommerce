package com.lunea.util;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;

public final class SafeRedirect {
    private SafeRedirect() { }

    /** Nhận đường dẫn tương đối với context, có thể kèm query string. */
    public static String resolve(HttpServletRequest request, String destination) {
        String contextPath = request.getContextPath();
        if (destination == null || !destination.startsWith("/") || destination.startsWith("//")) {
            return contextPath + "/home";
        }

        try {
            URI uri = new URI(destination);
            String path = uri.getPath();
            if (path.startsWith("//") || path.indexOf('%') >= 0 || path.indexOf(';') >= 0
                    || uri.getRawFragment() != null || unsafeCharacters(path) || unsafeCharacters(uri.getQuery())) {
                return contextPath + "/home";
            }
            for (String segment : path.split("/")) {
                if (segment.equals(".") || segment.equals("..")) {
                    return contextPath + "/home";
                }
            }
            return contextPath + uri.toASCIIString();
        } catch (URISyntaxException failure) {
            return contextPath + "/home";
        }
    }

    private static boolean unsafeCharacters(String value) {
        return value != null && value.chars().anyMatch(ch -> ch == '\\' || Character.isISOControl(ch));
    }
}
