package com.lunea.dto;

import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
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

    @Test
    void vnpayPayableAndPrepaidCompletionFlagsWorkForVnpayOrders() {
        var pendingVnpay = new OrderDetailDTO.Payment(1L, EPaymentMethod.VNPAY,
                EPaymentStatus.PENDING, new BigDecimal("500000"));
        var failedVnpay = new OrderDetailDTO.Payment(2L, EPaymentMethod.VNPAY,
                EPaymentStatus.FAILED, new BigDecimal("500000"));
        var completedVnpay = new OrderDetailDTO.Payment(3L, EPaymentMethod.VNPAY,
                EPaymentStatus.COMPLETED, new BigDecimal("500000"));

        OrderDetailDTO waitingPending = detail(EOrderStatus.WAITING_PAYMENT, List.of(), List.of(pendingVnpay));
        assertTrue(waitingPending.isVnpayPayable());
        assertTrue(waitingPending.isVnpayPending());

        OrderDetailDTO waitingFailed = detail(EOrderStatus.WAITING_PAYMENT, List.of(), List.of(failedVnpay));
        assertTrue(waitingFailed.isVnpayPayable());
        assertFalse(waitingFailed.isVnpayPending());

        OrderDetailDTO shippingPaid = detail(EOrderStatus.SHIPPING, List.of(), List.of(completedVnpay));
        assertFalse(shippingPaid.isVnpayPayable());
        assertTrue(EPaymentStatus.COMPLETED.permitsPacking(EPaymentMethod.VNPAY));
        assertFalse(EPaymentStatus.PENDING.permitsPacking(EPaymentMethod.VNPAY));

        AdminOrderDetailDTO adminShipping = new AdminOrderDetailDTO(shippingPaid, "Khách", "Nhân viên");
        assertTrue(adminShipping.isPaidBankOrderCompletable());
    }

    private static OrderDetailDTO detail(EOrderStatus status, List<OrderDetailDTO.Item> items) {
        return detail(status, items, List.of());
    }

    private static OrderDetailDTO detail(EOrderStatus status, List<OrderDetailDTO.Item> items,
                                         List<OrderDetailDTO.Payment> payments) {
        OrderSummaryDTO summary = new OrderSummaryDTO(
                1L, "LN001", status, LocalDateTime.of(2026, 12, 30, 14, 56),
                2L, new BigDecimal("470000"), BigDecimal.ZERO, new BigDecimal("30000"));
        OrderDetailDTO.ShippingAddress address = new OrderDetailDTO.ShippingAddress(
                "Nguyễn Văn Trung", "0368710708", "36and67", "Phường Ba Đình", "Hà Nội");
        return new OrderDetailDTO(summary, address, "Giao hàng tiêu chuẩn", null, null, items, payments);
    }
}
