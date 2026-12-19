package com.lunea.entity;

import com.lunea.exception.BusinessException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "shipping_methods")
@Check(constraints = "base_fee >= 0 and estimated_days > 0")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShippingMethodEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal baseFee;

    @Column(nullable = false)
    private int estimatedDays;

    @Column(nullable = false)
    private boolean isActive = true;

    private ShippingMethodEntity(String name, BigDecimal baseFee, int estimatedDays, boolean isActive) {
        update(name, baseFee, estimatedDays, isActive);
    }

    public static ShippingMethodEntity create(String name, BigDecimal baseFee, int estimatedDays, boolean isActive) {
        return new ShippingMethodEntity(name, baseFee, estimatedDays, isActive);
    }

    public void update(String name, BigDecimal baseFee, int estimatedDays, boolean isActive) {
        if (baseFee == null || baseFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Phí vận chuyển không được âm");
        }
        if (estimatedDays <= 0) {
            throw new BusinessException("Số ngày giao dự kiến phải lớn hơn 0");
        }
        this.name = Objects.requireNonNull(name, "Tên phương thức vận chuyển không được để trống").trim();
        this.baseFee = baseFee;
        this.estimatedDays = estimatedDays;
        this.isActive = isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        ShippingMethodEntity that = (ShippingMethodEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
