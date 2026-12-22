package com.lunea.dto;

import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class AdminOrderDetailDTO {
    private final OrderDetailDTO detail;
    private final String customerName;
    private final String staffName;

    public EOrderStatus getNextPreparationStatus() {
        EOrderStatus next = detail.getSummary().getStatus().nextPreparationStatus();
        if (next == EOrderStatus.PACKING && detail.getPayments().stream()
                .noneMatch(payment -> payment.getStatus().permitsPacking(payment.getMethod()))) {
            return null;
        }
        return next;
    }

    public boolean isCancelableByStaff() {
        return detail.getSummary().getStatus().canMoveTo(EOrderStatus.CANCELED);
    }

    public boolean isPaidBankOrderCompletable() {
        return detail.getSummary().getStatus().canMoveTo(EOrderStatus.COMPLETED)
                && detail.getPayments().stream().anyMatch(payment -> payment.getMethod() == EPaymentMethod.BANK_TRANSFER
                        && payment.getStatus() == EPaymentStatus.COMPLETED);
    }

    public BigDecimal getPendingCodAmount() {
        if (!detail.getSummary().getStatus().canMoveTo(EOrderStatus.COMPLETED)
                || detail.getPayments().stream().anyMatch(payment -> payment.getStatus().hasCollectedPayment())) {
            return null;
        }
        List<OrderDetailDTO.Payment> pending = detail.getPayments().stream()
                .filter(payment -> payment.getStatus() == EPaymentStatus.PENDING)
                .toList();
        if (pending.size() == 1 && pending.getFirst().getMethod() == EPaymentMethod.COD) {
            return pending.getFirst().getAmount();
        }
        return null;
    }
}
