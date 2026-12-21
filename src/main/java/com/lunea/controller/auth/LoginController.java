package com.lunea.controller.auth;

import com.lunea.controller.BaseController;
import com.lunea.dto.LoginFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.service.AuthService;
import com.lunea.util.CsrfUtil;
import com.lunea.util.FlashUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.SessionUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/auth/login")
public class LoginController extends BaseController {
    private final AuthService authService= new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        if (SessionUtil.currentUser(request) != null) {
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

        SessionUserDTO user = authService.authenticate(form.email(), form.password());
        request.getSession();
        request.changeSessionId();
        HttpSession session = request.getSession();
        SessionUtil.clearCheckoutTokens(session);
        session.setAttribute(SessionUtil.USER_ATTR, user);
        session.setAttribute(SessionUtil.CSRF_ATTR, CsrfUtil.newToken());

        session.removeAttribute("guestCart");

        FlashUtil.success(request, "Đăng nhập thành công");
        response.sendRedirect(SafeRedirect.resolve(request, form.returnUrl()));
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        render(request, response, "auth/login");
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        return "/auth/login";
    }
}
