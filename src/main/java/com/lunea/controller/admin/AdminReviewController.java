package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.entity.RoleEntity;
import com.lunea.service.ReviewService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@WebServlet({"/admin/reviews", "/admin/reviews/*"})
public class AdminReviewController extends BaseController {
    private static final String BASE_PATH = "/admin/reviews";

    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        requireEmployeeRole(req, RoleEntity.ADMIN, RoleEntity.SALES);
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
        requireEmployeeRole(req, RoleEntity.ADMIN, RoleEntity.SALES);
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
}
