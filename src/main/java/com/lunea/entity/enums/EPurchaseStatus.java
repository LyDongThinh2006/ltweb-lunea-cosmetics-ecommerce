package com.lunea.entity.enums;

public enum EPurchaseStatus {
    DRAFT,
    ORDERED,
    RECEIVED,
    CANCELED;

    public String getLabel() {
        return switch (this) {
            case DRAFT -> "Bản nháp";
            case ORDERED -> "Đã đặt hàng";
            case RECEIVED -> "Đã nhận hàng";
            case CANCELED -> "Đã hủy";
        };
    }

    public boolean canMoveTo(EPurchaseStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case DRAFT -> next == ORDERED || next == CANCELED;
            case ORDERED -> next == RECEIVED || next == CANCELED;
            case RECEIVED, CANCELED -> false;
        };
    }
}
