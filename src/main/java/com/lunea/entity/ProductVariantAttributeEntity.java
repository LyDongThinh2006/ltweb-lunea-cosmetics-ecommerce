package com.lunea.entity;

import jakarta.persistence.*;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity
@Table(
    name = "product_variant_attributes",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_variant_attribute_value",
        columnNames = {"variant_id", "attribute_value_id"}
    ),
    indexes = {
        @Index(name = "ix_variant_attr_variant", columnList = "variant_id"),
        @Index(name = "ix_variant_attr_value", columnList = "attribute_value_id")
    }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductVariantAttributeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariantEntity variant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attribute_value_id", nullable = false)
    private ProductAttributeValueEntity attributeValue;

    public ProductVariantAttributeEntity(
        ProductVariantEntity variant,
        ProductAttributeValueEntity attributeValue
    ) {
        this.variant = Objects.requireNonNull(variant, "Biến thể không được để trống");
        this.attributeValue = Objects.requireNonNull(attributeValue, "Giá trị thuộc tính không được để trống");
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        ProductVariantAttributeEntity that = (ProductVariantAttributeEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
