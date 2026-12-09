package com.lunea.entity;

import com.lunea.entity.enums.EProductStatus;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity
@Table(
    name = "products",
    indexes = {
        @Index(name = "ix_product_brand", columnList = "brand_id"),
        @Index(name = "ix_product_category", columnList = "category_id")
    }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true, length = 220)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String ingredients;

    @Column(columnDefinition = "TEXT")
    private String usageGuide;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EProductStatus status = EProductStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private BrandEntity brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @ManyToMany
    @JoinTable(
        name = "product_skin_types",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "skin_type_id")
    )
    private Set<SkinTypeEntity> forSkinTypes = new HashSet<>();

    @OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<ProductVariantEntity> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<ProductImageEntity> images = new ArrayList<>();

    @Version
    private long version;

    public ProductEntity(
        String name,
        String slug,
        BrandEntity brand,
        CategoryEntity category,
        String description,
        String ingredients,
        String usageGuide,
        EProductStatus status
    ) {
        update(name, slug, brand, category, description, ingredients, usageGuide, status);
    }

    public void update(
        String name,
        String slug,
        BrandEntity brand,
        CategoryEntity category,
        String description,
        String ingredients,
        String usageGuide,
        EProductStatus status
    ) {
        this.name = name;
        this.slug = slug;
        this.brand = brand;
        this.category = category;
        this.description = description;
        this.ingredients = ingredients;
        this.usageGuide = usageGuide;
        changeStatus(status);
    }

    public void changeStatus(EProductStatus nextStatus) {
        this.status = Objects.requireNonNull(nextStatus, "Trạng thái sản phẩm không được để trống");
    }

    public void replaceSkinTypes(Collection<SkinTypeEntity> skinTypes) {
        forSkinTypes.clear();
        if (skinTypes != null) {
            forSkinTypes.addAll(skinTypes);
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        ProductEntity that = (ProductEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
