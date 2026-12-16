package com.lunea.entity;

import com.lunea.entity.enums.EProductStatus;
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
    name = "product_variants",
    indexes = @Index(name = "ix_variant_product", columnList = "product_id")
)
@Check(constraints = "price >= 0")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductVariantEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false, length = 150)
    private String variantName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Version
    private long version;

    public ProductVariantEntity(ProductEntity product, String sku, String variantName, BigDecimal price) {
        this.product = Objects.requireNonNull(product, "Sản phẩm không được để trống");
        this.sku = sku;
        update(variantName, price, true);
    }

    public void update(String variantName, BigDecimal price, boolean active) {
        this.variantName = variantName;
        this.price = price;
        this.isActive = active;
    }

    /**
     * Kiểm tra biến thể có thể bán được hay không (biến thể đang active và sản phẩm cha đang ACTIVE).
     * Hợp đồng liên module dùng bởi giỏ hàng, checkout và kho.
     */
    public boolean isSellable() {
        return isActive && product.getStatus() == EProductStatus.ACTIVE;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        ProductVariantEntity that = (ProductVariantEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
