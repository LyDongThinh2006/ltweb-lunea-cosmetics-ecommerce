package com.lunea.dto;

import com.lunea.entity.ProductEntity;
import com.lunea.entity.SkinTypeEntity;
import com.lunea.entity.enums.EProductStatus;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;

@Getter
public final class ProductAdminDTO {
    private final Long id;
    private final long version;
    private final String name;
    private final String slug;
    private final Long brandId;
    private final String brandName;
    private final Long categoryId;
    private final String categoryName;
    private final String description;
    private final String ingredients;
    private final String usageGuide;
    private final EProductStatus status;
    private final long variantCount;
    private final Set<Long> skinTypeIds;
    private final List<VariantAdminDTO> variants;

    private ProductAdminDTO(
        Long id,
        long version,
        String name,
        String slug,
        Long brandId,
        String brandName,
        Long categoryId,
        String categoryName,
        String description,
        String ingredients,
        String usageGuide,
        EProductStatus status,
        long variantCount,
        Set<Long> skinTypeIds,
        List<VariantAdminDTO> variants
    ) {
        this.id = id;
        this.version = version;
        this.name = name;
        this.slug = slug;
        this.brandId = brandId;
        this.brandName = brandName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.ingredients = ingredients;
        this.usageGuide = usageGuide;
        this.status = status;
        this.variantCount = variantCount;
        this.skinTypeIds = skinTypeIds;
        this.variants = variants;
    }

    public static ProductAdminDTO forList(ProductEntity product, long variantCount) {
        return new ProductAdminDTO(
            product.getId(),
            product.getVersion(),
            product.getName(),
            product.getSlug(),
            product.getBrand().getId(),
            product.getBrand().getName(),
            product.getCategory().getId(),
            product.getCategory().getName(),
            null,
            null,
            null,
            product.getStatus(),
            variantCount,
            Set.of(),
            List.of()
        );
    }

    public static ProductAdminDTO forEdit(ProductEntity product, List<VariantAdminDTO> variants) {
        Set<Long> skinIds = new LinkedHashSet<>();
        for (SkinTypeEntity skinType : product.getForSkinTypes()) {
            skinIds.add(skinType.getId());
        }
        List<VariantAdminDTO> safeVariants = variants == null ? List.of() : List.copyOf(variants);
        return new ProductAdminDTO(
            product.getId(),
            product.getVersion(),
            product.getName(),
            product.getSlug(),
            product.getBrand().getId(),
            product.getBrand().getName(),
            product.getCategory().getId(),
            product.getCategory().getName(),
            product.getDescription(),
            product.getIngredients(),
            product.getUsageGuide(),
            product.getStatus(),
            safeVariants.size(),
            Collections.unmodifiableSet(skinIds),
            safeVariants
        );
    }

    public boolean isActive() {
        return status == EProductStatus.ACTIVE;
    }
}
