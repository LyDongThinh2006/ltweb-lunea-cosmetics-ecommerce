package com.lunea.dto;

import com.lunea.entity.SkinTypeEntity;

public final class SkinTypeOptionDTO {
    private final Long id;
    private final String name;

    public SkinTypeOptionDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public static SkinTypeOptionDTO from(SkinTypeEntity entity) {
        return new SkinTypeOptionDTO(entity.getId(), entity.getName());
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
