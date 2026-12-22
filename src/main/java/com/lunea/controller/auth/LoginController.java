package com.lunea.controller.auth;

import com.lunea.controller.BaseController;
import com.lunea.dto.LoginFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.BusinessException;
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
        if (currentUser(request) != null) {
            response.sendRedirect(request.getContextPath() + "/home");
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
            request.setAttribute("retryReturnUrl", SafeRedirect.resolve("", form.getReturnUrl()));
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

        response.sendRedirect(SafeRedirect.resolve(request, form.getReturnUrl()));
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        request.setAttribute("returnUrl", SafeRedirect.resolve("", request.getParameter("returnUrl")));
        render(request, response, "auth/login");
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        if (req.getAttribute("retryReturnUrl") instanceof String returnUrl && !"/home".equals(returnUrl)) {
            return "/auth/login?returnUrl=" + URLEncoder.encode(returnUrl, StandardCharsets.UTF_8);
        }
        return "/auth/login";
    }
}
