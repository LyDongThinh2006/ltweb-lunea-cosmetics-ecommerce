package com.lunea.controller.client;

import com.lunea.config.BankTransferConfig;
import com.lunea.controller.BaseController;
import com.lunea.dto.CheckoutFormDTO;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.ValidationException;
import com.lunea.service.CheckoutService;
import com.lunea.util.CheckoutTokens;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/account/checkout")
public final class CheckoutController extends BaseController {
    private final CheckoutService service = new CheckoutService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long customerId = customerId(request);
        request.setAttribute("checkoutToken", CheckoutTokens.issue(request.getSession(), customerId));
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long customerId = customerId(request);
        String token = ParamsUtil.trimmed(request, "checkoutToken");
        CheckoutTokens.verify(request.getSession(false), customerId, token);
        request.setAttribute("checkoutToken", token);

        String action = request.getParameter("action");
        if ("preview".equals(action) || "applyCoupon".equals(action) || "removeCoupon".equals(action)) {
            showForm(request, response);
            return;
        }

        CheckoutFormDTO form = CheckoutFormDTO.from(request);
        ValidationUtil.check(form);

        long orderId;
        try {
            orderId = service.placeOrder(customerId, form);
        } catch (BusinessException failure) {
            response.setStatus(422);
            request.setAttribute("checkoutError", failure.getMessage());
            showForm(request, response);
            return;
        }
        FlashUtil.success(request, "Đã tiếp nhận đơn hàng.");
        response.sendRedirect(request.getContextPath() + "/account/orders/detail?id=" + orderId);
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String couponCode = "removeCoupon".equals(action) ? null : CheckoutFormDTO.couponCodeFrom(request);
        boolean validCode = couponCode != null && couponCode.matches(CheckoutFormDTO.COUPON_CODE_PATTERN);
        var checkout = service.preview(customerId(request), selectedId(request, "addressId"),
                selectedId(request, "shippingMethodId"), validCode ? couponCode : null);
        if (couponCode != null || "applyCoupon".equals(action)) {
            String couponError = null;
            if (couponCode == null) {
                couponError = "Vui lòng nhập mã giảm giá.";
            } else if (!validCode) {
                couponError = "Mã giảm giá phải có 4–30 chữ cái hoặc chữ số";
            } else if (checkout.getAppliedCouponCode() == null) {
                couponError = "Mã giảm giá không hợp lệ hoặc hết lượt";
            }
            if (couponError != null) {
                request.setAttribute("couponError", couponError);
                response.setStatus(422);
            }
        }
        request.setAttribute("couponCode", couponCode);
        request.setAttribute("bankTransferEnabled", BankTransferConfig.configuredAccount().isPresent());
        request.setAttribute("checkout", checkout);
        response.setHeader("Cache-Control", "no-store");
        render(request, response, "client/checkout");
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return "/account/checkout";
    }

    private Long selectedId(HttpServletRequest request, String name) {
        try {
            return ParamsUtil.longOrNull(request, name);
        } catch (ValidationException failure) {
            return null;
        }
    }

    private long customerId(HttpServletRequest request) {
        var user = currentUser(request);
        if (user == null || !user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user.getId();
    }
}
