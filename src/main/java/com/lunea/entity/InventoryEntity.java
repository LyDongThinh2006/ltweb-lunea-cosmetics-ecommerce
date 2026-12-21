package com.lunea.entity;

import com.lunea.exception.BusinessException;
import jakarta.persistence.*;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "inventories")
@Check(constraints = "quantity >= 0 and min_threshold >= 0")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false, unique = true)
    private ProductVariantEntity variant;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int minThreshold;

    @Version
    private long version;

    private InventoryEntity(ProductVariantEntity variant, int quantity, int minThreshold) {
        this.variant = Objects.requireNonNull(variant, "Biến thể sản phẩm không được để trống");
        adjust(quantity, minThreshold);
    }

    public static InventoryEntity create(ProductVariantEntity variant, int minThreshold) {
        return new InventoryEntity(variant, 0, minThreshold);
    }

    public static InventoryEntity create(ProductVariantEntity variant, int quantity, int minThreshold) {
        return new InventoryEntity(variant, quantity, minThreshold);
    }

    public void adjust(int quantity, int minThreshold) {
        if (quantity < 0) {
            throw new BusinessException("Số lượng tồn kho không được âm");
        }
        if (minThreshold < 0) {
            throw new BusinessException("Ngưỡng cảnh báo tồn kho không được âm");
        }
        this.quantity = quantity;
        this.minThreshold = minThreshold;
    }

    public boolean isLowStock() {
        return quantity <= minThreshold;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        InventoryEntity that = (InventoryEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
