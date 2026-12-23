package com.lunea.controller.auth;

import com.lunea.controller.BaseController;
import com.lunea.dto.LoginFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.BusinessException;
import com.lunea.filter.Permissions;
import com.lunea.service.AuthService;
import com.lunea.service.CartService;
import com.lunea.util.CheckoutTokens;
import com.lunea.util.CsrfUtil;
import com.lunea.util.FlashUtil;
import com.lunea.util.GuestCartUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.SessionUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/auth/login")
public class LoginController extends BaseController {
    private static final Logger LOG = LoggerFactory.getLogger(LoginController.class);
    private final AuthService authService = new AuthService();
    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        SessionUserDTO user = currentUser(request);
        if (user != null) {
            response.sendRedirect(request.getContextPath() + defaultLandingPath(user));
            return;
        }
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        LoginFormDTO form = LoginFormDTO.from(request);
        ValidationUtil.check(form);

        HttpSession session = request.getSession();
        SessionUserDTO user;
        try {
            user = authService.authenticate(form.getEmail(), form.getPassword());
        } catch (BusinessException failure) {
            rememberRetryReturnUrl(request, form.getReturnUrl());
            throw failure;
        }
        var guestCart = GuestCartUtil.getOrCreate(session);
        synchronized (guestCart) {
            if (currentUser(request) == null) {
                if (user.isCustomer()) {
                    try {
                        cartService.merge(user.getId(), guestCart);
                    } catch (RuntimeException failure) {
                        LOG.warn("Không thể gộp giỏ khi đăng nhập", failure);
                        rememberRetryReturnUrl(request, form.getReturnUrl());
                        throw new BusinessException("Chưa thể gộp giỏ hàng. Giỏ tạm vẫn được giữ, vui lòng thử lại.",
                                failure);
                    }
                }
                request.changeSessionId();
                CheckoutTokens.clear(session);
                session.setAttribute(SessionUtil.CSRF_ATTR, CsrfUtil.newToken());
                session.setAttribute(SessionUtil.USER_ATTR, user);
                FlashUtil.success(request, "Đăng nhập thành công");
            }
        }

        SessionUserDTO activeUser = currentUser(request);
        String target = resolvePostLoginPath(activeUser != null ? activeUser : user, form.getReturnUrl());
        response.sendRedirect(SafeRedirect.resolve(request, target));
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String rawReturnUrl = request.getParameter("returnUrl");
        request.setAttribute("returnUrl",
            rawReturnUrl == null || rawReturnUrl.isBlank() ? "" : SafeRedirect.resolve("", rawReturnUrl));
        render(request, response, "auth/login");
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        if (req.getAttribute("retryReturnUrl") instanceof String returnUrl && !"/home".equals(returnUrl)) {
            return "/auth/login?returnUrl=" + URLEncoder.encode(returnUrl, StandardCharsets.UTF_8);
        }
        return "/auth/login";
    }

    static String resolvePostLoginPath(SessionUserDTO user, String rawReturnUrl) {
        String defaultPath = defaultLandingPath(user);
        if (rawReturnUrl == null || rawReturnUrl.isBlank()) {
            return defaultPath;
        }
        String resolved = SafeRedirect.resolve("", rawReturnUrl);
        String path = extractPath(resolved);
        if ("/home".equals(path) || "/auth".equals(path) || path.startsWith("/auth/")) {
            return defaultPath;
        }
        if (isProtectedPath(path) && !Permissions.allows(user.isCustomer(), user.getRole(), path)) {
            return defaultPath;
        }
        return resolved;
    }

    private static void rememberRetryReturnUrl(HttpServletRequest request, String rawReturnUrl) {
        if (rawReturnUrl != null && !rawReturnUrl.isBlank()) {
            request.setAttribute("retryReturnUrl", SafeRedirect.resolve("", rawReturnUrl));
        }
    }

    private static String defaultLandingPath(SessionUserDTO user) {
        return user.isCustomer() ? "/home" : "/admin/dashboard";
    }

    private static String extractPath(String relativeUrl) {
        int queryIndex = relativeUrl.indexOf('?');
        return queryIndex >= 0 ? relativeUrl.substring(0, queryIndex) : relativeUrl;
    }

    private static boolean isProtectedPath(String path) {
        return "/account".equals(path) || path.startsWith("/account/")
            || "/admin".equals(path) || path.startsWith("/admin/");
    }
}
