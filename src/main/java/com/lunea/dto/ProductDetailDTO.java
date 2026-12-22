package com.lunea.dto;

import java.util.Collections;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * DTO hiển thị chi tiết sản phẩm công khai (P07 - {@code GET /product?slug=...}).
 */
@Getter
@EqualsAndHashCode
@ToString
public final class ProductDetailDTO {

    private final Long id;
    private final String name;
    private final String slug;
    private final Long brandId;
    private final String brandName;
    private final String brandOrigin;
    private final Long categoryId;
    private final String categoryName;
    private final String description;
    private final String ingredients;
    private final String usageGuide;
    private final List<SkinTypeDTO> skinTypes;
    private final List<ImageDTO> images;
    private final List<VariantDTO> variants;
    private final VariantDTO defaultVariant;
    private final String defaultImageUrl;

    public ProductDetailDTO(
            Long id,
            String name,
            String slug,
            Long brandId,
            String brandName,
            String brandOrigin,
            Long categoryId,
            String categoryName,
            String description,
            String ingredients,
            String usageGuide,
            List<SkinTypeDTO> skinTypes,
            List<ImageDTO> images,
            List<VariantDTO> variants,
            VariantDTO defaultVariant,
            String defaultImageUrl
    ) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.brandId = brandId;
        this.brandName = brandName;
        this.brandOrigin = brandOrigin;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.ingredients = ingredients;
        this.usageGuide = usageGuide;
        this.skinTypes = skinTypes == null ? List.of() : Collections.unmodifiableList(List.copyOf(skinTypes));
        this.images = images == null ? List.of() : Collections.unmodifiableList(List.copyOf(images));
        this.variants = variants == null ? List.of() : Collections.unmodifiableList(List.copyOf(variants));
        this.defaultVariant = defaultVariant;
        this.defaultImageUrl = defaultImageUrl;
    }

    public boolean isHasVariants() {
        return !variants.isEmpty();
    }

    public boolean isHasImages() {
        return !images.isEmpty();
    }
}
