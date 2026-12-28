package com.lunea.dto;

import com.lunea.entity.enums.EOrderStatus;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class DashboardDTO {
    private final Map<EOrderStatus, Long> orderCountsByStatus;
    private final long totalOrders;
    private final List<InventoryRowDTO> lowStockItems;

    public long getWaitingConfirmationOrders() {
        return orderCountsByStatus.getOrDefault(EOrderStatus.WAITING_CONFIRMATION, 0L);
    }

    public long getOrdersInProgress() {
        return orderCountsByStatus.getOrDefault(EOrderStatus.PACKING, 0L)
                + orderCountsByStatus.getOrDefault(EOrderStatus.SHIPPING, 0L);
    }
}
