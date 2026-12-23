package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.dto.ReviewFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.ValidationException;
import com.lunea.service.ReviewService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/account/reviews")
public class ReviewController extends BaseController {
    private static final List<String> ERROR_FIELD_PRIORITY = List.of("rating", "comment", "productId");

    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUserDTO user = requireCustomer(req);
        try {
            ReviewFormDTO form = ReviewFormDTO.from(req);
            ValidationUtil.check(form);
            reviewService.create(user.getId(), form);
            FlashUtil.success(req, "Cảm ơn bạn đã gửi đánh giá sản phẩm");
        } catch (ValidationException failure) {
            FlashUtil.error(req, firstValidationMessage(failure.getErrors()));
        }
        resp.sendRedirect(resolveTarget(req));
    }

    private String firstValidationMessage(Map<String, String> errors) {
        for (String field : ERROR_FIELD_PRIORITY) {
            String message = errors.get(field);
            if (message != null && !message.isBlank()) {
                return message;
            }
        }
        return errors.values().stream()
            .filter(message -> message != null && !message.isBlank())
            .findFirst()
            .orElse("Dữ liệu đánh giá không hợp lệ");
    }

    @Override
    protected String fallbackPath(HttpServletRequest req) {
        String returnUrl = ParamsUtil.trimmed(req, "returnUrl");
        return returnUrl.isEmpty() ? "/home" : returnUrl;
    }

    private String resolveTarget(HttpServletRequest req) {
        return SafeRedirect.resolve(req, fallbackPath(req));
    }
}
