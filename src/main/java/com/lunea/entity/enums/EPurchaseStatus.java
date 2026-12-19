package com.lunea.entity.enums;

public enum EPurchaseStatus {
    DRAFT,
    ORDERED,
    RECEIVED,
    CANCELED;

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
