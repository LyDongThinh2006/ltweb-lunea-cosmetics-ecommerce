package com.lunea.entity;

import jakarta.persistence.*;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity
@Table(
    name = "product_images",
    indexes = {
        @Index(name = "ix_image_product", columnList = "product_id"),
        @Index(name = "ix_image_variant", columnList = "variant_id")
    }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductImageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(nullable = false)
    private boolean isPrimary;

    @Column(nullable = false)
    private int sortOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private ProductVariantEntity variant;

    public ProductImageEntity(
        ProductEntity product,
        ProductVariantEntity variant,
        String url,
        boolean primary,
        int sortOrder
    ) {
        this.product = Objects.requireNonNull(product, "Sản phẩm không được để trống");
        if (variant != null && !Objects.equals(variant.getProduct(), product)) {
            throw new IllegalArgumentException("Biến thể không thuộc sản phẩm này");
        }
        this.variant = variant;
        this.url = url;
        this.isPrimary = primary;
        this.sortOrder = sortOrder;
    }

    public void update(String url, boolean primary, int sortOrder) {
        this.url = url;
        this.isPrimary = primary;
        this.sortOrder = sortOrder;
    }

    public void markPrimary(boolean primary) {
        this.isPrimary = primary;
    }

    public void changeSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        ProductImageEntity that = (ProductImageEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
