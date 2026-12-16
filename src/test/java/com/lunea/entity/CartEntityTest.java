package com.lunea.entity;

import com.lunea.entity.enums.EProductStatus;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartEntityTest {
    @Test
    void keepsQuantityAndAssociationInvariants() {
        var customer = CustomerEntity.create("Khách thử", "cart@example.test", "test-hash", "0901234567");
        var product = new ProductEntity("Son", "son", new BrandEntity("Brand", null, null, null),
            new CategoryEntity("Son", "son", null, null), null, null, null, EProductStatus.ACTIVE);
        var variant = new ProductVariantEntity(product, "SON-01", "Đỏ", BigDecimal.TEN);
        var cart = new CartEntity(customer);

        assertThrows(IllegalArgumentException.class, () -> cart.addItem(variant, 0));
        assertTrue(cart.getItems().isEmpty());
        var item = cart.addItem(variant, 2);
        assertEquals(2, item.getQuantity());
        assertSame(item, cart.addItem(variant, 4));
        assertEquals(3, item.getQuantity());
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(variant, 0));
        item.changeQuantity(98);
        cart.addItem(variant, 1);
        assertThrows(IllegalArgumentException.class, () -> item.changeQuantity(100));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(variant, 1));
        assertThrows(UnsupportedOperationException.class, () -> cart.getItems().clear());
        assertEquals(List.of(item), cart.getItems());
        assertEquals(99, item.getQuantity());
        assertSame(cart, item.getCart());
        assertSame(variant, item.getVariant());
        assertSame(customer, cart.getCustomer());

        cart.removeItem(item);
        assertTrue(cart.getItems().isEmpty());
        cart.addItem(variant, 1);
        cart.clear();
        assertTrue(cart.getItems().isEmpty());
    }
}
