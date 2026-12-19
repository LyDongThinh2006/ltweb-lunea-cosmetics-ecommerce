package com.lunea.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity
@Table(
    name = "wishlist_items",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_wishlist_item_wishlist_product",
        columnNames = {"wishlist_id", "product_id"}
    ),
    indexes = {
        @Index(name = "ix_wishlist_item_wishlist", columnList = "wishlist_id"),
        @Index(name = "ix_wishlist_item_product", columnList = "product_id")
    }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WishlistItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wishlist_id", nullable = false)
    private WishlistEntity wishlist;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt;

    private WishlistItemEntity(WishlistEntity wishlist, ProductEntity product) {
        this.wishlist = Objects.requireNonNull(wishlist, "Wishlist không được để trống");
        this.product = Objects.requireNonNull(product, "Sản phẩm không được để trống");
        this.addedAt = LocalDateTime.now();
    }

    public static WishlistItemEntity create(WishlistEntity wishlist, ProductEntity product) {
        return new WishlistItemEntity(wishlist, product);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        WishlistItemEntity that = (WishlistItemEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
