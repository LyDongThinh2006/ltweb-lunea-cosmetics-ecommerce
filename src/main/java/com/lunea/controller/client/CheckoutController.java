package com.lunea.controller.client;

import com.lunea.config.BankTransferConfig;
import com.lunea.config.VnpayConfig;
import com.lunea.controller.BaseController;
import com.lunea.dto.CheckoutFormDTO;
import com.lunea.dto.PlacedOrderDTO;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.ValidationException;
import com.lunea.service.CheckoutService;
import com.lunea.service.VnpayService;
import com.lunea.util.CheckoutDrafts;
import com.lunea.util.CheckoutTokens;
import com.lunea.util.FlashUtil;
import com.lunea.util.ParamsUtil;
import com.lunea.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@WebServlet("/account/checkout")
public final class CheckoutController extends BaseController {
    private final CheckoutService service = new CheckoutService();
    private final VnpayService vnpayService = new VnpayService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long customerId = customerId(request);
        request.setAttribute("checkoutToken", CheckoutTokens.issue(request.getSession(), customerId));
        UUID draftId = CheckoutDrafts.parseId(request.getParameter("draft"));
        CheckoutFormDTO draft = CheckoutDrafts.find(request.getSession(false), customerId, draftId);
        if (draft != null) {
            request.setAttribute("checkoutDraft", draft);
        }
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
        if ("addAddress".equals(action) || "manageAddresses".equals(action)) {
            String coupon = CheckoutFormDTO.couponCodeFrom(request);
            String note = request.getParameter("note");
            if (note != null && note.length() > 500) {
                throw new ValidationException(Map.of("note", "Ghi chú tối đa 500 ký tự"));
            }
            if (coupon != null && coupon.length() > 30) {
                throw new ValidationException(Map.of("couponCode", "Mã giảm giá tối đa 30 ký tự"));
            }
            var draft = new CheckoutFormDTO(null, selectedId(request, "addressId"),
                    selectedId(request, "shippingMethodId"), paymentMethod(request), coupon, note);
            UUID draftId = CheckoutDrafts.save(request.getSession(false), customerId, draft);
            String addressPath = "addAddress".equals(action) ? "/account/addresses/new" : "/account/addresses";
            response.sendRedirect(request.getContextPath() + addressPath + "?from=checkout&draft=" + draftId);
            return;
        }
        if ("preview".equals(action) || "applyCoupon".equals(action) || "removeCoupon".equals(action)) {
            showForm(request, response);
            return;
        }

        CheckoutFormDTO form = CheckoutFormDTO.from(request);
        ValidationUtil.check(form);

        PlacedOrderDTO placed;
        try {
            placed = service.placeOrder(customerId, form);
        } catch (BusinessException failure) {
            response.setStatus(422);
            request.setAttribute("checkoutError", failure.getMessage());
            showForm(request, response);
            return;
        }
        if (placed.isAwaitingVnpayPayment()) {
            var config = VnpayConfig.configured();
            if (config.isPresent()) {
                response.sendRedirect(vnpayService.buildPaymentUrl(config.get(), placed.getVnpayTarget(), request));
                return;
            }
        }
        FlashUtil.success(request, "Đã tiếp nhận đơn hàng.");
        response.sendRedirect(request.getContextPath() + "/account/orders/detail?id=" + placed.getOrderId());
    }

    @Override
    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        CheckoutFormDTO draft = (CheckoutFormDTO) request.getAttribute("checkoutDraft");
        String couponCode = draft != null ? draft.getCouponCode()
                : "removeCoupon".equals(action) ? null : CheckoutFormDTO.couponCodeFrom(request);
        boolean validCode = couponCode != null && couponCode.matches(CheckoutFormDTO.COUPON_CODE_PATTERN);
        Long addressId = selectedId(request, "addressId");
        if (addressId == null && draft != null) addressId = draft.getAddressId();
        Long shippingId = draft == null ? selectedId(request, "shippingMethodId") : draft.getShippingMethodId();
        var checkout = service.preview(customerId(request), addressId, shippingId, validCode ? couponCode : null);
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
                if (draft == null) response.setStatus(422);
            }
        }
        boolean bankTransferEnabled = BankTransferConfig.configuredAccount().isPresent();
        boolean vnpayEnabled = VnpayConfig.configured().isPresent();
        EPaymentMethod selectedPayment = draft == null ? paymentMethod(request) : draft.getPaymentMethod();
        if ((selectedPayment == EPaymentMethod.BANK_TRANSFER && !bankTransferEnabled)
                || (selectedPayment == EPaymentMethod.VNPAY && !vnpayEnabled)) {
            selectedPayment = EPaymentMethod.COD;
        }
        request.setAttribute("couponCode", couponCode);
        request.setAttribute("selectedPaymentMethod", selectedPayment);
        request.setAttribute("checkoutNote", draft == null ? request.getParameter("note") : draft.getNote());
        request.setAttribute("bankTransferEnabled", bankTransferEnabled);
        request.setAttribute("vnpayEnabled", vnpayEnabled);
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

    private EPaymentMethod paymentMethod(HttpServletRequest request) {
        EPaymentMethod method = ParamsUtil.enumOrNull(request, "paymentMethod", EPaymentMethod.class);
        return method == null ? EPaymentMethod.COD : method;
    }

    private long customerId(HttpServletRequest request) {
        var user = currentUser(request);
        if (user == null || !user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user.getId();
    }
}
