package com.lunea.entity.enums;

public enum EPaymentMethod {
    COD,
    BANK_TRANSFER;

    public String getLabel() {
        return switch (this) {
            case COD -> "Thanh toán khi nhận hàng";
            case BANK_TRANSFER -> "Chuyển khoản ngân hàng";
        };
    }
}
