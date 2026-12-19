package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.AdminOrderRowDTO;
import com.lunea.dto.CompleteCodFormDTO;
import com.lunea.dto.OrderStatusFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.entity.RoleEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.service.OrderService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@WebServlet({"/admin/orders", "/admin/orders/*"})
public final class AdminOrderController extends BaseController {
    private static final int PAGE_SIZE = 20;

    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        requireSalesUser(request);
        switch (Objects.toString(request.getPathInfo(), "")) {
            case "", "/" -> showList(request, response);
            case "/detail" -> showDetail(request, response, ParamsUtil.requiredLong(request, "id"));
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUserDTO user = requireSalesUser(request);
        String message;
        switch (Objects.toString(request.getPathInfo(), "")) {
            case "/update" -> {
                OrderStatusFormDTO form = OrderStatusFormDTO.from(request);
                ValidationUtil.check(form);
                rememberOrder(request, form.getOrderId());
                orderService.advancePreparation(user.getId(), form.getOrderId(), form.getNextStatus());
                message = "Đã cập nhật trạng thái đơn hàng";
            }
            case "/complete" -> {
                CompleteCodFormDTO form = CompleteCodFormDTO.from(request);
                request.setAttribute("codForm", form);
                ValidationUtil.check(form);
                rememberOrder(request, form.getOrderId());
                orderService.completeCod(user.getId(), form.getOrderId(), form.receivedAmountValue());
                message = "Đã hoàn tất đơn và xác nhận thu tiền COD";
            }
            case "/cancel" -> {
                long orderId = ParamsUtil.requiredLong(request, "orderId");
                if (orderId <= 0) {
                    throw new ValidationException(Map.of("orderId", "Mã đơn hàng không hợp lệ"));
                }
                rememberOrder(request, orderId);
                orderService.cancelByStaff(user.getId(), orderId);
                message = "Đã hủy đơn hàng";
            }
            case "/complete-bank-transfer" -> {
                long orderId = ParamsUtil.requiredLong(request, "orderId");
                rememberOrder(request, orderId);
                orderService.completePaidBankOrder(user.getId(), orderId);
                message = "Đã hoàn tất đơn hàng";
            }
            default -> {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }
        FlashUtil.success(request, message);
        response.sendRedirect(request.getContextPath() + fallbackPath(request));
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getAttribute("codForm") instanceof CompleteCodFormDTO form
                && form.getOrderId() != null && form.getOrderId() > 0) {
            try {
                showDetail(request, response, form.getOrderId());
            } catch (NotFoundException failure) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } else {
            super.showForm(request, response);
        }
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return Objects.toString(request.getAttribute("orderDetailPath"), "/admin/orders");
    }

    private void rememberOrder(HttpServletRequest request, long orderId) {
        request.setAttribute("orderDetailPath", "/admin/orders/detail?id=" + orderId);
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response, long orderId)
            throws ServletException, IOException {
        request.setAttribute("orderView", orderService.adminOrder(orderId));
        render(request, response, "admin/order-detail");
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EOrderStatus status = ParamsUtil.enumOrNull(request, "status", EOrderStatus.class);
        int page = Objects.requireNonNullElse(ParamsUtil.intOrNull(request, "page"), 1);
        if (page <= 0 || page > Integer.MAX_VALUE / PAGE_SIZE) {
            throw new ValidationException(Map.of("page", "Số trang không hợp lệ"));
        }
        List<AdminOrderRowDTO> rows = orderService.listAdminOrders(status, (page - 1) * PAGE_SIZE, PAGE_SIZE + 1);
        request.setAttribute("orders", rows.subList(0, Math.min(rows.size(), PAGE_SIZE)));
        request.setAttribute("hasNext", rows.size() > PAGE_SIZE);
        request.setAttribute("pageNumber", page);
        request.setAttribute("statuses", EOrderStatus.values());
        request.setAttribute("selectedStatus", status);
        render(request, response, "admin/order-list");
    }

    private SessionUserDTO requireSalesUser(HttpServletRequest request) {
        SessionUserDTO user = currentUser(request);
        if (user == null || user.isCustomer()
                || (!RoleEntity.SALES.equals(user.getRole()) && !RoleEntity.ADMIN.equals(user.getRole()))) {
            throw new ForbiddenException();
        }
        return user;
    }
}
