package com.lunea.filter;

import com.lunea.util.CsrfUtil;
import com.lunea.util.SessionUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;

public final class CsrfFilter implements Filter {
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String method = req.getMethod();
        if (!SAFE_METHODS.contains(method)) {
            String expected = sessionToken(req.getSession(false));
            String supplied = req.getHeader("X-CSRF-Token");
            if (supplied == null) {
                String contentType = req.getContentType();
                if (contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("multipart/form-data")) {
                    try {
                        req.getParts();
                    } catch (IllegalStateException failure) {
                        resp.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
                        return;
                    } catch (ServletException failure) {
                        resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                        return;
                    }
                }
                supplied = req.getParameter("_csrf");
            }
            if (!CsrfUtil.matches(expected, supplied)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } else if ("GET".equals(method)) {
            String path = req.getServletPath();
            if (!path.startsWith("/assets/") && !path.startsWith("/media/") && !"/media".equals(path)
                    && !"/payments/vnpay/ipn".equals(path)) {
                CsrfUtil.ensureToken(req.getSession());
            }
        }
        chain.doFilter(req, resp);
    }

    private String sessionToken(HttpSession session) {
        if (session == null) return null;
        try {
            return (String) session.getAttribute(SessionUtil.CSRF_ATTR);
        } catch (IllegalStateException invalidatedSession) {
            return null;
        }
    }
}
