package com.lunea.dto;

import com.lunea.entity.BrandEntity;
import lombok.Getter;

@Getter
public final class BrandDTO {
    private final Long id;
    private final String name;
    private final String origin;
    private final String logoUrl;
    private final String description;

    public BrandDTO(Long id, String name, String origin, String logoUrl, String description) {
        this.id = id;
        this.name = name;
        this.origin = origin;
        this.logoUrl = logoUrl;
        this.description = description;
    }

    public static BrandDTO from(BrandEntity brand) {
        return new BrandDTO(
                brand.getId(),
                brand.getName(),
                brand.getOrigin(),
                brand.getLogoUrl(),
                brand.getDescription());
    }
}
