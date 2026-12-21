package com.lunea.dto;

import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class AdminPaymentDTO {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private final Long id;
    private final Long orderId;
    private final String orderCode;
    private final EOrderStatus orderStatus;
    private final EPaymentMethod method;
    private final EPaymentStatus status;
    private final BigDecimal amount;
    private final String transactionCode;
    private final LocalDateTime paidAt;

    public boolean isConfirmableBankTransfer() {
        return orderStatus == EOrderStatus.WAITING_PAYMENT
                && method == EPaymentMethod.BANK_TRANSFER && status == EPaymentStatus.PENDING;
    }

    public boolean isAwaitingRefund() {
        return status.awaitsRefund(orderStatus);
    }

    public String getPaidAtLabel() {
        return paidAt == null ? null : paidAt.format(DATE_FORMAT);
    }
}
