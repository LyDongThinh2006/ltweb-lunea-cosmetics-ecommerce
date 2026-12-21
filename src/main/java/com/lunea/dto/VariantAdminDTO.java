package com.lunea.dto;

import com.lunea.entity.ProductAttributeValueEntity;
import com.lunea.entity.ProductVariantAttributeEntity;
import com.lunea.entity.ProductVariantEntity;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;

@Getter
public final class VariantAdminDTO {
    private final Long id;
    private final long version;
    private final Long productId;
    private final String productName;
    private final String sku;
    private final String variantName;
    private final BigDecimal price;
    private final boolean active;
    private final int stockQuantity;
    private final int minThreshold;
    private final Set<Long> attributeValueIds;
    private final List<String> attributeLabels;

    private VariantAdminDTO(
        Long id,
        long version,
        Long productId,
        String productName,
        String sku,
        String variantName,
        BigDecimal price,
        boolean active,
        int stockQuantity,
        int minThreshold,
        Set<Long> attributeValueIds,
        List<String> attributeLabels
    ) {
        this.id = id;
        this.version = version;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.variantName = variantName;
        this.price = price;
        this.active = active;
        this.stockQuantity = stockQuantity;
        this.minThreshold = minThreshold;
        this.attributeValueIds = attributeValueIds;
        this.attributeLabels = attributeLabels;
    }

    public static VariantAdminDTO from(
        ProductVariantEntity variant,
        int stockQuantity,
        int minThreshold,
        List<ProductVariantAttributeEntity> attributeLinks
    ) {
        Set<Long> valueIds = new LinkedHashSet<>();
        List<String> labels = new ArrayList<>();
        if (attributeLinks != null) {
            for (ProductVariantAttributeEntity link : attributeLinks) {
                ProductAttributeValueEntity attrValue = link.getAttributeValue();
                valueIds.add(attrValue.getId());
                labels.add(attrValue.getAttribute().getName() + ": " + attrValue.getValue());
            }
        }
        return new VariantAdminDTO(
            variant.getId(),
            variant.getVersion(),
            variant.getProduct().getId(),
            variant.getProduct().getName(),
            variant.getSku(),
            variant.getVariantName(),
            variant.getPrice(),
            variant.isActive(),
            stockQuantity,
            minThreshold,
            Collections.unmodifiableSet(valueIds),
            Collections.unmodifiableList(labels)
        );
    }

    public boolean isLowStock() {
        return stockQuantity <= minThreshold;
    }
}
