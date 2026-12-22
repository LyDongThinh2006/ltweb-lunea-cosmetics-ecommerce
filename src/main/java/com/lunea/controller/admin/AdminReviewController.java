package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.SessionUserDTO;
import com.lunea.entity.RoleEntity;
import com.lunea.exception.ForbiddenException;
import com.lunea.service.AuthService;
import com.lunea.service.ReviewService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@WebServlet({"/admin/reviews", "/admin/reviews/*"})
public class AdminReviewController extends BaseController {
    private static final String BASE_PATH = "/admin/reviews";

    private final AuthService authService = new AuthService();
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (requireSalesOrAdmin(req, resp) == null) {
            return;
        }
        String action = Objects.toString(req.getPathInfo(), "");
        if (!action.isEmpty() && !"/".equals(action)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("activeAdminTab", "reviews");
        req.setAttribute("reviews", reviewService.listForAdmin());
        render(req, resp, "admin/review-list");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (requireSalesOrAdmin(req, resp) == null) {
            return;
        }
        String action = Objects.toString(req.getPathInfo(), "");
        switch (action) {
            case "/hide" -> toggleHidden(req, resp, true, "Đã ẩn đánh giá sản phẩm");
            case "/show" -> toggleHidden(req, resp, false, "Đã hiển thị lại đánh giá sản phẩm");
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        return BASE_PATH;
    }

    private void toggleHidden(HttpServletRequest req, HttpServletResponse resp,
                              boolean hidden, String successMessage) throws IOException {
        Long id = ParamsUtil.requiredLong(req, "id");
        reviewService.setHidden(id, hidden);
        FlashUtil.success(req, successMessage);
        resp.sendRedirect(req.getContextPath() + BASE_PATH);
    }

    private SessionUserDTO requireSalesOrAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        SessionUserDTO user = session == null ? null : (SessionUserDTO) session.getAttribute(SessionUtil.USER_ATTR);
        if (user != null) {
            user = authService.reload(user.getId()).orElse(null);
            if (user == null) {
                session.invalidate();
            } else {
                session.setAttribute(SessionUtil.USER_ATTR, user);
            }
        }
        if (user == null) {
            String back = URLEncoder.encode(BASE_PATH, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/auth/login?returnUrl=" + back);
            return null;
        }
        boolean allowed = !user.isCustomer()
            && (RoleEntity.ADMIN.equals(user.getRole()) || RoleEntity.SALES.equals(user.getRole()));
        if (!allowed) {
            throw new ForbiddenException();
        }
        resp.setHeader("Cache-Control", "no-store");
        return user;
    }
}
