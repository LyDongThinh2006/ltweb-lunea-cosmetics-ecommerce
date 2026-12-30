package com.lunea.controller.client;

import com.lunea.config.VnpayConfig;
import com.lunea.controller.BaseController;
import com.lunea.dto.SessionUserDTO;
import com.lunea.dto.VnpayCallbackResultDTO;
import com.lunea.dto.VnpayRedirectTargetDTO;
import com.lunea.exception.ValidationException;
import com.lunea.service.VnpayService;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.VnpayUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet({"/payments/vnpay/return", "/payments/vnpay/ipn", "/account/payments/vnpay/retry"})
public final class VnpayController extends BaseController {
    private static final Logger LOG = LoggerFactory.getLogger(VnpayController.class);

    private final VnpayService vnpayService = new VnpayService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setHeader("Cache-Control", "no-store");
        switch (request.getServletPath()) {
            case "/payments/vnpay/ipn" -> handleIpn(request, response);
            case "/payments/vnpay/return" -> handleReturn(request, response);
            default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!"/account/payments/vnpay/retry".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        SessionUserDTO customer = requireCustomer(request);
        long orderId = ParamsUtil.requiredLong(request, "orderId");
        if (orderId <= 0) {
            throw new ValidationException(Map.of("orderId", "Mã đơn hàng không hợp lệ"));
        }

        String detailPath = "/account/orders/detail?id=" + orderId;
        request.setAttribute("orderDetailPath", detailPath);
        VnpayConfig config = VnpayConfig.configured().orElseThrow(
                () -> new ValidationException(Map.of("orderId", "Thanh toán qua VNPAY hiện chưa khả dụng.")));
        VnpayRedirectTargetDTO target = vnpayService.prepareRetryPayment(customer.getId(), orderId);
        response.sendRedirect(vnpayService.buildPaymentUrl(config, target, request));
    }

    @Override
    protected String fallbackPath(HttpServletRequest request) {
        return Objects.toString(request.getAttribute("orderDetailPath"), "/account/orders");
    }

    private void handleIpn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json; charset=UTF-8");
        var config = VnpayConfig.configured();
        if (config.isEmpty()) {
            writeIpnJson(response, "99", "VNPAY is not configured");
            return;
        }
        try {
            VnpayCallbackResultDTO result = vnpayService.processCallback(
                    VnpayUtil.extractVnpParams(request), config.get());
            writeIpnJson(response, result.getRspCode(), result.getRspMessage());
        } catch (RuntimeException failure) {
            LOG.error("Lỗi xử lý VNPAY IPN", failure);
            writeIpnJson(response, "99", "Unknown error");
        }
    }

    private void handleReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SessionUserDTO user = currentUser(request);
        boolean loggedInCustomer = user != null && user.isCustomer();
        var config = VnpayConfig.configured();
        if (config.isEmpty()) {
            FlashUtil.error(request, "Thanh toán qua VNPAY hiện chưa được cấu hình.");
            response.sendRedirect(request.getContextPath() + (loggedInCustomer ? "/account/orders" : "/home"));
            return;
        }

        VnpayCallbackResultDTO result;
        try {
            result = vnpayService.processCallback(VnpayUtil.extractVnpParams(request), config.get());
        } catch (RuntimeException failure) {
            LOG.error("Lỗi xử lý VNPAY ReturnURL", failure);
            FlashUtil.error(request, "Không thể xác minh phản hồi từ VNPAY. Vui lòng kiểm tra lại trạng thái đơn hàng.");
            response.sendRedirect(request.getContextPath() + (loggedInCustomer ? "/account/orders" : "/home"));
            return;
        }

        if (result.isSucceeded()) {
            FlashUtil.success(request, result.getUserMessage());
        } else {
            FlashUtil.error(request, result.getUserMessage());
        }

        if (result.getOrderId() != null) {
            String detailPath = "/account/orders/detail?id=" + result.getOrderId();
            if (loggedInCustomer) {
                response.sendRedirect(request.getContextPath() + detailPath);
            } else {
                response.sendRedirect(request.getContextPath() + "/auth/login?returnUrl="
                        + URLEncoder.encode(detailPath, StandardCharsets.UTF_8));
            }
            return;
        }
        response.sendRedirect(request.getContextPath() + (loggedInCustomer ? "/account/orders" : "/home"));
    }

    private static void writeIpnJson(HttpServletResponse response, String rspCode, String message) throws IOException {
        response.getWriter().write("{\"RspCode\":\"" + escapeJson(rspCode)
                + "\",\"Message\":\"" + escapeJson(message) + "\"}");
    }

    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
