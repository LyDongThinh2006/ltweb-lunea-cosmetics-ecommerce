package com.lunea.entity.enums;

public enum EOrderStatus {
    WAITING_PAYMENT,
    WAITING_CONFIRMATION,
    PACKING,
    SHIPPING,
    COMPLETED,
    CANCELED;

    public boolean canCancelByCustomer() {
        return this == WAITING_PAYMENT || this == WAITING_CONFIRMATION;
    }

    public EOrderStatus nextPreparationStatus() {
        return switch (this) {
            case WAITING_CONFIRMATION -> PACKING;
            case PACKING -> SHIPPING;
            default -> null;
        };
    }

    public String getLabel() {
        return switch (this) {
            case WAITING_PAYMENT -> "Chờ thanh toán";
            case WAITING_CONFIRMATION -> "Chờ xác nhận";
            case PACKING -> "Đang chuẩn bị";
            case SHIPPING -> "Đang giao";
            case COMPLETED -> "Đã hoàn tất";
            case CANCELED -> "Đã hủy";
        };
    }

    public boolean canMoveTo(EOrderStatus next) {
        return switch (this) {
            case WAITING_PAYMENT -> next == WAITING_CONFIRMATION || next == CANCELED;
            case WAITING_CONFIRMATION -> next == PACKING || next == CANCELED;
            case PACKING -> next == SHIPPING || next == CANCELED;
            case SHIPPING -> next == COMPLETED;
            case COMPLETED, CANCELED -> false;
        };
    }
}
