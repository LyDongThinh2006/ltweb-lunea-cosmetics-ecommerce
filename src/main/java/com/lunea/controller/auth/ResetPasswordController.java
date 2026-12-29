package com.lunea.controller.auth;

import com.lunea.controller.BaseController;
import com.lunea.dto.ResetPasswordFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.entity.UserEntity;
import com.lunea.service.PasswordResetService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/auth/reset-password")
public class ResetPasswordController extends BaseController {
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

        ResetPasswordFormDTO form = ResetPasswordFormDTO.from(request);
        if (!form.email().isEmpty()) {
            request.getSession().setAttribute(
                ForgotPasswordController.RESET_EMAIL_ATTR,
                UserEntity.normalizeEmail(form.email())
            );
        }
        ValidationUtil.check(form);

        passwordResetService.resetPassword(form);
        // Xóa email đặt lại mật khẩu lưu tạm trong session sau khi đổi thành công
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(ForgotPasswordController.RESET_EMAIL_ATTR);
        }

        FlashUtil.success(request, "Đặt lại mật khẩu thành công. Vui lòng đăng nhập bằng mật khẩu mới.");
        response.sendRedirect(request.getContextPath() + "/auth/login");
    }

    private static String landingPath(SessionUserDTO user) {
        return user.isCustomer() ? "/home" : "/admin/dashboard";
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String email = ParamsUtil.trimmed(request, "email");
        if (email.isEmpty()) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object saved = session.getAttribute(ForgotPasswordController.RESET_EMAIL_ATTR);
                if (saved instanceof String value) {
                    email = value;
                }
            }
        }
        request.setAttribute("resetEmail", email);
        render(request, response, "auth/reset-password");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/auth/reset-password";
    }
}
