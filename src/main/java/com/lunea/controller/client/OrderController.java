package com.lunea.controller.client;

import com.lunea.config.BankTransferConfig;
import com.lunea.controller.BaseController;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.ValidationException;
import com.lunea.service.OrderService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet({"/account/orders", "/account/orders/*"})
public final class OrderController extends BaseController {
    private final OrderService service = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUserDTO user = requireCustomer(request);
        String path = request.getPathInfo();
        if (path == null) {
            request.setAttribute("orders", service.listCustomerOrders(user.getId()));
            render(request, response, "client/order-list");
        } else if ("/detail".equals(path)) {
            long orderId = ParamsUtil.requiredLong(request, "id");
            var detail = service.customerOrder(user.getId(), orderId);
            request.setAttribute("detail", detail);
            if (detail.getPendingBankTransferAmount() != null) {
                request.setAttribute("bankTransferAccount", BankTransferConfig.configuredAccount().orElse(null));
            }
            render(request, response, "client/order-detail");
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUserDTO user = requireCustomer(request);
        if (!"/cancel".equals(request.getPathInfo())) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        long orderId = ParamsUtil.requiredLong(request, "id");
        if (orderId <= 0) {
            throw new ValidationException(Map.of("id", "Mã đơn hàng không hợp lệ"));
        }

        String detailPath = "/account/orders/detail?id=" + orderId;
        request.setAttribute("orderDetailPath", detailPath);
        service.cancelByCustomer(user.getId(), orderId);
        FlashUtil.success(request, "Đã hủy đơn hàng");
        response.sendRedirect(request.getContextPath() + detailPath);
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        String detailPath = (String) request.getAttribute("orderDetailPath");
        return detailPath == null ? "/account/orders" : detailPath;
    }

    private SessionUserDTO requireCustomer(HttpServletRequest request) {
        SessionUserDTO user = currentUser(request);
        if (user == null || !user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user;
    }
}
