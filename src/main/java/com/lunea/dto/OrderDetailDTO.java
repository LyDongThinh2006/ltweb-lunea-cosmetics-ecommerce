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
public final class OrderDetailDTO {
    private final OrderSummaryDTO summary;
    private final ShippingAddress shippingAddress;
    private final String shippingMethod;
    private final String couponCode;
    private final String note;
    private final List<Item> items;
    private final List<Payment> payments;

    public boolean isCancelableByCustomer() {
        return summary.getStatus().canCancelByCustomer();
    }

    public boolean isCompleted() {
        return summary.getStatus() == EOrderStatus.COMPLETED;
    }

    public boolean isAwaitingRefund() {
        return payments.stream().anyMatch(payment -> payment.getStatus().awaitsRefund(summary.getStatus()));
    }

    public BigDecimal getPendingBankTransferAmount() {
        if (summary.getStatus() != EOrderStatus.WAITING_PAYMENT) return null;
        return payments.stream()
                .filter(payment -> payment.getMethod() == EPaymentMethod.BANK_TRANSFER
                        && payment.getStatus() == EPaymentStatus.PENDING)
                .map(Payment::getAmount)
                .findFirst().orElse(null);
    }

    public boolean isBankTransferRetryable() {
        return summary.getStatus() == EOrderStatus.WAITING_PAYMENT
                && payments.stream().noneMatch(payment -> payment.getStatus().blocksRetry())
                && payments.stream().anyMatch(payment -> payment.getMethod() == EPaymentMethod.BANK_TRANSFER
                        && payment.getStatus() == EPaymentStatus.FAILED);
    }

    public boolean isVnpayPayable() {
        return summary.getStatus() == EOrderStatus.WAITING_PAYMENT
                && payments.stream().noneMatch(payment -> payment.getStatus().hasCollectedPayment())
                && payments.stream().anyMatch(payment -> payment.getMethod() == EPaymentMethod.VNPAY
                        && (payment.getStatus() == EPaymentStatus.PENDING
                                || payment.getStatus() == EPaymentStatus.FAILED));
    }

    public boolean isVnpayPending() {
        return isVnpayPayable() && payments.stream().anyMatch(payment ->
                payment.getMethod() == EPaymentMethod.VNPAY && payment.getStatus() == EPaymentStatus.PENDING);
    }

    @Getter
    @AllArgsConstructor
    public static final class ShippingAddress {
        private final String receiverName;
        private final String receiverPhone;
        private final String street;
        private final String ward;
        private final String province;
    }

    @Getter
    @AllArgsConstructor
    public static final class Item {
        private final String productName;
        private final String variantName;
        private final String sku;
        private final BigDecimal unitPrice;
        private final int quantity;
        private final String productSlug;
        private final boolean productAvailable;

        public BigDecimal getLineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    @Getter
    @AllArgsConstructor
    public static final class Payment {
        private final Long id;
        private final EPaymentMethod method;
        private final EPaymentStatus status;
        private final BigDecimal amount;

        public String getMethodLabel() {
            return method.getLabel();
        }

        public String getStatusLabel() {
            return status.getLabel();
        }
    }
}
