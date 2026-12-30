package com.lunea.service;

import com.lunea.config.VnpayConfig;
import com.lunea.dao.OrderDAO;
import com.lunea.dao.PaymentDAO;
import com.lunea.dto.VnpayCallbackResultDTO;
import com.lunea.dto.VnpayRedirectTargetDTO;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import com.lunea.util.VnpayUtil;
import com.lunea.util.VnpayUtil.TxnRef;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VnpayService {
    private static final Logger LOG = LoggerFactory.getLogger(VnpayService.class);

    private final OrderDAO orderDao = new OrderDAO();
    private final PaymentDAO paymentDao = new PaymentDAO();

    public String buildPaymentUrl(VnpayConfig config, VnpayRedirectTargetDTO target, HttpServletRequest request) {
        String returnUrl = config.resolveReturnUrl(request);
        String clientIp = VnpayUtil.extractClientIp(request);
        return VnpayUtil.buildPaymentUrl(config, target.getOrderCode(), target.getPaymentId(),
                target.getAmount(), returnUrl, clientIp);
    }

    /** Tạo lần thanh toán VNPAY mới cho đơn đang chờ (kể cả khi lần cũ còn PENDING do khách tắt tab). */
    public VnpayRedirectTargetDTO prepareRetryPayment(long customerId, long orderId) {
        if (VnpayConfig.configured().isEmpty()) {
            throw new BusinessException("Thanh toán qua VNPAY hiện chưa khả dụng.");
        }
        return TransactionUtil.execute(em -> {
            OrderEntity order = orderDao.lockByCustomer(em, customerId, orderId).orElseThrow(NotFoundException::new);
            if (!order.getCustomer().isActive()) {
                throw new ForbiddenException();
            }
            List<PaymentEntity> payments = paymentDao.findByOrder(em, orderId);
            PaymentEntity nextAttempt = prepareRetryAttempt(order, payments);
            em.persist(nextAttempt);
            em.flush();
            return new VnpayRedirectTargetDTO(order.getId(), order.getOrderCode(),
                    nextAttempt.getId(), nextAttempt.getAmount());
        });
    }

    PaymentEntity prepareRetryAttempt(OrderEntity lockedOrder, List<PaymentEntity> payments) {
        if (lockedOrder.getStatus() != EOrderStatus.WAITING_PAYMENT) {
            throw new BusinessException("Chỉ thanh toán lại khi đơn đang chờ thanh toán.");
        }
        if (payments.stream().anyMatch(payment -> payment.getStatus().hasCollectedPayment())) {
            throw new BusinessException("Đơn hàng đã được thanh toán.");
        }
        if (payments.stream().noneMatch(payment -> payment.getMethod() == EPaymentMethod.VNPAY)) {
            throw new BusinessException("Đơn hàng không sử dụng phương thức thanh toán VNPAY.");
        }
        if (!VnpayConfig.isSupportedAmount(lockedOrder.getFinalTotal())) {
            throw new BusinessException(
                    "Thanh toán qua VNPAY chỉ hỗ trợ đơn hàng từ 5.000 ₫ đến dưới 1.000.000.000 ₫.");
        }
        for (PaymentEntity payment : payments) {
            if (payment.getMethod() == EPaymentMethod.VNPAY && payment.getStatus() == EPaymentStatus.PENDING) {
                payment.markFailed();
            }
        }
        return PaymentEntity.pending(lockedOrder, EPaymentMethod.VNPAY, lockedOrder.getFinalTotal());
    }

    /** Xác thực chữ ký, đối chiếu số tiền và cập nhật trạng thái đơn/thanh toán idempotent cho cả IPN và ReturnURL. */
    public VnpayCallbackResultDTO processCallback(Map<String, String> vnpParams, VnpayConfig config) {
        if (!VnpayUtil.verifySignature(vnpParams, config.getHashSecret())
                || !config.getTmnCode().equals(vnpParams.get("vnp_TmnCode"))) {
            return new VnpayCallbackResultDTO("97", "Invalid Checksum", null, null, false,
                    "Chữ ký phản hồi từ VNPAY không hợp lệ.");
        }

        Optional<TxnRef> parsedRef = VnpayUtil.parseTxnRef(vnpParams.get("vnp_TxnRef"));
        if (parsedRef.isEmpty()) {
            return new VnpayCallbackResultDTO("01", "Order not Found", null, null, false,
                    "Không tìm thấy giao dịch tương ứng với đơn hàng.");
        }

        Optional<BigDecimal> callbackAmount = VnpayUtil.parseVnpayAmount(vnpParams.get("vnp_Amount"));
        if (callbackAmount.isEmpty()) {
            return new VnpayCallbackResultDTO("04", "Invalid Amount", null, parsedRef.get().getOrderCode(), false,
                    "Số tiền phản hồi từ VNPAY không hợp lệ.");
        }

        TxnRef txnRef = parsedRef.get();
        return TransactionUtil.execute(em -> {
            var orderIdOpt = paymentDao.findOrderIdByPaymentId(em, txnRef.getPaymentId());
            if (orderIdOpt.isEmpty()) {
                return new VnpayCallbackResultDTO("01", "Order not Found", null, txnRef.getOrderCode(), false,
                        "Không tìm thấy đơn hàng tương ứng.");
            }
            Optional<OrderEntity> lockedOrder = orderDao.lockById(em, orderIdOpt.getAsLong());
            if (lockedOrder.isEmpty() || !lockedOrder.get().getOrderCode().equals(txnRef.getOrderCode())) {
                return new VnpayCallbackResultDTO("01", "Order not Found", null, txnRef.getOrderCode(), false,
                        "Không tìm thấy đơn hàng tương ứng.");
            }
            OrderEntity order = lockedOrder.get();
            List<PaymentEntity> payments = paymentDao.findByOrder(em, order.getId());
            return applyCallback(order, payments, txnRef, callbackAmount.get(), vnpParams,
                    () -> paymentDao.flushTransferConfirmation(em));
        });
    }

    VnpayCallbackResultDTO applyCallback(OrderEntity order, List<PaymentEntity> payments, TxnRef txnRef,
                                         BigDecimal callbackAmount, Map<String, String> vnpParams,
                                         Runnable flushConfirmation) {
        PaymentEntity target = payments.stream()
                .filter(payment -> payment.getId() != null && payment.getId().longValue() == txnRef.getPaymentId())
                .findFirst().orElse(null);
        if (target == null || target.getMethod() != EPaymentMethod.VNPAY) {
            return new VnpayCallbackResultDTO("01", "Order not Found", order.getId(), order.getOrderCode(), false,
                    "Không tìm thấy giao dịch VNPAY tương ứng.");
        }
        if (target.getAmount().compareTo(callbackAmount) != 0) {
            return new VnpayCallbackResultDTO("04", "Invalid Amount", order.getId(), order.getOrderCode(), false,
                    "Số tiền thanh toán VNPAY không khớp với đơn hàng.");
        }

        boolean alreadyCollected = payments.stream().anyMatch(payment -> payment.getStatus().hasCollectedPayment());
        if (target.getStatus() != EPaymentStatus.PENDING
                || order.getStatus() != EOrderStatus.WAITING_PAYMENT
                || alreadyCollected) {
            boolean paid = isSuccessResponse(vnpParams);
            if (paid && target.getStatus() != EPaymentStatus.COMPLETED) {
                LOG.warn("Nhận phản hồi VNPAY thành công cho giao dịch đã đóng: orderCode={}, paymentId={}, status={}",
                        order.getOrderCode(), target.getId(), target.getStatus());
            }
            String message = alreadyCollected
                    ? "Đơn hàng đã được xác nhận thanh toán qua VNPAY."
                    : order.getStatus() == EOrderStatus.CANCELED
                            ? "Đơn hàng đã bị hủy trước khi hoàn tất thanh toán VNPAY."
                            : "Giao dịch VNPAY này đã được xử lý trước đó.";
            return new VnpayCallbackResultDTO("02", "Order already confirmed",
                    order.getId(), order.getOrderCode(), alreadyCollected, message);
        }

        if (isSuccessResponse(vnpParams)) {
            String txCode = VnpayUtil.formatTransactionCode(vnpParams.get("vnp_TransactionNo"), txnRef.getRawValue());
            LocalDateTime paidAt = VnpayUtil.parsePayDate(vnpParams.get("vnp_PayDate")).orElseGet(LocalDateTime::now);
            target.complete(callbackAmount, txCode, paidAt);
            flushConfirmation.run();
            order.changeStatus(EOrderStatus.WAITING_CONFIRMATION, null);
            return new VnpayCallbackResultDTO("00", "Confirm Success", order.getId(), order.getOrderCode(), true,
                    "Thanh toán qua VNPAY thành công. Đơn hàng đang chờ cửa hàng xác nhận.");
        }

        target.markFailed();
        return new VnpayCallbackResultDTO("00", "Confirm Success", order.getId(), order.getOrderCode(), false,
                describeFailure(vnpParams.get("vnp_ResponseCode")));
    }

    private static boolean isSuccessResponse(Map<String, String> vnpParams) {
        String responseCode = vnpParams.get("vnp_ResponseCode");
        String transactionStatus = vnpParams.get("vnp_TransactionStatus");
        return "00".equals(responseCode) && (transactionStatus == null || "00".equals(transactionStatus));
    }

    private static String describeFailure(String responseCode) {
        if ("24".equals(responseCode)) {
            return "Bạn đã hủy giao dịch trên cổng VNPAY. Bạn có thể thanh toán lại hoặc hủy đơn hàng.";
        }
        if ("11".equals(responseCode)) {
            return "Giao dịch VNPAY đã hết thời gian thanh toán. Bạn có thể tạo giao dịch mới hoặc hủy đơn hàng.";
        }
        if (responseCode == null || responseCode.isBlank()) {
            return "Thanh toán qua VNPAY chưa hoàn tất. Bạn có thể thử lại hoặc hủy đơn hàng.";
        }
        return "Thanh toán qua VNPAY không thành công (mã " + responseCode.strip()
                + "). Bạn có thể thử lại hoặc hủy đơn hàng.";
    }
}
