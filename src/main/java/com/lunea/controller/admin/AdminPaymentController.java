package com.lunea.controller.admin;

import com.lunea.controller.BaseController;
import com.lunea.dto.AdminPaymentDTO;
import com.lunea.dto.ConfirmBankTransferFormDTO;
import com.lunea.dto.ConfirmRefundFormDTO;
import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.filter.Permissions;
import com.lunea.service.OrderService;
import com.lunea.service.PaymentService;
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

@WebServlet({"/admin/payments", "/admin/payments/*"})
public final class AdminPaymentController extends BaseController {
    private static final int PAGE_SIZE = 20;
    private final PaymentService paymentService = new PaymentService();
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        requireSalesUser(request);
        switch (Objects.toString(request.getPathInfo(), "")) {
            case "", "/" -> showList(request, response);
            case "/confirm" -> showConfirmation(request, response, ParamsUtil.requiredLong(request, "orderId"),
                    ParamsUtil.requiredLong(request, "paymentId"));
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUserDTO user = requireSalesUser(request);
        String message;
        switch (Objects.toString(request.getPathInfo(), "")) {
            case "/confirm" -> {
                ConfirmBankTransferFormDTO form = ConfirmBankTransferFormDTO.from(request);
                request.setAttribute("transferForm", form);
                rememberConfirmation(request, form.getOrderId(), form.getPaymentId());
                ValidationUtil.check(form);
                orderService.confirmBankTransfer(user.getId(), form);
                message = "Đã xác nhận nhận tiền chuyển khoản";
            }
            case "/fail" -> {
                long orderId = ParamsUtil.requiredLong(request, "orderId");
                long paymentId = ParamsUtil.requiredLong(request, "paymentId");
                if (orderId <= 0 || paymentId <= 0) {
                    throw new ValidationException(Map.of("paymentId", "Đơn hàng hoặc lần thanh toán không hợp lệ"));
                }
                rememberConfirmation(request, orderId, paymentId);
                orderService.failBankTransfer(user.getId(), orderId, paymentId);
                message = "Đã đánh dấu lần chuyển khoản thất bại";
            }
            case "/refund" -> {
                ConfirmRefundFormDTO form = ConfirmRefundFormDTO.from(request);
                request.setAttribute("refundForm", form);
                rememberConfirmation(request, form.getOrderId(), form.getPaymentId());
                ValidationUtil.check(form);
                orderService.confirmRefund(user.getId(), form);
                message = "Đã xác nhận hoàn tiền";
            }
            default -> {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }
        FlashUtil.success(request, message);
        response.sendRedirect(request.getContextPath() + "/admin/payments");
    }

    private void rememberConfirmation(HttpServletRequest request, Long orderId, Long paymentId) {
        if (orderId == null || orderId <= 0 || paymentId == null || paymentId <= 0) return;
        request.setAttribute("confirmationOrderId", orderId);
        request.setAttribute("confirmationPaymentId", paymentId);
        request.setAttribute("confirmationPath", "/admin/payments/confirm?orderId=" + orderId
                + "&paymentId=" + paymentId);
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getAttribute("confirmationOrderId") instanceof Long orderId
                && request.getAttribute("confirmationPaymentId") instanceof Long paymentId) {
            try {
                showConfirmation(request, response, orderId, paymentId);
            } catch (NotFoundException failure) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } else {
            super.showForm(request, response);
        }
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return Objects.toString(request.getAttribute("confirmationPath"), "/admin/payments");
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = Objects.requireNonNullElse(ParamsUtil.intOrNull(request, "page"), 1);
        if (page <= 0 || page > Integer.MAX_VALUE / PAGE_SIZE) {
            throw new ValidationException(Map.of("page", "Số trang không hợp lệ"));
        }
        List<AdminPaymentDTO> rows = paymentService.listAdminPayments((page - 1) * PAGE_SIZE, PAGE_SIZE + 1);
        request.setAttribute("payments", rows.subList(0, Math.min(rows.size(), PAGE_SIZE)));
        request.setAttribute("hasNext", rows.size() > PAGE_SIZE);
        request.setAttribute("pageNumber", page);
        render(request, response, "admin/payment-list");
    }

    private void showConfirmation(HttpServletRequest request, HttpServletResponse response, long orderId, long paymentId)
            throws ServletException, IOException {
        request.setAttribute("payment", paymentService.adminPayment(orderId, paymentId));
        render(request, response, "admin/payment-confirm");
    }

    private SessionUserDTO requireSalesUser(HttpServletRequest request) {
        SessionUserDTO user = currentUser(request);
        if (user == null || !Permissions.allows(user.isCustomer(), user.getRole(), "/admin/payments")) {
            throw new ForbiddenException();
        }
        return user;
    }
}
