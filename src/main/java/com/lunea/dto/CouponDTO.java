package com.lunea.dto;

import com.lunea.entity.CouponEntity;
import com.lunea.entity.enums.EDiscountType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class CouponDTO {
    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final Long id;
    private final long version;
    private final String code;
    private final EDiscountType discountType;
    private final BigDecimal discountValue;
    private final BigDecimal minOrderValue;
    private final LocalDateTime startDate;
    private final LocalDateTime endDate;
    private final Integer usageLimit;
    private final int usedCount;
    private final boolean active;
    private final boolean referenced;

    public String getStartDateInput() {
        return startDate == null ? "" : startDate.format(INPUT_FORMAT);
    }

    public String getEndDateInput() {
        return endDate == null ? "" : endDate.format(INPUT_FORMAT);
    }

    public static CouponDTO from(CouponEntity coupon, boolean referenced) {
        return new CouponDTO(
                coupon.getId(),
                coupon.getVersion(),
                coupon.getCode(),
                coupon.getDiscountType(),
                coupon.getDiscountValue(),
                coupon.getMinOrderValue(),
                coupon.getStartDate(),
                coupon.getEndDate(),
                coupon.getUsageLimit(),
                coupon.getUsedCount(),
                coupon.isActive(),
                referenced);
    }
}
