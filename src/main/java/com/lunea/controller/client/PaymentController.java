package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.ValidationException;
import com.lunea.service.OrderService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;

@WebServlet("/account/payments/retry")
public final class PaymentController extends BaseController {
    private final OrderService orderService = new OrderService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var customer = currentUser(request);
        if (customer == null || !customer.isCustomer()) throw new ForbiddenException();

        long orderId = ParamsUtil.requiredLong(request, "orderId");
        if (orderId <= 0) throw new ValidationException(Map.of("orderId", "Mã đơn hàng không hợp lệ"));

        String detailPath = "/account/orders/detail?id=" + orderId;
        request.setAttribute("orderDetailPath", detailPath);
        orderService.retryBankTransfer(customer.getId(), orderId);
        FlashUtil.success(request, "Đã tạo lần chuyển khoản mới");
        response.sendRedirect(request.getContextPath() + detailPath);
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return Objects.toString(request.getAttribute("orderDetailPath"), "/account/orders");
    }
}
