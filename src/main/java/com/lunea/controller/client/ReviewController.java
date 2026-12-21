package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.ReviewFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.ForbiddenException;
import com.lunea.service.ReviewService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.SessionUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/account/reviews")
public class ReviewController extends BaseController {
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = requireCustomer(req, resp);
        if (user == null) {
            return;
        }
        ReviewFormDTO form = ReviewFormDTO.from(req);
        ValidationUtil.check(form);
        reviewService.create(user.getId(), form);
        FlashUtil.success(req, "Cảm ơn bạn đã gửi đánh giá sản phẩm");
        resp.sendRedirect(resolveTarget(req));
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        String returnUrl = ParamsUtil.trimmed(req, "returnUrl");
        return returnUrl.isEmpty() ? "/home" : returnUrl;
    }

    private String resolveTarget(HttpServletRequest req) {
        return SafeRedirect.resolve(req, fallbackPath(req));
    }

    private SessionUserDTO requireCustomer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = SessionUtil.currentUser(req);
        if (user == null) {
            String back = URLEncoder.encode(fallbackPath(req), StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/auth/login?returnUrl=" + back);
            return null;
        }
        if (!user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user;
    }
}
