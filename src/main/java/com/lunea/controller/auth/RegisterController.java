package com.lunea.controller.auth;

import com.lunea.controller.BaseController;
import com.lunea.dto.RegisterFormDTO;
import com.lunea.service.AuthService;
import com.lunea.util.FlashUtil;
import com.lunea.util.SessionUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
@WebServlet("/auth/register")
public class RegisterController extends BaseController {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (SessionUtil.currentUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        showForm(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        RegisterFormDTO form = RegisterFormDTO.from(request);
        ValidationUtil.check(form);

        authService.register(form);
        FlashUtil.success(request, "Đăng ký thành công, vui lòng đăng nhập");
        response.sendRedirect(request.getContextPath() + "/auth/login");
    }

    @Override
    protected void showForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        render(req, resp, "auth/register");
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        return "/auth/register";
    }
}
