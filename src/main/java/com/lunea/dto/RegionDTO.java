package com.lunea.dto;

import com.lunea.entity.RegionEntity;

public final class RegionDTO {
    private final Long id;
    private final String name;
    private final int level;

    public RegionDTO(Long id, String name, int level) {
        this.id = id;
        this.name = name;
        this.level = level;
    }

    public static RegionDTO from(RegionEntity entity) {
        return new RegionDTO(entity.getId(), entity.getName(), entity.getLevel());
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getLevel() { return level; }
}
