package com.lunea.entity;

import com.lunea.entity.enums.EDiscountType;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderEntityTest {
    @Test
    void orderUsesSnapshotAndHistoricalCouponAfterCancellation() {
        var order = order(EOrderStatus.WAITING_CONFIRMATION);
        var variant = variant("SERUM-30", "100000");
        order.addItem(variant, 2);
        order.addItem(variant("SERUM-15", "50000"), 1);

        assertMoney("250000", order.getSubtotal());
        assertMoney("0", order.getDiscountAmount());
        assertMoney("280000", order.getFinalTotal());

        var placedAt = order.getCreatedAt();
        var coupon = CouponEntity.create("TESTORDER", EDiscountType.PERCENTAGE, BigDecimal.TEN, BigDecimal.ZERO,
                placedAt.minusDays(1), placedAt, 1, true);
        coupon.consumeUsage(order.getSubtotal(), placedAt);
        order.applyCoupon(coupon);
        var line = order.getItems().getFirst();
        assertSame(order, line.getOrder());
        assertSame(variant, line.getVariant());
        assertThrows(UnsupportedOperationException.class, () -> order.getItems().clear());
        assertThrows(BusinessException.class, () -> order.addItem(variant, 1));

        var product = variant.getProduct();
        product.update("Tên mới", product.getSlug(), product.getBrand(), product.getCategory(),
                null, null, null, EProductStatus.HIDDEN);
        variant.update("Biến thể mới", new BigDecimal("120000"), false);
        coupon.releaseUsage();
        coupon.updateReferenced(1, false);
        order.getShippingMethod().setActive(false);
        order.changeStatus(EOrderStatus.CANCELED, null);

        assertEquals("Tinh chất", line.getProductName());
        assertEquals("Dung tích mẫu", line.getVariantName());
        assertEquals("SERUM-30", line.getSku());
        assertEquals("Để tại quầy", order.getNote());
        assertSame(coupon, order.getCoupon());
        assertMoney("100000", line.getUnitPrice());
        assertMoney("0", coupon.discountFor(order.getSubtotal(), placedAt.plusSeconds(1)));
        assertMoney("25000", order.getDiscountAmount());
        assertMoney("255000", order.getFinalTotal());
        assertThrows(BusinessException.class, () -> order.changeStatus(EOrderStatus.PACKING, null));
    }

    @Test
    void orderRoundsPercentageAndCapsFixedDiscountBeforeShipping() {
        var percentage = order(EOrderStatus.WAITING_CONFIRMATION);
        percentage.addItem(variant("PCT", "500005"), 1);
        percentage.applyCoupon(couponFor(percentage, EDiscountType.PERCENTAGE, "10"));
        assertMoney("50001", percentage.getDiscountAmount());
        assertMoney("480004", percentage.getFinalTotal());

        var fixed = order(EOrderStatus.WAITING_CONFIRMATION);
        var variant = variant("FIX", "250000");
        assertThrows(BusinessException.class, () -> fixed.addItem(variant, 0));
        fixed.addItem(variant, 1);
        fixed.applyCoupon(couponFor(fixed, EDiscountType.FIXED_AMOUNT, "300000"));
        assertMoney("250000", fixed.getDiscountAmount());
        assertMoney("30000", fixed.getFinalTotal());
        assertThrows(BusinessException.class, () -> fixed.changeStatus(EOrderStatus.SHIPPING, null));
    }

    @Test
    void paymentKeepsFailedAttemptAndConfirmsExactAmountWithReference() {
        var order = order(EOrderStatus.WAITING_PAYMENT);
        order.addItem(variant("BANK", "100000"), 2);
        BigDecimal due = order.getFinalTotal();
        var failed = PaymentEntity.pending(order, EPaymentMethod.BANK_TRANSFER, due);
        failed.markFailed();

        var retry = PaymentEntity.pending(order, EPaymentMethod.BANK_TRANSFER, due);
        var time = LocalDateTime.of(2026, 12, 17, 9, 0);
        assertThrows(BusinessException.class, () -> retry.complete(due.add(BigDecimal.ONE), "REF-01", time));
        assertThrows(BusinessException.class, () -> retry.complete(due, " ", time));
        assertEquals(EPaymentStatus.PENDING, retry.getStatus());
        assertNull(retry.getPaidAt());

        retry.complete(due, " REF-01 ", time);
        order.changeStatus(EOrderStatus.WAITING_CONFIRMATION, null);
        assertEquals(EPaymentStatus.FAILED, failed.getStatus());
        assertEquals(EPaymentStatus.COMPLETED, retry.getStatus());
        assertEquals("REF-01", retry.getTransactionCode());
        assertEquals(time, retry.getPaidAt());
        assertMoney("230000", retry.getAmount());
        assertThrows(BusinessException.class, () -> retry.complete(due, "REF-01", time));
    }

    @Test
    void pendingPaymentCanBeCanceledOnlyAfterItsOrderIsCanceled() {
        var order = order(EOrderStatus.WAITING_CONFIRMATION);
        order.addItem(variant("CANCEL", "100000"), 1);
        var payment = PaymentEntity.pending(order, EPaymentMethod.COD, order.getFinalTotal());

        assertThrows(BusinessException.class, payment::cancel);
        assertEquals(EPaymentStatus.PENDING, payment.getStatus());
        order.changeStatus(EOrderStatus.CANCELED, null);
        payment.cancel();

        assertEquals(EPaymentStatus.CANCELED, payment.getStatus());
        assertMoney("130000", payment.getAmount());
        assertThrows(BusinessException.class, payment::cancel);
    }

    private OrderEntity order(EOrderStatus status) {
        var customer = CustomerEntity.create("Khách thử", "order@example.test", "hash", "0901234567");
        var province = new RegionEntity("Thành phố", 1, null);
        var ward = new RegionEntity("Phường", 2, province);
        var address = AddressEntity.create(customer, "Người nhận", "0901234567", ward, "Đường thử", true);
        var shipping = ShippingMethodEntity.create("Tiêu chuẩn", new BigDecimal("30000"), 3, true);
        return OrderEntity.create("LNTEST01", customer, address, shipping, status, "Để tại quầy");
    }

    private ProductVariantEntity variant(String sku, String price) {
        var brand = new BrandEntity("Thương hiệu", null, null, null);
        var category = new CategoryEntity("Dưỡng da", "duong-da", null, null);
        var product = new ProductEntity("Tinh chất", "tinh-chat", brand, category,
                null, null, null, EProductStatus.ACTIVE);
        return new ProductVariantEntity(product, sku, "Dung tích mẫu", new BigDecimal(price));
    }

    private CouponEntity couponFor(OrderEntity order, EDiscountType type, String value) {
        var at = order.getCreatedAt();
        return CouponEntity.create("TESTORDER", type, new BigDecimal(value), BigDecimal.ZERO,
                at.minusDays(1), at.plusDays(1), 1, true);
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), actual::toPlainString);
    }
}
