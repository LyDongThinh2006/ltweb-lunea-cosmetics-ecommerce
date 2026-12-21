package com.lunea.entity;

import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "payments")
@Check(constraints = "amount >= 0")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentEntity {
    public static final int MAX_REFERENCE_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    private OrderEntity order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private EPaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EPaymentStatus status;

    @Column(nullable = false, updatable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(unique = true, length = MAX_REFERENCE_LENGTH)
    private String transactionCode;

    private LocalDateTime paidAt;

    public static PaymentEntity pending(OrderEntity order, EPaymentMethod method, BigDecimal amount) {
        Objects.requireNonNull(order, "Thiếu đơn hàng");
        Objects.requireNonNull(method, "Thiếu phương thức thanh toán");
        if (amount == null || amount.signum() < 0 || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(new BigDecimal("9999999999999.99")) > 0
                || amount.compareTo(order.getFinalTotal()) != 0) {
            throw new BusinessException("Số tiền thanh toán không khớp hoặc vượt giới hạn");
        }

        EOrderStatus expected = method == EPaymentMethod.COD
                ? EOrderStatus.WAITING_CONFIRMATION : EOrderStatus.WAITING_PAYMENT;
        if (order.getStatus() != expected) {
            throw new BusinessException("Đơn hàng không ở trạng thái tạo thanh toán");
        }
        PaymentEntity payment = new PaymentEntity();
        payment.order = order;
        payment.method = method;
        payment.status = EPaymentStatus.PENDING;
        payment.amount = amount;
        return payment;
    }

    /** Gọi dưới khóa đơn, trước khi chuyển trạng thái OrderEntity sau khi thu tiền. */
    public void complete(BigDecimal receivedAmount, String reference, LocalDateTime paidAt) {
        requirePending();
        EOrderStatus expected = method == EPaymentMethod.COD ? EOrderStatus.SHIPPING : EOrderStatus.WAITING_PAYMENT;
        if (order.getStatus() != expected) {
            throw new BusinessException("Đơn hàng không ở trạng thái xác nhận thanh toán");
        }
        if (receivedAmount == null || amount.compareTo(receivedAmount) != 0) {
            throw new BusinessException("Số tiền thực nhận không khớp");
        }
        String code = reference == null || reference.isBlank() ? null : reference.strip();
        if ((code == null && method == EPaymentMethod.BANK_TRANSFER)
                || (code != null && code.length() > MAX_REFERENCE_LENGTH)) {
            throw new BusinessException("Mã giao dịch không hợp lệ");
        }
        this.paidAt = Objects.requireNonNull(paidAt, "Thiếu thời điểm thanh toán").truncatedTo(ChronoUnit.MICROS);
        transactionCode = code;
        status = EPaymentStatus.COMPLETED;
    }

    public void markFailed() {
        requirePending();
        if (method != EPaymentMethod.BANK_TRANSFER || order.getStatus() != EOrderStatus.WAITING_PAYMENT) {
            throw new BusinessException("Chỉ đánh dấu thất bại cho đơn đang chờ chuyển khoản");
        }
        status = EPaymentStatus.FAILED;
    }

    /** Hủy lần thanh toán đang chờ sau khi chuyển đơn sang CANCELED trong cùng transaction. */
    public void cancel() {
        requirePending();
        if (order.getStatus() != EOrderStatus.CANCELED) {
            throw new BusinessException("Đơn hàng chưa được hủy");
        }
        status = EPaymentStatus.CANCELED;
    }

    /** Ghi nhận khoản đã hoàn ngoài hệ thống, dưới khóa đơn. */
    public void confirmRefund(BigDecimal refundedAmount) {
        if (!status.awaitsRefund(order.getStatus())) {
            throw new BusinessException("Chỉ xác nhận hoàn tiền cho khoản đã thu của đơn đã hủy");
        }
        if (refundedAmount == null || amount.compareTo(refundedAmount) != 0) {
            throw new BusinessException("Số tiền hoàn phải bằng toàn bộ số tiền đã thu");
        }
        status = EPaymentStatus.REFUNDED;
    }

    private void requirePending() {
        if (status != EPaymentStatus.PENDING) {
            throw new BusinessException("Thanh toán không còn ở trạng thái chờ");
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        PaymentEntity that = (PaymentEntity) other;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
