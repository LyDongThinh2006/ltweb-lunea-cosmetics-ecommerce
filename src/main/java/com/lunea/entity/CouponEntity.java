package com.lunea.entity;

import com.lunea.entity.enums.EDiscountType;
import com.lunea.exception.BusinessException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "coupons")
@Check(
    constraints = "discount_value > 0 and min_order_value >= 0 and used_count >= 0 "
        + "and (usage_limit is null or (usage_limit > 0 and used_count <= usage_limit)) "
        + "and start_date < end_date "
        + "and (discount_type <> 'PERCENTAGE' or discount_value <= 100)"
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CouponEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EDiscountType discountType;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal minOrderValue;

    @Column(nullable = false)
    private LocalDateTime startDate;

    @Column(nullable = false)
    private LocalDateTime endDate;

    private Integer usageLimit;

    @Column(nullable = false)
    private int usedCount = 0;

    @Column(nullable = false)
    private boolean isActive = true;

    @Version
    private long version;

    private CouponEntity(
        String code,
        EDiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minOrderValue,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer usageLimit,
        boolean isActive
    ) {
        updateFull(code, discountType, discountValue, minOrderValue, startDate, endDate, usageLimit, isActive);
    }

    public static CouponEntity create(
        String code,
        EDiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minOrderValue,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer usageLimit,
        boolean isActive
    ) {
        return new CouponEntity(
            code, discountType, discountValue, minOrderValue, startDate, endDate, usageLimit, isActive
        );
    }

    public static String normalizeCode(String rawCode) {
        return rawCode == null ? "" : rawCode.trim().toUpperCase(Locale.ROOT);
    }

    public void updateFull(
        String code,
        EDiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minOrderValue,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer usageLimit,
        boolean isActive
    ) {
        validateRules(discountType, discountValue, minOrderValue, startDate, endDate, usageLimit, this.usedCount);
        this.code = normalizeCode(Objects.requireNonNull(code, "Mã giảm giá không được để trống"));
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.minOrderValue = minOrderValue;
        this.startDate = startDate;
        this.endDate = endDate;
        this.usageLimit = usageLimit;
        this.isActive = isActive;
    }

    public void updateReferenced(Integer usageLimit, boolean isActive) {
        if (usageLimit != null) {
            if (usageLimit <= 0) {
                throw new BusinessException("Giới hạn lượt sử dụng phải lớn hơn 0");
            }
            if (usageLimit < usedCount) {
                throw new BusinessException("Giới hạn lượt sử dụng không được nhỏ hơn số lượt đã dùng (" + usedCount + ")");
            }
        }
        this.usageLimit = usageLimit;
        this.isActive = isActive;
    }

    private static void validateRules(
        EDiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minOrderValue,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer usageLimit,
        int usedCount
    ) {
        if (discountType == null) {
            throw new BusinessException("Loại giảm giá không được để trống");
        }
        if (discountValue == null || discountValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Giá trị giảm phải lớn hơn 0");
        }
        if (discountType == EDiscountType.PERCENTAGE && discountValue.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException("Giảm theo phần trăm không được vượt quá 100%");
        }
        if (minOrderValue == null || minOrderValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Giá trị đơn tối thiểu không được âm");
        }
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            throw new BusinessException("Ngày bắt đầu phải trước ngày kết thúc");
        }
        if (usageLimit != null) {
            if (usageLimit <= 0) {
                throw new BusinessException("Giới hạn lượt sử dụng phải lớn hơn 0");
            }
            if (usageLimit < usedCount) {
                throw new BusinessException("Giới hạn lượt sử dụng không được nhỏ hơn số lượt đã dùng");
            }
        }
    }

    public BigDecimal discountFor(BigDecimal subtotal, LocalDateTime at) {
        if (subtotal == null || at == null) {
            return BigDecimal.ZERO;
        }
        if (at.isBefore(startDate) || at.isAfter(endDate) || subtotal.compareTo(minOrderValue) < 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal discount = switch (discountType) {
            case PERCENTAGE -> subtotal.multiply(discountValue)
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
            case FIXED_AMOUNT -> discountValue;
        };
        return discount.min(subtotal);
    }

    /** Chỉ gọi khi đang giữ khóa PESSIMISTIC_WRITE trên CouponEntity trong transaction. */
    public void consumeUsage(BigDecimal subtotal, LocalDateTime at) {
        if (!isActive || at.isBefore(startDate) || at.isAfter(endDate)
            || subtotal.compareTo(minOrderValue) < 0
            || (usageLimit != null && usedCount >= usageLimit)) {
            throw new BusinessException("Mã giảm giá không hợp lệ hoặc hết lượt");
        }
        usedCount++;
    }

    public void releaseUsage() {
        if (usedCount <= 0) {
            throw new IllegalStateException("Lượt coupon không hợp lệ");
        }
        usedCount--;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        CouponEntity that = (CouponEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
