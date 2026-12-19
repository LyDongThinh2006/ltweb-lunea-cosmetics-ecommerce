package com.lunea.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class CartLineDTO {
    private final Long itemId;
    private final long variantId;
    private final String productName;
    private final String variantName;
    private final String imageUrl;
    private final BigDecimal unitPrice;
    private final int quantity;
    private final int available;
    private final boolean sellable;

    public BigDecimal getLineTotal() {
        return unitPrice == null ? null : unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
