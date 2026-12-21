package com.lunea.service;

import com.lunea.dao.PaymentDAO;
import com.lunea.dto.AdminPaymentDTO;
import com.lunea.dto.ConfirmBankTransferFormDTO;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentService {
    private final PaymentDAO paymentDao = new PaymentDAO();

    public List<AdminPaymentDTO> listAdminPayments(int offset, int limit) {
        return paymentDao.findAdminPayments(offset, limit);
    }

    public AdminPaymentDTO adminPayment(long orderId, long paymentId) {
        return paymentDao.findAdminPayment(orderId, paymentId).orElseThrow(NotFoundException::new);
    }

    /** Dùng transaction hiện tại sau khi caller đã khóa đơn. */
    void completeCod(EntityManager em, OrderEntity lockedOrder, BigDecimal receivedAmount) {
        List<PaymentEntity> payments = paymentDao.findByOrder(em, lockedOrder.getId());
        requirePendingPayment(payments, EPaymentMethod.COD).complete(receivedAmount, null, LocalDateTime.now());
    }

    /** Dùng transaction hiện tại sau khi caller đã khóa đơn. */
    void confirmBankTransfer(EntityManager em, OrderEntity lockedOrder, ConfirmBankTransferFormDTO form) {
        PaymentEntity pending = requirePendingBankTransfer(em, lockedOrder, form.getPaymentId());
        pending.complete(form.receivedAmountValue(), form.getTransactionCode(), LocalDateTime.now());
        paymentDao.flushTransferConfirmation(em);
    }

    /** Dùng transaction hiện tại sau khi caller đã khóa đơn. */
    void failBankTransfer(EntityManager em, OrderEntity lockedOrder, long paymentId) {
        requirePendingBankTransfer(em, lockedOrder, paymentId).markFailed();
    }

    /** Dùng transaction hiện tại sau khi caller đã khóa đơn. */
    void confirmRefund(EntityManager em, OrderEntity lockedOrder, long paymentId, BigDecimal refundedAmount) {
        PaymentEntity payment = paymentDao.findByOrder(em, lockedOrder.getId()).stream()
                .filter(attempt -> attempt.getId() == paymentId)
                .findFirst().orElseThrow(NotFoundException::new);
        payment.confirmRefund(refundedAmount);
    }

    /** Dùng transaction hiện tại sau khi caller đã khóa đơn và kiểm tra chủ đơn. */
    void retryBankTransfer(EntityManager em, OrderEntity lockedOrder) {
        if (lockedOrder.getStatus() != EOrderStatus.WAITING_PAYMENT) {
            throw new BusinessException("Chỉ thử lại khi đơn đang chờ thanh toán");
        }
        List<PaymentEntity> payments = paymentDao.findByOrder(em, lockedOrder.getId());
        if (payments.stream().anyMatch(payment -> payment.getStatus().blocksRetry())
                || payments.stream().noneMatch(payment -> payment.getMethod() == EPaymentMethod.BANK_TRANSFER
                        && payment.getStatus() == EPaymentStatus.FAILED)) {
            throw new BusinessException("Đơn hàng chưa đủ điều kiện thử lại chuyển khoản");
        }
        em.persist(PaymentEntity.pending(lockedOrder, EPaymentMethod.BANK_TRANSFER, lockedOrder.getFinalTotal()));
    }

    private PaymentEntity requirePendingBankTransfer(EntityManager em, OrderEntity lockedOrder, long paymentId) {
        List<PaymentEntity> payments = paymentDao.findByOrder(em, lockedOrder.getId());
        if (payments.stream().noneMatch(payment -> payment.getId() == paymentId)) {
            throw new NotFoundException();
        }
        PaymentEntity pending = requirePendingPayment(payments, EPaymentMethod.BANK_TRANSFER);
        if (pending.getId() != paymentId) {
            throw new BusinessException("Lần chuyển khoản này không còn ở trạng thái chờ");
        }
        return pending;
    }

    private PaymentEntity requirePendingPayment(List<PaymentEntity> payments, EPaymentMethod method) {
        if (payments.stream().anyMatch(payment -> payment.getStatus().hasCollectedPayment())) {
            throw new BusinessException("Đơn hàng đã có lần thanh toán thành công");
        }

        List<PaymentEntity> pending = payments.stream()
                .filter(payment -> payment.getStatus() == EPaymentStatus.PENDING)
                .toList();
        if (pending.size() != 1 || pending.getFirst().getMethod() != method) {
            throw new BusinessException("Không có lần thanh toán đang chờ phù hợp với đơn hàng");
        }
        return pending.getFirst();
    }
}
