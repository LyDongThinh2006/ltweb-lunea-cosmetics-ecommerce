package com.lunea.service;

import com.lunea.dto.CouponFormDTO;
import com.lunea.dto.InventoryAdjustFormDTO;
import com.lunea.dto.ShippingMethodFormDTO;
import com.lunea.dto.SupplierFormDTO;
import com.lunea.entity.enums.EDiscountType;
import com.lunea.exception.ValidationException;
import com.lunea.util.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WarehouseFormValidationTest {
    @Test
    void inventoryAdjustFormRejectsNegativeQuantityOrMissingReason() {
        InventoryAdjustFormDTO valid = new InventoryAdjustFormDTO(1L, 0L, 10, 5, "Kiểm kê định kỳ");
        assertDoesNotThrow(() -> ValidationUtil.check(valid));

        InventoryAdjustFormDTO negativeQty = new InventoryAdjustFormDTO(1L, 0L, -1, 5, "Kiểm kê");
        assertThrows(ValidationException.class, () -> ValidationUtil.check(negativeQty));

        InventoryAdjustFormDTO blankReason = new InventoryAdjustFormDTO(1L, 0L, 10, 5, "   ");
        assertThrows(ValidationException.class, () -> ValidationUtil.check(blankReason));
    }

    @Test
    void supplierAndShippingFormsValidateRequiredFields() {
        SupplierFormDTO validSupplier = new SupplierFormDTO(null, "Mỹ phẩm Á Châu", "0901234567", "info@achau.vn", "HCM");
        assertDoesNotThrow(() -> ValidationUtil.check(validSupplier));

        SupplierFormDTO invalidSupplier = new SupplierFormDTO(null, "A", "invalid-phone!", "bad-email", null);
        assertThrows(ValidationException.class, () -> ValidationUtil.check(invalidSupplier));

        ShippingMethodFormDTO validShipping = new ShippingMethodFormDTO(null, "Giao nhanh", new BigDecimal("35000"), 2, true);
        assertDoesNotThrow(() -> ValidationUtil.check(validShipping));

        ShippingMethodFormDTO invalidShipping = new ShippingMethodFormDTO(null, "Giao nhanh", new BigDecimal("-1000"), 0, true);
        assertThrows(ValidationException.class, () -> ValidationUtil.check(invalidShipping));
    }

    @Test
    void couponFormValidatesCodePatternAndValues() {
        LocalDateTime now = LocalDateTime.of(2026, 6, 1, 10, 0);
        CouponFormDTO valid = new CouponFormDTO(
                null, null, "LUNEA20", EDiscountType.PERCENTAGE,
                new BigDecimal("20"), new BigDecimal("100000"),
                now, now.plusDays(30), 50, true);
        assertDoesNotThrow(() -> ValidationUtil.check(valid));

        CouponFormDTO badCode = new CouponFormDTO(
                null, null, "ab", EDiscountType.FIXED_AMOUNT,
                new BigDecimal("10000"), BigDecimal.ZERO,
                now, now.plusDays(10), null, true);
        assertThrows(ValidationException.class, () -> ValidationUtil.check(badCode));
    }
}
