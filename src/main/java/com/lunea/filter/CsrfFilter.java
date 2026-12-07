package com.lunea.filter;

import com.lunea.util.CsrfUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

public final class CsrfFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        if ("POST".equals(req.getMethod())) {
            HttpSession session = req.getSession(false);
            String expected = session == null ? null : (String) session.getAttribute("csrfToken");
            if (!CsrfUtil.matches(expected, req.getParameter("_csrf"))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } else if ("GET".equals(req.getMethod()) && !req.getServletPath().startsWith("/assets/")) {
            CsrfUtil.ensureToken(req.getSession());
        }
        chain.doFilter(request, response);
    }
}
