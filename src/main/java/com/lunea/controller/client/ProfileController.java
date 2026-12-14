package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.PasswordFormDTO;
import com.lunea.dto.ProfileFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.ForbiddenException;
import com.lunea.service.AccountService;
import com.lunea.util.CsrfUtil;
import com.lunea.util.FlashUtil;
import com.lunea.util.SessionUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet({"/account/profile", "/account/password"})
public class ProfileController extends BaseController {
    private static final String PATH_PROFILE = "/account/profile";
    private static final String PATH_PASSWORD = "/account/password";

    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (requireCustomer(req, resp) == null) {
            return;
        }
        showForm(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = requireCustomer(req, resp);
        if (user == null) {
            return;
        }
        if (PATH_PASSWORD.equals(req.getServletPath())) {
            handleChangePassword(req, resp, user.getId());
        } else {
            handleUpdateProfile(req, resp, user.getId());
        }
    }

    @Override
    protected void showForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = SessionUtil.currentUser(req);
        if (PATH_PASSWORD.equals(req.getServletPath())) {
            req.setAttribute("activeTab", "password");
            render(req, resp, "client/password");
            return;
        }
        req.setAttribute("activeTab", "profile");
        req.setAttribute("profile", accountService.getProfile(user.getId()));
        req.setAttribute("skinTypes", accountService.listSkinTypes());
        render(req, resp, "client/profile");
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        return PATH_PASSWORD.equals(req.getServletPath()) ? PATH_PASSWORD : PATH_PROFILE;
    }

    private void handleUpdateProfile(HttpServletRequest req, HttpServletResponse resp, Long customerId)
        throws IOException {
        ProfileFormDTO form = ProfileFormDTO.from(req);
        ValidationUtil.check(form);

        SessionUserDTO updated = accountService.updateProfile(customerId, form);
        req.getSession().setAttribute(SessionUtil.USER_ATTR, updated);
        FlashUtil.success(req, "Cập nhật hồ sơ thành công");
        resp.sendRedirect(req.getContextPath() + PATH_PROFILE);
    }

    private void handleChangePassword(HttpServletRequest req, HttpServletResponse resp, Long customerId)
        throws IOException {
        PasswordFormDTO form = PasswordFormDTO.from(req);
        ValidationUtil.check(form);

        accountService.changePassword(customerId, form);
        req.changeSessionId();
        req.getSession().setAttribute(SessionUtil.CSRF_ATTR, CsrfUtil.newToken());
        FlashUtil.success(req, "Đổi mật khẩu thành công");
        resp.sendRedirect(req.getContextPath() + PATH_PASSWORD);
    }

    private SessionUserDTO requireCustomer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = SessionUtil.currentUser(req);
        if (user == null) {
            String back = URLEncoder.encode(req.getServletPath(), StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/auth/login?returnUrl=" + back);
            return null;
        }
        if (!user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user;
    }
}
