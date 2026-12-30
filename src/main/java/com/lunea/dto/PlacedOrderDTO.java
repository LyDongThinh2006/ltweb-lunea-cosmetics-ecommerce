package com.lunea.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class PlacedOrderDTO {
    private final long orderId;
    private final VnpayRedirectTargetDTO vnpayTarget;

    public boolean isAwaitingVnpayPayment() {
        return vnpayTarget != null;
    }
}
