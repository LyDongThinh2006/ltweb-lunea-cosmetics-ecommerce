package com.lunea.controller.auth;

import com.lunea.controller.BaseController;
import com.lunea.dto.ForgotPasswordFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.entity.UserEntity;
import com.lunea.service.PasswordResetService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/auth/forgot-password")
public class ForgotPasswordController extends BaseController {
    static final String RESET_EMAIL_ATTR = "passwordResetEmail";

    private final PasswordResetService passwordResetService = new PasswordResetService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        SessionUserDTO user = currentUser(request);
        if (user != null) {
            response.sendRedirect(request.getContextPath() + landingPath(user));
            return;
        }
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        SessionUserDTO user = currentUser(request);
        if (user != null) {
            response.sendRedirect(request.getContextPath() + landingPath(user));
            return;
        }

        ForgotPasswordFormDTO form = ForgotPasswordFormDTO.from(request);
        ValidationUtil.check(form);

        String normalizedEmail = UserEntity.normalizeEmail(form.email());
        request.getSession().setAttribute(RESET_EMAIL_ATTR, normalizedEmail);

        passwordResetService.requestOtp(normalizedEmail);

        FlashUtil.success(
            request,
            "Nếu email tồn tại và đang hoạt động, mã OTP 6 số đã được gửi tới hộp thư của bạn."
        );
        response.sendRedirect(request.getContextPath() + "/auth/reset-password");
    }

    private static String landingPath(SessionUserDTO user) {
        return user.isCustomer() ? "/home" : "/admin/dashboard";
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        render(request, response, "auth/forgot-password");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        if ("resend".equals(request.getParameter("source"))) {
            return "/auth/reset-password";
        }
        return "/auth/forgot-password";
    }
}
