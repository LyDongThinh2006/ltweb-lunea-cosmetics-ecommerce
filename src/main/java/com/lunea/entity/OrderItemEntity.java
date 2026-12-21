package com.lunea.entity;

import com.lunea.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "order_items")
@Check(constraints = "quantity > 0 and unit_price >= 0")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    private OrderEntity order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false, updatable = false)
    private ProductVariantEntity variant;

    @Column(nullable = false, updatable = false, length = 200)
    private String productName;

    @Column(nullable = false, updatable = false, length = 150)
    private String variantName;

    @Column(nullable = false, updatable = false, length = 50)
    private String sku;

    @Column(nullable = false, updatable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, updatable = false)
    private int quantity;

    OrderItemEntity(OrderEntity order, ProductVariantEntity variant, int quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Số lượng đặt phải lớn hơn 0");
        }
        this.order = Objects.requireNonNull(order, "Thiếu đơn hàng");
        this.variant = Objects.requireNonNull(variant, "Thiếu biến thể sản phẩm");
        BigDecimal price = variant.getPrice();
        if (price == null || price.signum() < 0) {
            throw new BusinessException("Đơn giá sản phẩm không hợp lệ");
        }
        this.productName = Objects.requireNonNull(variant.getProduct().getName(), "Thiếu tên sản phẩm");
        this.variantName = Objects.requireNonNull(variant.getVariantName(), "Thiếu tên biến thể");
        this.sku = Objects.requireNonNull(variant.getSku(), "Thiếu SKU");
        this.unitPrice = price;
        this.quantity = quantity;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        OrderItemEntity that = (OrderItemEntity) other;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
