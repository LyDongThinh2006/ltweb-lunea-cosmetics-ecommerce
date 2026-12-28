package com.lunea.service;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StatisticsServiceTest {
    @Test
    void cumulativeDiscountRetainsTheWholeCentAcrossThreeLines() {
        BigDecimal discount = new BigDecimal("0.01");
        BigDecimal gross = new BigDecimal("3.00");

        BigDecimal first = StatisticsService.allocateDiscount(discount, BigDecimal.ONE, gross);
        BigDecimal firstTwo = StatisticsService.allocateDiscount(discount, BigDecimal.TWO, gross);
        BigDecimal all = StatisticsService.allocateDiscount(discount, gross, gross);

        assertEquals(new BigDecimal("0.00"), first);
        assertEquals(new BigDecimal("0.01"), firstTwo.subtract(first));
        assertEquals(new BigDecimal("0.00"), all.subtract(firstTwo));
        assertEquals(discount, all);
    }

    @Test
    void aZeroValueOrderHasNoAllocatedDiscount() {
        assertEquals(BigDecimal.ZERO,
                StatisticsService.allocateDiscount(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
    }
}
