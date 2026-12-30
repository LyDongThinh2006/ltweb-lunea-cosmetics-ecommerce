package com.lunea.dto;

import com.lunea.entity.enums.EOrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderDetailDTOTest {

    @Test
    void isCompletedReflectsOrderStatusAndItemExposesProductAvailability() {
        OrderDetailDTO.Item activeItem = new OrderDetailDTO.Item(
                "The Ordinary Squalane Cleanser", "50 ml", "SKU-1",
                new BigDecimal("235000"), 2, "squalane-cleanser", true);
        OrderDetailDTO.Item hiddenItem = new OrderDetailDTO.Item(
                "Hidden Serum", "30 ml", "SKU-2",
                new BigDecimal("100000"), 1, "hidden-serum", false);

        OrderDetailDTO completed = detail(EOrderStatus.COMPLETED, List.of(activeItem, hiddenItem));
        OrderDetailDTO shipping = detail(EOrderStatus.SHIPPING, List.of(activeItem));

        assertTrue(completed.isCompleted());
        assertFalse(shipping.isCompleted());
        assertEquals("squalane-cleanser", activeItem.getProductSlug());
        assertTrue(activeItem.isProductAvailable());
        assertFalse(hiddenItem.isProductAvailable());
        assertEquals(0, new BigDecimal("470000").compareTo(activeItem.getLineTotal()));
    }

    private static OrderDetailDTO detail(EOrderStatus status, List<OrderDetailDTO.Item> items) {
        OrderSummaryDTO summary = new OrderSummaryDTO(
                1L, "LN001", status, LocalDateTime.of(2026, 12, 30, 14, 56),
                2L, new BigDecimal("470000"), BigDecimal.ZERO, new BigDecimal("30000"));
        OrderDetailDTO.ShippingAddress address = new OrderDetailDTO.ShippingAddress(
                "Nguyễn Văn Trung", "0368710708", "36and67", "Phường Ba Đình", "Hà Nội");
        return new OrderDetailDTO(summary, address, "Giao hàng tiêu chuẩn", null, null, items, List.of());
    }
}
