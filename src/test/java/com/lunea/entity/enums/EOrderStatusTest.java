package com.lunea.entity.enums;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EOrderStatusTest {
    @Test
    void onlyAllowsTransitionsInTheOrderLifecycle() {
        Map<EOrderStatus, Set<EOrderStatus>> allowed = Map.of(
                EOrderStatus.WAITING_PAYMENT, Set.of(EOrderStatus.WAITING_CONFIRMATION, EOrderStatus.CANCELED),
                EOrderStatus.WAITING_CONFIRMATION, Set.of(EOrderStatus.PACKING, EOrderStatus.CANCELED),
                EOrderStatus.PACKING, Set.of(EOrderStatus.SHIPPING, EOrderStatus.CANCELED),
                EOrderStatus.SHIPPING, Set.of(EOrderStatus.COMPLETED),
                EOrderStatus.COMPLETED, Set.of(),
                EOrderStatus.CANCELED, Set.of());

        for (EOrderStatus current : EOrderStatus.values()) {
            for (EOrderStatus next : EOrderStatus.values()) {
                assertEquals(allowed.get(current).contains(next), current.canMoveTo(next),
                        current + " -> " + next);
            }
        }
    }

    @Test
    void customersCanOnlyCancelBeforePacking() {
        Set<EOrderStatus> cancelable = Set.of(EOrderStatus.WAITING_PAYMENT, EOrderStatus.WAITING_CONFIRMATION);
        for (EOrderStatus status : EOrderStatus.values()) {
            assertEquals(cancelable.contains(status), status.canCancelByCustomer(), status.name());
        }
    }
}
