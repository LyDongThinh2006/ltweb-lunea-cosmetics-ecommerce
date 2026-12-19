package com.lunea.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "carts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CartEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, unique = true)
    private CustomerEntity customer;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItemEntity> items = new ArrayList<>();

    public CartEntity(CustomerEntity customer) {
        this.customer = Objects.requireNonNull(customer, "Thiếu khách hàng của giỏ");
    }

    public List<CartItemEntity> getItems() {
        return Collections.unmodifiableList(items);
    }

    /** Dùng quantity cho dòng mới. Dòng đã có tăng một đơn vị mỗi lần thêm. */
    public CartItemEntity addItem(ProductVariantEntity variant, int quantity) {
        Objects.requireNonNull(variant, "Thiếu biến thể sản phẩm");
        Long variantId = variant.getId();
        for (CartItemEntity item : items) {
            if (item.getVariant() == variant || variantId != null && variantId.equals(item.getVariant().getId())) {
                CartItemEntity.validateQuantity(quantity);
                item.changeQuantity(item.getQuantity() + 1);
                return item;
            }
        }
        CartItemEntity item = new CartItemEntity(this, variant, quantity);
        items.add(item);
        return item;
    }

    public void removeItem(CartItemEntity item) {
        items.remove(item);
    }

    public void clear() {
        items.clear();
    }
}
