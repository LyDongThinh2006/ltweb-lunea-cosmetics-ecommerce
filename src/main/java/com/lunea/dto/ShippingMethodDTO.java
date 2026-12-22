package com.lunea.dto;

import com.lunea.entity.ShippingMethodEntity;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class ShippingMethodDTO {
    private final Long id;
    private final String name;
    private final BigDecimal baseFee;
    private final int estimatedDays;
    private final boolean active;
    private final boolean referenced;

    public static ShippingMethodDTO from(ShippingMethodEntity method, boolean referenced) {
        return new ShippingMethodDTO(
                method.getId(),
                method.getName(),
                method.getBaseFee(),
                method.getEstimatedDays(),
                method.isActive(),
                referenced);
    }
}
