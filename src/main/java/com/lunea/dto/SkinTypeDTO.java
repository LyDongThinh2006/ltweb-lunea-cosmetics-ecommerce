package com.lunea.dto;

import com.lunea.entity.SkinTypeEntity;
import lombok.Getter;

@Getter
public final class SkinTypeDTO {
    private final Long id;
    private final String name;
    private final String description;

    public SkinTypeDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public static SkinTypeDTO from(SkinTypeEntity skinType) {
        return new SkinTypeDTO(
            skinType.getId(),
            skinType.getName(),
            skinType.getDescription()
        );
    }
}
