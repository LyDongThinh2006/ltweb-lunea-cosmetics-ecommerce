package com.lunea.controller.client;

import com.lunea.controller.BaseController;
import com.lunea.exception.ForbiddenException;
import com.lunea.service.OrderService;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet({"/account/orders", "/account/orders/*"})
public final class OrderController extends BaseController {
    private final OrderService service = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var user = currentUser(request);
        if (user == null || !user.isCustomer()) {
            throw new ForbiddenException();
        }
        String path = request.getPathInfo();
        if (path == null) {
            request.setAttribute("orders", service.listCustomerOrders(user.getId()));
            render(request, response, "client/order-list");
        } else if ("/detail".equals(path)) {
            long orderId = ParamsUtil.requiredLong(request, "id");
            request.setAttribute("detail", service.customerOrder(user.getId(), orderId));
            render(request, response, "client/order-detail");
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
