package com.lunea.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "cart_items", uniqueConstraints =
    @UniqueConstraint(name = "uq_cart_items_variant", columnNames = {"cart_id", "variant_id"}))
@Check(constraints = "quantity BETWEEN 1 AND 99")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CartItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private CartEntity cart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariantEntity variant;

    @Column(nullable = false)
    private int quantity;

    CartItemEntity(CartEntity cart, ProductVariantEntity variant, int quantity) {
        this.cart = cart;
        this.variant = variant;
        changeQuantity(quantity);
    }

    public Long getId() {
        return id;
    }

    public CartEntity getCart() {
        return cart;
    }

    public ProductVariantEntity getVariant() {
        return variant;
    }

    public int getQuantity() {
        return quantity;
    }

    public void changeQuantity(int quantity) {
        validateQuantity(quantity);
        this.quantity = quantity;
    }

    static void validateQuantity(int quantity) {
        if (quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("Số lượng phải từ 1 đến 99");
        }
    }
}
