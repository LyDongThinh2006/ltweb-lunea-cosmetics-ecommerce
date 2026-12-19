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
@Table(
    name = "purchase_order_items",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_purchase_order_item_variant",
        columnNames = {"purchase_order_id", "variant_id"}
    )
)
@Check(constraints = "quantity > 0 and unit_cost >= 0")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseOrderItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrderEntity purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariantEntity variant;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal unitCost;

    private PurchaseOrderItemEntity(
        PurchaseOrderEntity purchaseOrder,
        ProductVariantEntity variant,
        int quantity,
        BigDecimal unitCost
    ) {
        if (quantity <= 0) {
            throw new BusinessException("Số lượng nhập phải lớn hơn 0");
        }
        if (unitCost == null || unitCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Đơn giá nhập không được âm");
        }
        this.purchaseOrder = Objects.requireNonNull(purchaseOrder, "Phiếu nhập không được để trống");
        this.variant = Objects.requireNonNull(variant, "Biến thể sản phẩm không được để trống");
        this.quantity = quantity;
        this.unitCost = unitCost;
    }

    public static PurchaseOrderItemEntity create(
        PurchaseOrderEntity purchaseOrder,
        ProductVariantEntity variant,
        int quantity,
        BigDecimal unitCost
    ) {
        return new PurchaseOrderItemEntity(purchaseOrder, variant, quantity, unitCost);
    }

    public BigDecimal getLineTotal() {
        return unitCost.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        PurchaseOrderItemEntity that = (PurchaseOrderItemEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
