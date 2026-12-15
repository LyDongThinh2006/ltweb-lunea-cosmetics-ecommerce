package com.lunea.entity;

import com.lunea.entity.enums.EPurchaseStatus;
import com.lunea.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryAndPurchaseEntityTest {
    @Test
    void inventoryStartsAtZeroAndRejectsNegativeValues() {
        ProductVariantEntity variant = new ProductVariantEntity();
        InventoryEntity inventory = InventoryEntity.create(variant, 5);

        assertEquals(0, inventory.getQuantity());
        assertTrue(inventory.isLowStock());

        inventory.adjust(10, 5);
        assertFalse(inventory.isLowStock());

        assertThrows(BusinessException.class, () -> inventory.adjust(-1, 5));
        assertThrows(BusinessException.class, () -> inventory.adjust(10, -1));
    }

    @Test
    void purchaseOrderEnforcesStatusTransitionsAndDraftLock() {
        SupplierEntity supplier = SupplierEntity.create("Lunea Partner", "0901234567", "partner@lunea.vn", "HCM");
        RoleEntity warehouseRole = new RoleEntity(RoleEntity.WAREHOUSE, "Nhân viên kho");
        EmployeeEntity employee = EmployeeEntity.create(
            "Vinh", "vinh@lunea.vn", "hash", "0900000002", LocalDate.of(2026, 1, 1), warehouseRole);
        ProductVariantEntity variant = new ProductVariantEntity();

        PurchaseOrderEntity po = PurchaseOrderEntity.create("PO-2026-001", supplier, employee);
        assertEquals(EPurchaseStatus.DRAFT, po.getStatus());
        assertThrows(BusinessException.class, po::markOrdered);

        po.addItem(variant, 10, new BigDecimal("120000"));
        assertEquals(0, new BigDecimal("1200000").compareTo(po.getTotalCost()));

        po.markOrdered();
        assertEquals(EPurchaseStatus.ORDERED, po.getStatus());
        assertThrows(BusinessException.class, () -> po.addItem(variant, 2, new BigDecimal("100000")));

        po.markReceived();
        assertEquals(EPurchaseStatus.RECEIVED, po.getStatus());
        assertThrows(BusinessException.class, po::cancel);
    }

    @Test
    void shippingMethodValidatesFeeAndEstimatedDays() {
        ShippingMethodEntity method = ShippingMethodEntity.create("Tiêu chuẩn", new BigDecimal("30000"), 3, true);
        assertTrue(method.isActive());

        assertThrows(BusinessException.class, () ->
            ShippingMethodEntity.create("Âm phí", new BigDecimal("-1"), 2, true));
        assertThrows(BusinessException.class, () ->
            ShippingMethodEntity.create("0 ngày", BigDecimal.ZERO, 0, true));
    }
}
