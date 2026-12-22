package com.lunea.dto;

import com.lunea.entity.BrandEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class BrandDTO {
    private final Long id;
    private final String name;
    private final String origin;
    private final String logoUrl;
    private final String description;

    public static BrandDTO from(BrandEntity brand) {
        return new BrandDTO(
                brand.getId(),
                brand.getName(),
                brand.getOrigin(),
                brand.getLogoUrl(),
                brand.getDescription());
    }
}
