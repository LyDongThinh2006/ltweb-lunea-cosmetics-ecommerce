package com.lunea.dto;

import com.lunea.entity.ProductEntity;
import com.lunea.entity.WishlistItemEntity;
import com.lunea.entity.enums.EProductStatus;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class WishlistItemDTO {
    private static final DateTimeFormatter ADDED_AT_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Long productId;
    private final String productName;
    private final String productSlug;
    private final String primaryImageUrl;
    private final String brandName;
    private final String categoryName;
    private final EProductStatus status;
    private final LocalDateTime addedAt;

    public boolean isAvailable() {
        return status == EProductStatus.ACTIVE;
    }

    public String getAddedAtFormatted() {
        return addedAt == null ? "" : addedAt.format(ADDED_AT_FORMAT);
    }

    public static WishlistItemDTO from(WishlistItemEntity item) {
        return from(item, null);
    }

    public static WishlistItemDTO from(WishlistItemEntity item, String primaryImageUrl) {
        ProductEntity product = item.getProduct();
        String brandName = product.getBrand() == null ? "" : product.getBrand().getName();
        String categoryName = product.getCategory() == null ? "" : product.getCategory().getName();
        return new WishlistItemDTO(
            product.getId(),
            product.getName(),
            product.getSlug(),
            primaryImageUrl,
            brandName,
            categoryName,
            product.getStatus(),
            item.getAddedAt()
        );
    }
}
