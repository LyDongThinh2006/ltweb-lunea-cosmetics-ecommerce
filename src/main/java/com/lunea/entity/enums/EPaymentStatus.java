package com.lunea.entity.enums;

public enum EPaymentStatus {
    PENDING,
    COMPLETED,
    FAILED,
    CANCELED,
    REFUNDED;

    public String getLabel() {
        return switch (this) {
            case PENDING -> "Chờ thanh toán";
            case COMPLETED -> "Đã thanh toán";
            case FAILED -> "Thanh toán thất bại";
            case CANCELED -> "Đã hủy thanh toán";
            case REFUNDED -> "Đã hoàn tiền";
        };
    }

    public boolean permitsPacking(EPaymentMethod method) {
        return (method == EPaymentMethod.COD && this == PENDING)
                || (method != null && method.isOnlinePrepaid() && this == COMPLETED);
    }

    public boolean hasCollectedPayment() {
        return this == COMPLETED || this == REFUNDED;
    }

    public boolean blocksRetry() {
        return this == PENDING || hasCollectedPayment();
    }

    public boolean awaitsRefund(EOrderStatus orderStatus) {
        return this == COMPLETED && orderStatus == EOrderStatus.CANCELED;
    }
}
