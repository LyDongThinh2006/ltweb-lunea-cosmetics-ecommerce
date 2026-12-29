package com.lunea.service;

import com.lunea.dto.WishlistItemDTO;
import com.lunea.entity.BrandEntity;
import com.lunea.entity.CategoryEntity;
import com.lunea.entity.CustomerEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.WishlistEntity;
import com.lunea.entity.WishlistItemEntity;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.NotFoundException;
import java.sql.SQLException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WishlistRulesTest {

    @Test
    void wishlistItemRejectsNullWishlistOrProduct() {
        CustomerEntity customer = CustomerEntity.create("An", "an@lunea.vn", "hash", "0901234567");
        WishlistEntity wishlist = new WishlistEntity(customer);
        ProductEntity product = sampleProduct(EProductStatus.ACTIVE);

        assertThrows(NullPointerException.class, () -> WishlistItemEntity.create(null, null));
        assertThrows(NullPointerException.class, () -> WishlistItemEntity.create(wishlist, null));
        assertThrows(NullPointerException.class, () -> WishlistItemEntity.create(null, product));
    }

    @Test
    void ensureProductActiveAllowsOnlyActiveProducts() {
        ProductEntity active = sampleProduct(EProductStatus.ACTIVE);
        ProductEntity hidden = sampleProduct(EProductStatus.HIDDEN);

        assertDoesNotThrow(() -> WishlistService.ensureProductActive(active));
        assertThrows(NotFoundException.class, () -> WishlistService.ensureProductActive(null));
        assertThrows(NotFoundException.class, () -> WishlistService.ensureProductActive(hidden));
    }

    @Test
    void mapsWishlistItemToDtoWithBrandAndCategory() {
        CustomerEntity customer = CustomerEntity.create("An", "an@lunea.vn", "hash", "0901234567");
        WishlistEntity wishlist = new WishlistEntity(customer);
        ProductEntity product = sampleProduct(EProductStatus.ACTIVE);
        WishlistItemEntity item = WishlistItemEntity.create(wishlist, product);

        WishlistItemDTO dto = WishlistItemDTO.from(item, "/assets/img/demo/serum.jpg");

        assertEquals("Serum Phục Hồi", dto.getProductName());
        assertEquals("serum-phuc-hoi", dto.getProductSlug());
        assertEquals("/assets/img/demo/serum.jpg", dto.getPrimaryImageUrl());
        assertEquals("LUNEA Lab", dto.getBrandName());
        assertEquals("Serum", dto.getCategoryName());
        assertTrue(dto.isAvailable());
        assertNotNull(item.getAddedAt());
        assertFalse(dto.getAddedAtFormatted().isEmpty());
        assertEquals(null, WishlistItemDTO.from(item).getPrimaryImageUrl());
    }

    @Test
    void detectsWrappedConstraintViolationException() {
        ConstraintViolationException cve = new ConstraintViolationException(
            "duplicate", new SQLException("23505"), "uk_wishlist_item_wishlist_product");
        RuntimeException wrapped = new RuntimeException("commit failed", cve);

        assertTrue(WishlistService.isUniqueConstraintViolation(wrapped));
        assertFalse(WishlistService.isUniqueConstraintViolation(new IllegalStateException("other")));
    }

    private ProductEntity sampleProduct(EProductStatus status) {
        BrandEntity brand = new BrandEntity("LUNEA Lab", "VN", null, "Thương hiệu mẫu");
        CategoryEntity category = new CategoryEntity("Serum", "serum", "Danh mục mẫu", null);
        return new ProductEntity(
            "Serum Phục Hồi", "serum-phuc-hoi", brand, category,
            "Mô tả", "B5", "Dùng sáng tối", status);
    }
}
