package com.lunea.service;

import com.lunea.dao.InventoryDAO;
import com.lunea.dao.OrderDAO;
import com.lunea.dto.DashboardDTO;
import com.lunea.dto.InventoryRowDTO;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.util.TransactionUtil;
import java.util.List;
import java.util.Map;

public class DashboardService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public DashboardDTO getSummary() {
        return TransactionUtil.readSnapshot(em -> {
            Map<EOrderStatus, Long> counts = orderDAO.countByStatus(em);
            long total = counts.values().stream().mapToLong(Long::longValue).sum();
            List<InventoryRowDTO> lowStock = inventoryDAO.findLowStockWithProduct(em)
                    .stream()
                    .map(InventoryRowDTO::from)
                    .toList();
            return new DashboardDTO(counts, total, lowStock);
        });
    }
}
