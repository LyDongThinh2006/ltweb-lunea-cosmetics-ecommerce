package com.lunea.dto;

import com.lunea.entity.InventoryEntity;
import com.lunea.entity.ProductVariantEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class InventoryRowDTO {
    private final Long id;
    private final long version;
    private final Long variantId;
    private final String sku;
    private final String productName;
    private final String variantName;
    private final int quantity;
    private final int minThreshold;
    private final boolean lowStock;

    public static InventoryRowDTO from(InventoryEntity inventory) {
        ProductVariantEntity variant = inventory.getVariant();
        return new InventoryRowDTO(
                inventory.getId(),
                inventory.getVersion(),
                variant.getId(),
                variant.getSku(),
                variant.getProduct().getName(),
                variant.getVariantName(),
                inventory.getQuantity(),
                inventory.getMinThreshold(),
                inventory.isLowStock());
    }
}
