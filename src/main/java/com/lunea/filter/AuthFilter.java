package com.lunea.filter;

import com.lunea.dto.SessionUserDTO;
import com.lunea.service.AuthService;
import com.lunea.util.SafeRedirect;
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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class AuthFilter implements Filter {
    private final AuthService authService;

    public AuthFilter() {
        this(new AuthService());
    }

    AuthFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpResponse.setHeader("Cache-Control", "no-store");

        SessionUserDTO user = reloadUser(httpRequest);
        String path = httpRequest.getServletPath() + Objects.toString(httpRequest.getPathInfo(), "");
        if (user == null) {
            requireLogin(httpRequest, httpResponse, path);
        } else if (!Permissions.allows(user.isCustomer(), user.getRole(), path)) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
        } else {
            chain.doFilter(httpRequest, httpResponse);
        }
    }

    private SessionUserDTO reloadUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;

        SessionUserDTO user;
        try {
            user = (SessionUserDTO) session.getAttribute(SessionUtil.USER_ATTR);
        } catch (IllegalStateException invalidatedSession) {
            return null;
        }
        if (user == null) return null;

        SessionUserDTO refreshedUser = authService.reload(user.getId()).orElse(null);
        try {
            if (refreshedUser == null) {
                session.invalidate();
            } else {
                session.setAttribute(SessionUtil.USER_ATTR, refreshedUser);
            }
        } catch (IllegalStateException invalidatedSession) {
            return null;
        }
        return refreshedUser;
    }

    private void requireLogin(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String destination = "/home";
        if ("GET".equals(request.getMethod())) {
            String query = request.getQueryString();
            destination = SafeRedirect.resolve("", query == null ? path : path + "?" + query);
        }
        response.sendRedirect(request.getContextPath() + "/auth/login?returnUrl="
                + URLEncoder.encode(destination, StandardCharsets.UTF_8));
    }
}
