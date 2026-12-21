package com.lunea.entity;

import com.lunea.entity.enums.EDiscountType;
import com.lunea.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CouponEntityTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 1, 1, 0, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 12, 31, 23, 59);
    private static final LocalDateTime IN_RANGE = LocalDateTime.of(2026, 6, 15, 12, 0);

    @Test
    void percentageCouponRoundsHalfUpAndNormalizesCode() {
        CouponEntity coupon = CouponEntity.create(
            "  lunea15 ",
            EDiscountType.PERCENTAGE,
            new BigDecimal("15"),
            new BigDecimal("100000"),
            START,
            END,
            10,
            true
        );

        assertEquals("LUNEA15", coupon.getCode());
        // 100005 * 15 / 100 = 15000.75 -> HALF_UP = 15001
        assertEquals(0, new BigDecimal("15001").compareTo(coupon.discountFor(new BigDecimal("100005"), IN_RANGE)));
    }

    @Test
    void fixedAmountCouponCapsAtSubtotalAndChecksDatesAndMinimum() {
        CouponEntity coupon = CouponEntity.create(
            "GIAM50K",
            EDiscountType.FIXED_AMOUNT,
            new BigDecimal("50000"),
            new BigDecimal("40000"),
            START,
            END,
            null,
            true
        );

        assertEquals(0, new BigDecimal("45000").compareTo(coupon.discountFor(new BigDecimal("45000"), IN_RANGE)));
        assertEquals(0, BigDecimal.ZERO.compareTo(coupon.discountFor(new BigDecimal("39999"), IN_RANGE)));
        assertEquals(0, BigDecimal.ZERO.compareTo(coupon.discountFor(new BigDecimal("100000"), START.minusSeconds(1))));
        assertEquals(0, BigDecimal.ZERO.compareTo(coupon.discountFor(new BigDecimal("100000"), END.plusSeconds(1))));
    }

    @Test
    void consumeAndReleaseUsageEnforceLimitAndState() {
        CouponEntity coupon = CouponEntity.create(
            "ONCE",
            EDiscountType.FIXED_AMOUNT,
            new BigDecimal("20000"),
            new BigDecimal("100000"),
            START,
            END,
            1,
            true
        );

        coupon.consumeUsage(new BigDecimal("150000"), IN_RANGE);
        assertEquals(1, coupon.getUsedCount());

        assertThrows(BusinessException.class, () -> coupon.consumeUsage(new BigDecimal("150000"), IN_RANGE));
        assertThrows(BusinessException.class, () -> coupon.updateReferenced(0, true));

        coupon.releaseUsage();
        assertEquals(0, coupon.getUsedCount());
        assertThrows(IllegalStateException.class, coupon::releaseUsage);
    }

    @Test
    void inactiveCouponStillCalculatesHistoricalDiscountButRejectsConsume() {
        CouponEntity coupon = CouponEntity.create(
            "OLD10",
            EDiscountType.PERCENTAGE,
            new BigDecimal("10"),
            BigDecimal.ZERO,
            START,
            END,
            5,
            false
        );

        assertEquals(0, new BigDecimal("10000").compareTo(coupon.discountFor(new BigDecimal("100000"), IN_RANGE)));
        assertThrows(BusinessException.class, () -> coupon.consumeUsage(new BigDecimal("100000"), IN_RANGE));
    }
}
