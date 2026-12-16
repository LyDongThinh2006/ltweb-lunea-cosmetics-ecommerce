package com.lunea.entity;

import jakarta.persistence.*;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity
@Table(
    name = "product_attribute_values",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_attribute_value",
        columnNames = {"attribute_id", "value"}
    ),
    indexes = @Index(name = "ix_attribute_value_attribute", columnList = "attribute_id")
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductAttributeValueEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String value;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attribute_id", nullable = false)
    private ProductAttributeEntity attribute;

    public ProductAttributeValueEntity(ProductAttributeEntity attribute, String value) {
        this.attribute = Objects.requireNonNull(attribute, "Thuộc tính không được để trống");
        update(value);
    }

    public void update(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        ProductAttributeValueEntity that = (ProductAttributeValueEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
