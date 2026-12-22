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
}
