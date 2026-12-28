package com.lunea.service;

import com.lunea.dao.InventoryDAO;
import com.lunea.dto.InventoryAdjustFormDTO;
import com.lunea.dto.InventoryRowDTO;
import com.lunea.entity.InventoryEntity;
import com.lunea.exception.BusinessException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryService {
    private static final Logger LOG = LoggerFactory.getLogger(InventoryService.class);
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public List<InventoryRowDTO> findAll(boolean lowStockOnly) {
        return findPage(lowStockOnly, 0, Integer.MAX_VALUE);
    }

    public List<InventoryRowDTO> findPage(boolean lowStockOnly, int offset, int limit) {
        return TransactionUtil.readSnapshot(em -> inventoryDAO.findPageWithProduct(em, lowStockOnly, offset, limit)
                .stream()
                .map(InventoryRowDTO::from)
                .toList());
    }

    public void adjust(InventoryAdjustFormDTO form, Long employeeId) {
        TransactionUtil.execute(em -> {
            InventoryEntity inventory = inventoryDAO.findById(em, form.getId())
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy bản ghi tồn kho"));
            if (inventory.getVersion() != form.getVersion()) {
                throw new BusinessException("Tồn kho vừa được người khác cập nhật, vui lòng tải lại trang");
            }
            int previousQuantity = inventory.getQuantity();
            inventory.adjust(form.getQuantity(), form.getMinThreshold());
            LOG.info(
                    "Điều chỉnh tồn kho inventoryId={} variantId={} bởi employeeId={}: {} -> {} (ngưỡng={}), lý do={}",
                    inventory.getId(),
                    inventory.getVariant().getId(),
                    employeeId,
                    previousQuantity,
                    form.getQuantity(),
                    form.getMinThreshold(),
                    form.getReason());
            return null;
        });
    }
}
