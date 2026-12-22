package com.lunea.dto;

import com.lunea.entity.ProductImageEntity;
import com.lunea.entity.ProductVariantEntity;
import lombok.Getter;

@Getter
public final class ImageDTO {
    private final Long id;
    private final Long productId;
    private final Long variantId;
    private final String variantName;
    private final String variantSku;
    private final String url;
    private final boolean primary;
    private final int sortOrder;

    public ImageDTO(
        Long id,
        Long productId,
        Long variantId,
        String variantName,
        String variantSku,
        String url,
        boolean primary,
        int sortOrder
    ) {
        this.id = id;
        this.productId = productId;
        this.variantId = variantId;
        this.variantName = variantName;
        this.variantSku = variantSku;
        this.url = url;
        this.primary = primary;
        this.sortOrder = sortOrder;
    }

    public static ImageDTO from(ProductImageEntity image) {
        ProductVariantEntity variant = image.getVariant();
        return new ImageDTO(
            image.getId(),
            image.getProduct().getId(),
            variant == null ? null : variant.getId(),
            variant == null ? null : variant.getVariantName(),
            variant == null ? null : variant.getSku(),
            image.getUrl(),
            image.isPrimary(),
            image.getSortOrder()
        );
    }

    public boolean isGeneral() {
        return variantId == null;
    }
}
