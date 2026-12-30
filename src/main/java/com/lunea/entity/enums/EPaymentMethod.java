package com.lunea.entity.enums;

public enum EPaymentMethod {
    COD,
    BANK_TRANSFER,
    VNPAY;

    public String getLabel() {
        return switch (this) {
            case COD -> "Thanh toán khi nhận hàng";
            case BANK_TRANSFER -> "Chuyển khoản ngân hàng";
            case VNPAY -> "Thanh toán qua VNPAY";
        };
    }

    public boolean isOnlinePrepaid() {
        return this == BANK_TRANSFER || this == VNPAY;
    }
}
