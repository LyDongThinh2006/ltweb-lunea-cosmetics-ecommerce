package com.lunea.entity.enums;

public enum EOrderStatus {
    WAITING_PAYMENT,
    WAITING_CONFIRMATION,
    PACKING,
    SHIPPING,
    COMPLETED,
    CANCELED;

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
