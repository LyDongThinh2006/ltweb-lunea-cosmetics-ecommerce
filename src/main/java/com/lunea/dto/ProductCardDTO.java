package com.lunea.dto;

import java.math.BigDecimal;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * DTO hiển thị thẻ sản phẩm trên trang chủ ({@code home.jsp}) và danh sách ({@code product-list.jsp}).
 *
 * <p>Sử dụng {@code class} có getter chuẩn JavaBean để JSP EL 5.0 trên Tomcat 10.1 đọc trực tiếp.
 */
@Getter
@EqualsAndHashCode
@ToString
public final class ProductCardDTO {

    private final Long id;
    private final String name;
    private final String slug;
    private final String brandName;
    private final String categoryName;
    private final String primaryImageUrl;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;
    private final boolean inStock;

    public ProductCardDTO(
            Long id,
            String name,
            String slug,
            String brandName,
            String categoryName,
            String primaryImageUrl,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            boolean inStock
    ) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.brandName = brandName;
        this.categoryName = categoryName;
        this.primaryImageUrl = primaryImageUrl;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.inStock = inStock;
    }

    /**
     * Cho biết sản phẩm có nhiều mức giá giữa các biến thể hay không
     * (dùng trên JSP: {@code ${product.hasPriceRange}}).
     */
    public boolean isHasPriceRange() {
        return minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) < 0;
    }
}
