package com.lunea.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lunea.dto.ImageDTO;
import com.lunea.dto.PageResult;
import com.lunea.dto.ProductFilterDTO;
import com.lunea.dto.VariantDTO;
import com.lunea.entity.CategoryEntity;
import com.lunea.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CatalogSearchTest {

    @Test
    void parsesValidFilterParameters() {
        HttpServletRequest req = requestWithParams(Map.of(
                "keyword", "  serum B5  ",
                "categoryId", "3",
                "brandId", "7",
                "skinTypeId", "2",
                "minPrice", "150000",
                "maxPrice", "500000",
                "sort", "PRICE_ASC",
                "page", "2"
        ));

        ProductFilterDTO filter = ProductFilterDTO.from(req);

        assertEquals("serum B5", filter.getKeyword());
        assertEquals(3L, filter.getCategoryId());
        assertEquals(7L, filter.getBrandId());
        assertEquals(2L, filter.getSkinTypeId());
        assertEquals(new BigDecimal("150000"), filter.getMinPrice());
        assertEquals(new BigDecimal("500000"), filter.getMaxPrice());
        assertEquals(ProductFilterDTO.SORT_PRICE_ASC, filter.getSort());
        assertEquals(2, filter.getPage());
        assertEquals(ProductFilterDTO.DEFAULT_PAGE_SIZE, filter.getPageSize());
        assertEquals(12, filter.getOffset());
        assertFalse(filter.isPriceRangeInvalid());
        assertTrue(filter.isHasActiveFilters());
    }

    @Test
    void sanitizesInvalidAndHostileParametersWithoutThrowing() {
        HttpServletRequest req = requestWithParams(Map.of(
                "keyword", "   ",
                "categoryId", "abc",
                "brandId", "-4",
                "skinTypeId", "0",
                "minPrice", "-100",
                "maxPrice", "not-a-number",
                "sort", "price_asc; DROP TABLE products",
                "page", "abc"
        ));

        ProductFilterDTO filter = ProductFilterDTO.from(req);

        assertNull(filter.getKeyword());
        assertNull(filter.getCategoryId());
        assertNull(filter.getBrandId());
        assertNull(filter.getSkinTypeId());
        assertNull(filter.getMinPrice());
        assertNull(filter.getMaxPrice());
        assertEquals(ProductFilterDTO.SORT_NEWEST, filter.getSort());
        assertEquals(1, filter.getPage());
        assertFalse(filter.isPriceRangeInvalid());
        assertFalse(filter.isHasActiveFilters());
    }

    @Test
    void flagsInvalidPriceRangeWhenMinExceedsMax() {
        HttpServletRequest req = requestWithParams(Map.of(
                "minPrice", "500000",
                "maxPrice", "200000"
        ));

        ProductFilterDTO filter = ProductFilterDTO.from(req);

        assertTrue(filter.isPriceRangeInvalid());
        assertEquals(new BigDecimal("500000"), filter.getMinPrice());
        assertEquals(new BigDecimal("200000"), filter.getMaxPrice());
    }

    @Test
    void computesPaginationMetadataCorrectly() {
        PageResult<String> page = PageResult.of(List.of("a", "b", "c"), 2, 12, 27);

        assertEquals(3, page.getTotalPages());
        assertTrue(page.isHasPrevious());
        assertTrue(page.isHasNext());
        assertEquals(1, page.getPreviousPage());
        assertEquals(3, page.getNextPage());
        assertEquals(13L, page.getStartItem());
        assertEquals(15L, page.getEndItem());
        assertFalse(page.isEmpty());

        PageResult<String> empty = PageResult.empty(1, 12);
        assertEquals(0, empty.getTotalPages());
        assertFalse(empty.isHasPrevious());
        assertFalse(empty.isHasNext());
        assertEquals(0L, empty.getStartItem());
        assertEquals(0L, empty.getEndItem());
        assertTrue(empty.isEmpty());
    }

    @Test
    void resolvesCategorySubtreeIdsIncludingDescendants() throws Exception {
        CategoryEntity root = category(1L, "Chăm sóc da", "cham-soc-da", null);
        CategoryEntity child = category(2L, "Serum", "serum", root);
        CategoryEntity grandChild = category(3L, "Serum B5", "serum-b5", child);
        CategoryEntity other = category(4L, "Trang điểm", "trang-diem", null);
        List<CategoryEntity> all = List.of(root, child, grandChild, other);

        assertEquals(Set.of(1L, 2L, 3L), CatalogService.resolveCategorySubtreeIds(all, 1L));
        assertEquals(Set.of(2L, 3L), CatalogService.resolveCategorySubtreeIds(all, 2L));
        assertEquals(Set.of(), CatalogService.resolveCategorySubtreeIds(all, 999L));
    }

    @Test
    void selectsFirstInStockVariantAsDefaultAndComputesLimits() {
        Map<String, String> attrs = new LinkedHashMap<>();
        attrs.put("Dung tích", "50ml");
        attrs.put("Phiên bản", "Refill");

        VariantDTO outOfStock = new VariantDTO(
                10L, "SKU-30", "30ml", new BigDecimal("350000"), 0, true, Map.of(), null);
        VariantDTO inStock = new VariantDTO(
                11L, "SKU-50", "50ml", new BigDecimal("490000"), 120, true, attrs, "/assets/images/products/serum-lavender.svg");

        VariantDTO selected = CatalogService.selectDefaultVariant(List.of(outOfStock, inStock));
        assertEquals(11L, selected.getId());
        assertTrue(selected.isInStock());
        assertEquals(99, selected.getMaxOrderQuantity());
        assertEquals("Dung tích: 50ml · Phiên bản: Refill", selected.getAttributeSummary());

        VariantDTO fallback = CatalogService.selectDefaultVariant(List.of(outOfStock));
        assertEquals(10L, fallback.getId());
        assertFalse(fallback.isInStock());
        assertEquals(1, fallback.getMaxOrderQuantity());
    }

    @Test
    void resolvesVariantImageWithFallbackToGeneralPrimaryImage() {
        ImageDTO generalSecondary = new ImageDTO(1L, 100L, null, null, null, "/assets/images/products/a.svg", false, 1);
        ImageDTO generalPrimary = new ImageDTO(2L, 100L, null, null, null, "/assets/images/products/b.svg", true, 0);
        ImageDTO variant1Primary = new ImageDTO(3L, 100L, 10L, "30ml", "SKU-30", "/assets/images/products/v1.svg", true, 0);

        List<ImageDTO> images = List.of(generalSecondary, generalPrimary, variant1Primary);
        String generalUrl = CatalogService.resolveGeneralPrimaryImageUrl(images);

        assertEquals("/assets/images/products/b.svg", generalUrl);
        assertEquals("/assets/images/products/v1.svg",
                CatalogService.resolveVariantPrimaryImageUrl(images, 10L, generalUrl));
        assertEquals("/assets/images/products/b.svg",
                CatalogService.resolveVariantPrimaryImageUrl(images, 20L, generalUrl));
    }

    @Test
    void rejectsBlankSlugWithNotFoundException() {
        CatalogService service = new CatalogService();
        assertThrows(NotFoundException.class, () -> service.getProductDetail(""));
        assertThrows(NotFoundException.class, () -> service.getProductDetail("   "));
        assertThrows(NotFoundException.class, () -> service.getProductDetail(null));
    }

    private static HttpServletRequest requestWithParams(Map<String, String> params) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                CatalogSearchTest.class.getClassLoader(),
                new Class<?>[] { HttpServletRequest.class },
                (proxy, method, args) -> "getParameter".equals(method.getName())
                        ? params.get(args[0])
                        : null
        );
    }

    private static CategoryEntity category(Long id, String name, String slug, CategoryEntity parent)
            throws Exception {
        CategoryEntity entity = new CategoryEntity(name, slug, null, parent);
        Field idField = CategoryEntity.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(entity, id);
        return entity;
    }
}
