package com.lunea.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class BrandDTO {
    private final long id;
    private final String name;
    private final String origin;
    private final String logoUrl;
    private final String description;
}
